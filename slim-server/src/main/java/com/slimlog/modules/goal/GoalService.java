package com.slimlog.modules.goal;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.slimlog.common.BizException;
import com.slimlog.common.ErrorCode;
import com.slimlog.entity.BodyMetricRecord;
import com.slimlog.entity.UserProfile;
import com.slimlog.mapper.BodyMetricRecordMapper;
import com.slimlog.mapper.UserProfileMapper;
import com.slimlog.modules.goal.dto.GoalProgressVO;
import com.slimlog.modules.goal.dto.GoalProgressVO.WeightPoint;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 体重目标进度服务：
 * 用历史体重做线性回归得到日均变化，预测达成日期，和计划期限对比给出修正建议
 */
@Service
public class GoalService {

    private final UserProfileMapper profileMapper;
    private final BodyMetricRecordMapper metricMapper;

    public GoalService(UserProfileMapper profileMapper, BodyMetricRecordMapper metricMapper) {
        this.profileMapper = profileMapper;
        this.metricMapper = metricMapper;
    }

    public GoalProgressVO getProgress(Long userId) {
        UserProfile profile = profileMapper.selectById(userId);
        if (profile == null || profile.getGoalType() == null || profile.getTargetWeight() == null) {
            throw new BizException(ErrorCode.GOAL_NOT_SET);
        }
        List<BodyMetricRecord> records = metricMapper.selectList(
                new LambdaQueryWrapper<BodyMetricRecord>()
                        .eq(BodyMetricRecord::getUserId, userId)
                        .orderByAsc(BodyMetricRecord::getRecordDate));

        GoalProgressVO vo = new GoalProgressVO();
        vo.setGoalType(profile.getGoalType());
        vo.setTargetWeight(profile.getTargetWeight());
        vo.setDeadline(profile.getTargetDeadline());
        vo.setHistory(records.stream()
                .map(r -> new WeightPoint(r.getRecordDate().toString(), r.getWeightKg()))
                .collect(Collectors.toList()));

        if (records.isEmpty()) {
            vo.setOnTrack(false);
            vo.setSuggestion("还没有体重记录，先去「身体指标」记一条，才能分析进度。");
            return vo;
        }

        boolean isGain = "gain".equals(profile.getGoalType());
        BigDecimal start = records.get(0).getWeightKg();
        BigDecimal current = records.get(records.size() - 1).getWeightKg();
        LocalDate startDate = records.get(0).getRecordDate();
        LocalDate today = LocalDate.now();

        vo.setStartWeight(start);
        vo.setCurrentWeight(current);
        vo.setStartDate(startDate);
        int daysElapsed = (int) ChronoUnit.DAYS.between(startDate, today);
        vo.setDaysElapsed(daysElapsed);
        if (profile.getTargetDeadline() != null) {
            vo.setDaysLeft((int) ChronoUnit.DAYS.between(today, profile.getTargetDeadline()));
        }

        BigDecimal lost = isGain ? current.subtract(start) : start.subtract(current);
        BigDecimal remaining = isGain
                ? profile.getTargetWeight().subtract(current)
                : current.subtract(profile.getTargetWeight());
        vo.setWeightLost(lost.setScale(1, RoundingMode.HALF_UP));
        vo.setWeightRemaining(remaining.setScale(1, RoundingMode.HALF_UP));

        // 已经达成
        if (remaining.compareTo(BigDecimal.ZERO) <= 0) {
            vo.setOnTrack(true);
            vo.setPredictedReachDate(today);
            vo.setSuggestion("太棒了，目标已经达成！可以设个新目标继续保持。");
            return vo;
        }

        // 日均变化：优先线性回归斜率，记录太少就用首尾均值
        BigDecimal slope = regressionSlope(records);
        if (slope == null && daysElapsed > 0) {
            slope = current.subtract(start)
                    .divide(new BigDecimal(daysElapsed), 4, RoundingMode.HALF_UP);
        }
        vo.setAvgDailyChange(slope);

        // 方向对了（减重斜率为负，增重斜率为正）才预测得出来
        boolean directionOk = slope != null && (isGain ? slope.signum() > 0 : slope.signum() < 0);
        if (directionOk) {
            BigDecimal daysToReach = remaining.divide(slope.abs(), 0, RoundingMode.HALF_UP);
            LocalDate predicted = today.plusDays(daysToReach.longValue());
            vo.setPredictedReachDate(predicted);
            boolean onTrack = profile.getTargetDeadline() == null
                    || !predicted.isAfter(profile.getTargetDeadline());
            vo.setOnTrack(onTrack);
            if (onTrack) {
                vo.setSuggestion(String.format("按当前速度，预计 %s 能达成目标，继续保持。", predicted));
            } else {
                int daysLeft = vo.getDaysLeft() == null ? 0 : vo.getDaysLeft();
                if (daysLeft > 0) {
                    BigDecimal needDaily = remaining.divide(new BigDecimal(daysLeft), 4, RoundingMode.HALF_UP);
                    int deficit = needDaily.multiply(new BigDecimal("7700"))
                            .setScale(0, RoundingMode.HALF_UP).intValue();
                    vo.setSuggestedDailyDeficit(deficit);
                    vo.setSuggestion(String.format(
                            "按当前速度要到 %s 才达成，比计划晚。想按期完成，每天需再多消耗约 %d kcal（少吃或多动）。",
                            predicted, deficit));
                } else {
                    vo.setSuggestion("计划期限已到但还没达成，建议调整目标或延长时间。");
                }
            }
        } else {
            vo.setOnTrack(false);
            vo.setSuggestion("体重趋势还没朝目标方向走，检查下饮食和运动，加油。");
        }
        return vo;
    }

    /** 最小二乘法求体重对天数的斜率（kg/天），记录少于 2 天或无方差返回 null */
    private BigDecimal regressionSlope(List<BodyMetricRecord> records) {
        int n = records.size();
        if (n < 2) return null;
        LocalDate d0 = records.get(0).getRecordDate();
        double[] x = new double[n];
        double[] y = new double[n];
        for (int i = 0; i < n; i++) {
            x[i] = ChronoUnit.DAYS.between(d0, records.get(i).getRecordDate());
            y[i] = records.get(i).getWeightKg().doubleValue();
        }
        double mx = 0, my = 0;
        for (double v : x) mx += v;
        for (double v : y) my += v;
        mx /= n;
        my /= n;
        double num = 0, den = 0;
        for (int i = 0; i < n; i++) {
            num += (x[i] - mx) * (y[i] - my);
            den += (x[i] - mx) * (x[i] - mx);
        }
        if (den == 0) return null;
        return BigDecimal.valueOf(num / den).setScale(4, RoundingMode.HALF_UP);
    }
}

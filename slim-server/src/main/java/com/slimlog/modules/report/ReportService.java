package com.slimlog.modules.report;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.slimlog.common.BizException;
import com.slimlog.entity.BodyMetricRecord;
import com.slimlog.entity.DietRecord;
import com.slimlog.entity.ExerciseRecord;
import com.slimlog.entity.NutritionTarget;
import com.slimlog.entity.WeeklyReport;
import com.slimlog.mapper.BodyMetricRecordMapper;
import com.slimlog.mapper.DietRecordMapper;
import com.slimlog.mapper.ExerciseRecordMapper;
import com.slimlog.mapper.WeeklyReportMapper;
import com.slimlog.modules.diet.DietService;
import com.slimlog.modules.nutrition.NutritionService;
import com.slimlog.modules.report.dto.WeeklyReportVO;
import com.slimlog.modules.report.dto.WeeklyReportVO.DailyWeight;
import com.slimlog.modules.water.WaterService;
import com.slimlog.modules.water.dto.WaterDayVO;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 周报服务：按自然周（周一起）聚合体重、营养、运动、饮水，落库留存
 */
@Service
public class ReportService {

    private static final BigDecimal HUNDRED = new BigDecimal("100");
    private static final BigDecimal SEVEN = new BigDecimal("7");
    private static final BigDecimal ZERO = BigDecimal.ZERO;

    private final BodyMetricRecordMapper metricMapper;
    private final DietRecordMapper dietMapper;
    private final ExerciseRecordMapper exerciseMapper;
    private final WeeklyReportMapper reportMapper;
    private final DietService dietService;
    private final NutritionService nutritionService;
    private final WaterService waterService;

    public ReportService(BodyMetricRecordMapper metricMapper, DietRecordMapper dietMapper,
                         ExerciseRecordMapper exerciseMapper, WeeklyReportMapper reportMapper,
                         DietService dietService, NutritionService nutritionService,
                         WaterService waterService) {
        this.metricMapper = metricMapper;
        this.dietMapper = dietMapper;
        this.exerciseMapper = exerciseMapper;
        this.reportMapper = reportMapper;
        this.dietService = dietService;
        this.nutritionService = nutritionService;
        this.waterService = waterService;
    }

    public WeeklyReportVO getWeekly(Long userId, Integer offset) {
        int weekOffset = offset == null ? 0 : offset;
        LocalDate weekStart = LocalDate.now().with(DayOfWeek.MONDAY).plusWeeks(weekOffset);
        LocalDate weekEnd = weekStart.plusDays(6);

        // 一次性把整周数据捞出来
        List<BodyMetricRecord> metrics = metricMapper.selectList(
                new LambdaQueryWrapper<BodyMetricRecord>()
                        .eq(BodyMetricRecord::getUserId, userId)
                        .between(BodyMetricRecord::getRecordDate, weekStart, weekEnd)
                        .orderByAsc(BodyMetricRecord::getRecordDate));
        List<DietRecord> diets = dietMapper.selectList(
                new LambdaQueryWrapper<DietRecord>()
                        .eq(DietRecord::getUserId, userId)
                        .between(DietRecord::getRecordDate, weekStart, weekEnd));
        List<ExerciseRecord> exercises = exerciseMapper.selectList(
                new LambdaQueryWrapper<ExerciseRecord>()
                        .eq(ExerciseRecord::getUserId, userId)
                        .between(ExerciseRecord::getRecordDate, weekStart, weekEnd));

        Set<LocalDate> dietDays = diets.stream().map(DietRecord::getRecordDate).collect(Collectors.toSet());
        Set<LocalDate> metricDays = metrics.stream().map(BodyMetricRecord::getRecordDate).collect(Collectors.toSet());

        // 体重相关
        BigDecimal avgWeight = null;
        BigDecimal weightDelta = null;
        List<DailyWeight> dailyWeights = new ArrayList<>();
        if (!metrics.isEmpty()) {
            BigDecimal sum = ZERO;
            for (BodyMetricRecord m : metrics) {
                sum = sum.add(m.getWeightKg());
                dailyWeights.add(new DailyWeight(m.getRecordDate().toString(), m.getWeightKg()));
            }
            avgWeight = sum.divide(new BigDecimal(metrics.size()), 1, RoundingMode.HALF_UP);
            if (metrics.size() >= 2) {
                weightDelta = metrics.get(metrics.size() - 1).getWeightKg()
                        .subtract(metrics.get(0).getWeightKg())
                        .setScale(1, RoundingMode.HALF_UP);
            }
        }

        // 运动消耗
        BigDecimal exerciseTotal = exercises.stream()
                .map(ExerciseRecord::getCaloriesBurned)
                .filter(Objects::nonNull)
                .reduce(ZERO, BigDecimal::add)
                .setScale(1, RoundingMode.HALF_UP);

        // 按天统计营养达标 / 饮水达标 / 打卡
        int nutriPass = 0, waterPass = 0, checkin = 0;
        for (int i = 0; i < 7; i++) {
            LocalDate day = weekStart.plusDays(i);
            if (metricDays.contains(day) || dietDays.contains(day)) {
                checkin++;
            }
            // 营养：摄入在目标 ±20% 以内算达标
            try {
                NutritionTarget target = nutritionService.getTarget(userId, day);
                BigDecimal intake = dietService.dailySummary(userId, day).getCalories();
                if (target.getCalories() != null && target.getCalories().compareTo(ZERO) > 0
                        && intake.compareTo(ZERO) > 0) {
                    BigDecimal ratio = intake.subtract(target.getCalories()).abs()
                            .divide(target.getCalories(), 4, RoundingMode.HALF_UP);
                    if (ratio.compareTo(new BigDecimal("0.2")) <= 0) {
                        nutriPass++;
                    }
                }
            } catch (BizException ignored) {
                // 没目标就跳过这天
            }
            // 饮水
            try {
                WaterDayVO water = waterService.getToday(userId, day);
                if (water.getTotalMl() >= water.getGoalMl()) {
                    waterPass++;
                }
            } catch (Exception ignored) {
                // 跳过
            }
        }
        BigDecimal nutriRate = new BigDecimal(nutriPass).multiply(HUNDRED)
                .divide(SEVEN, 1, RoundingMode.HALF_UP);
        BigDecimal waterRate = new BigDecimal(waterPass).multiply(HUNDRED)
                .divide(SEVEN, 1, RoundingMode.HALF_UP);
        String summary = buildSummary(avgWeight, weightDelta, nutriRate, waterRate, exerciseTotal);

        // 落库：同一周覆盖
        WeeklyReport exist = reportMapper.selectOne(
                new LambdaQueryWrapper<WeeklyReport>()
                        .eq(WeeklyReport::getUserId, userId)
                        .eq(WeeklyReport::getWeekStart, weekStart)
                        .last("limit 1"));
        WeeklyReport report = new WeeklyReport();
        report.setUserId(userId);
        report.setWeekStart(weekStart);
        report.setAvgWeight(avgWeight);
        report.setWeightDelta(weightDelta);
        report.setNutritionPassRate(nutriRate);
        report.setWaterPassRate(waterRate);
        report.setExerciseTotal(exerciseTotal);
        report.setSummary(summary);
        if (exist != null) {
            report.setId(exist.getId());
            reportMapper.updateById(report);
        } else {
            reportMapper.insert(report);
        }

        WeeklyReportVO vo = new WeeklyReportVO();
        vo.setWeekStart(weekStart.toString());
        vo.setWeekEnd(weekEnd.toString());
        vo.setAvgWeight(avgWeight);
        vo.setWeightDelta(weightDelta);
        vo.setNutritionPassRate(nutriRate);
        vo.setWaterPassRate(waterRate);
        vo.setExerciseTotal(exerciseTotal);
        vo.setSummary(summary);
        vo.setCheckinDays(checkin);
        vo.setDailyWeights(dailyWeights);
        return vo;
    }

    private String buildSummary(BigDecimal avgWeight, BigDecimal weightDelta,
                                BigDecimal nutriRate, BigDecimal waterRate, BigDecimal exerciseTotal) {
        StringBuilder sb = new StringBuilder("本周");
        if (avgWeight != null) {
            sb.append("平均体重 ").append(avgWeight).append("kg，");
        }
        if (weightDelta != null) {
            sb.append("体重变化 ").append(weightDelta).append("kg，");
        }
        sb.append("营养达标率 ").append(nutriRate).append("%，饮水达标率 ").append(waterRate)
                .append("%，运动共消耗 ").append(exerciseTotal).append("kcal。");
        if (weightDelta != null && weightDelta.signum() < 0) {
            sb.append("体重在下降，继续保持！");
        } else if (weightDelta != null && weightDelta.signum() > 0) {
            sb.append("体重有所上升，注意控制饮食。");
        } else {
            sb.append("整体稳定，再接再厉。");
        }
        return sb.toString();
    }
}

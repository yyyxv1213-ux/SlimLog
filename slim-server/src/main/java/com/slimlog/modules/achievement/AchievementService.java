package com.slimlog.modules.achievement;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.slimlog.common.BizException;
import com.slimlog.entity.BodyMetricRecord;
import com.slimlog.entity.DietRecord;
import com.slimlog.entity.ExerciseRecord;
import com.slimlog.entity.UserAchievement;
import com.slimlog.entity.UserProfile;
import com.slimlog.entity.WaterRecord;
import com.slimlog.mapper.BodyMetricRecordMapper;
import com.slimlog.mapper.DietRecordMapper;
import com.slimlog.mapper.ExerciseRecordMapper;
import com.slimlog.mapper.UserAchievementMapper;
import com.slimlog.mapper.UserProfileMapper;
import com.slimlog.mapper.WaterRecordMapper;
import com.slimlog.modules.achievement.dto.AchievementDef;
import com.slimlog.modules.achievement.dto.AchievementVO;
import com.slimlog.modules.goal.GoalService;
import com.slimlog.modules.goal.dto.GoalProgressVO;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * 成就服务：内置一组成就，每次查询时实时判定，新达成的落库留存
 */
@Service
public class AchievementService {

    /** 全部成就定义，顺序即展示顺序 */
    private static final List<AchievementDef> ALL = Arrays.asList(
            new AchievementDef("FIRST_RECORD", "初次打卡", "第一次记录身体指标", "📝"),
            new AchievementDef("FIRST_DIET", "饮食开启", "第一次记录饮食", "🍱"),
            new AchievementDef("FIRST_EXERCISE", "动起来", "第一次记录运动", "🏃"),
            new AchievementDef("STREAK_3", "三日坚持", "连续打卡 3 天", "🔥"),
            new AchievementDef("STREAK_7", "一周不断", "连续打卡 7 天", "⚡"),
            new AchievementDef("STREAK_30", "月度达人", "连续打卡 30 天", "🏆"),
            new AchievementDef("LOSE_1KG", "小有成效", "累计减重 1kg", "💧"),
            new AchievementDef("LOSE_3KG", "渐入佳境", "累计减重 3kg", "💪"),
            new AchievementDef("LOSE_5KG", "瘦身达人", "累计减重 5kg", "🌟"),
            new AchievementDef("WATER_7", "喝水小能手", "累计 7 天达成饮水目标", "🥤"),
            new AchievementDef("GOAL_REACHED", "目标达成", "达成体重目标", "🎯")
    );

    private final BodyMetricRecordMapper metricMapper;
    private final DietRecordMapper dietMapper;
    private final ExerciseRecordMapper exerciseMapper;
    private final UserAchievementMapper achievementMapper;
    private final UserProfileMapper profileMapper;
    private final WaterRecordMapper waterMapper;
    private final GoalService goalService;

    public AchievementService(BodyMetricRecordMapper metricMapper, DietRecordMapper dietMapper,
                              ExerciseRecordMapper exerciseMapper, UserAchievementMapper achievementMapper,
                              UserProfileMapper profileMapper, WaterRecordMapper waterMapper,
                              GoalService goalService) {
        this.metricMapper = metricMapper;
        this.dietMapper = dietMapper;
        this.exerciseMapper = exerciseMapper;
        this.achievementMapper = achievementMapper;
        this.profileMapper = profileMapper;
        this.waterMapper = waterMapper;
        this.goalService = goalService;
    }

    public List<AchievementVO> list(Long userId) {
        // 已经达成的
        Map<String, LocalDate> done = new HashMap<>();
        for (UserAchievement ua : achievementMapper.selectList(
                new LambdaQueryWrapper<UserAchievement>().eq(UserAchievement::getUserId, userId))) {
            done.put(ua.getCode(), ua.getAchievedDate());
        }

        // 基础数据
        List<BodyMetricRecord> metrics = metricMapper.selectList(
                new LambdaQueryWrapper<BodyMetricRecord>()
                        .eq(BodyMetricRecord::getUserId, userId)
                        .orderByAsc(BodyMetricRecord::getRecordDate));
        List<DietRecord> diets = dietMapper.selectList(
                new LambdaQueryWrapper<DietRecord>().eq(DietRecord::getUserId, userId));
        Long exerciseCount = exerciseMapper.selectCount(
                new LambdaQueryWrapper<ExerciseRecord>()
                        .eq(ExerciseRecord::getUserId, userId));
        UserProfile profile = profileMapper.selectById(userId);

        // 打卡日期（体重或饮食记录的日期）去重排序
        TreeSet<LocalDate> days = new TreeSet<>();
        for (BodyMetricRecord m : metrics) days.add(m.getRecordDate());
        for (DietRecord d : diets) days.add(d.getRecordDate());
        int maxStreak = calcMaxStreak(new ArrayList<>(days));

        // 累计减重（最早 - 最新）
        BigDecimal totalLost = null;
        if (metrics.size() >= 2) {
            totalLost = metrics.get(0).getWeightKg()
                    .subtract(metrics.get(metrics.size() - 1).getWeightKg());
        }
        boolean isLose = profile != null && "lose".equals(profile.getGoalType());

        // 饮水达标天数
        long waterPassDays = countWaterPassDays(userId, profile);

        // 逐个判定，新达成的入库
        for (AchievementDef def : ALL) {
            if (done.containsKey(def.getCode())) {
                continue;
            }
            boolean ok = false;
            switch (def.getCode()) {
                case "FIRST_RECORD": ok = !metrics.isEmpty(); break;
                case "FIRST_DIET": ok = !diets.isEmpty(); break;
                case "FIRST_EXERCISE": ok = exerciseCount != null && exerciseCount > 0; break;
                case "STREAK_3": ok = maxStreak >= 3; break;
                case "STREAK_7": ok = maxStreak >= 7; break;
                case "STREAK_30": ok = maxStreak >= 30; break;
                case "LOSE_1KG": ok = isLose && totalLost != null && totalLost.compareTo(BigDecimal.ONE) >= 0; break;
                case "LOSE_3KG": ok = isLose && totalLost != null && totalLost.compareTo(new BigDecimal("3")) >= 0; break;
                case "LOSE_5KG": ok = isLose && totalLost != null && totalLost.compareTo(new BigDecimal("5")) >= 0; break;
                case "WATER_7": ok = waterPassDays >= 7; break;
                case "GOAL_REACHED": ok = checkGoalReached(userId); break;
                default: break;
            }
            if (ok) {
                UserAchievement ua = new UserAchievement();
                ua.setUserId(userId);
                ua.setCode(def.getCode());
                ua.setAchievedDate(LocalDate.now());
                try {
                    achievementMapper.insert(ua);
                } catch (Exception ignored) {
                    // 唯一键冲突兜底，幂等
                }
                done.put(def.getCode(), LocalDate.now());
            }
        }

        return ALL.stream().map(def -> {
            AchievementVO vo = new AchievementVO();
            vo.setCode(def.getCode());
            vo.setName(def.getName());
            vo.setDesc(def.getDesc());
            vo.setIcon(def.getIcon());
            boolean achieved = done.containsKey(def.getCode());
            vo.setAchieved(achieved);
            vo.setAchievedDate(achieved ? done.get(def.getCode()).toString() : null);
            return vo;
        }).collect(Collectors.toList());
    }

    /** 最长连续打卡天数 */
    private int calcMaxStreak(List<LocalDate> sortedDays) {
        if (sortedDays.isEmpty()) return 0;
        int max = 1, cur = 1;
        for (int i = 1; i < sortedDays.size(); i++) {
            if (sortedDays.get(i).equals(sortedDays.get(i - 1).plusDays(1))) {
                cur++;
                if (cur > max) max = cur;
            } else {
                cur = 1;
            }
        }
        return max;
    }

    private long countWaterPassDays(Long userId, UserProfile profile) {
        int goal = (profile != null && profile.getWaterGoalMl() != null) ? profile.getWaterGoalMl() : 1800;
        List<WaterRecord> all = waterMapper.selectList(
                new LambdaQueryWrapper<WaterRecord>().eq(WaterRecord::getUserId, userId));
        Map<LocalDate, Integer> dayTotal = new HashMap<>();
        for (WaterRecord w : all) {
            dayTotal.merge(w.getRecordDate(), w.getAmountMl(), Integer::sum);
        }
        return dayTotal.values().stream().filter(v -> v >= goal).count();
    }

    private boolean checkGoalReached(Long userId) {
        try {
            GoalProgressVO progress = goalService.getProgress(userId);
            return progress.getWeightRemaining() != null
                    && progress.getWeightRemaining().compareTo(BigDecimal.ZERO) <= 0;
        } catch (BizException e) {
            return false;
        }
    }
}

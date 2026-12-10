package com.slimlog.modules.dashboard;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.slimlog.common.BizException;
import com.slimlog.entity.BodyMetricRecord;
import com.slimlog.entity.ExerciseRecord;
import com.slimlog.entity.NutritionTarget;
import com.slimlog.entity.UserProfile;
import com.slimlog.mapper.BodyMetricRecordMapper;
import com.slimlog.mapper.ExerciseRecordMapper;
import com.slimlog.mapper.UserProfileMapper;
import com.slimlog.modules.dashboard.dto.DashboardSummaryVO;
import com.slimlog.modules.diet.DietService;
import com.slimlog.modules.diet.dto.DietSummaryVO;
import com.slimlog.modules.nutrition.NutritionCalcEngine;
import com.slimlog.modules.nutrition.NutritionService;
import com.slimlog.modules.water.WaterService;
import com.slimlog.modules.water.dto.WaterDayVO;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Period;
import java.util.List;

/** 首页聚合：把当天各模块数据汇总到一个接口 */
@Service
public class DashboardService {

    private final UserProfileMapper profileMapper;
    private final BodyMetricRecordMapper metricMapper;
    private final ExerciseRecordMapper exerciseMapper;
    private final NutritionService nutritionService;
    private final DietService dietService;
    private final WaterService waterService;
    private final NutritionCalcEngine calcEngine;

    public DashboardService(UserProfileMapper profileMapper, BodyMetricRecordMapper metricMapper,
                            ExerciseRecordMapper exerciseMapper, NutritionService nutritionService,
                            DietService dietService, WaterService waterService,
                            NutritionCalcEngine calcEngine) {
        this.profileMapper = profileMapper;
        this.metricMapper = metricMapper;
        this.exerciseMapper = exerciseMapper;
        this.nutritionService = nutritionService;
        this.dietService = dietService;
        this.waterService = waterService;
        this.calcEngine = calcEngine;
    }

    public DashboardSummaryVO today(Long userId) {
        LocalDate today = LocalDate.now();
        UserProfile profile = profileMapper.selectById(userId);
        boolean completed = profile != null && profile.getGender() != null && profile.getBirthday() != null
                && profile.getHeightCm() != null && profile.getActivityLevel() != null;

        DashboardSummaryVO vo = new DashboardSummaryVO();
        vo.setDate(today.toString());
        vo.setProfileCompleted(completed);
        vo.setTargetWeight(profile == null ? null : profile.getTargetWeight());

        // 最近两条体重
        List<BodyMetricRecord> recent = metricMapper.selectList(
                new LambdaQueryWrapper<BodyMetricRecord>()
                        .eq(BodyMetricRecord::getUserId, userId)
                        .orderByDesc(BodyMetricRecord::getRecordDate)
                        .last("limit 2"));
        BigDecimal latest = recent.isEmpty() ? null : recent.get(0).getWeightKg();
        vo.setLatestWeight(latest);
        if (recent.size() >= 2) {
            vo.setWeightDelta(latest.subtract(recent.get(1).getWeightKg()).setScale(1, RoundingMode.HALF_UP));
        }
        // BMI = 体重 / 身高²
        if (latest != null && profile != null && profile.getHeightCm() != null) {
            BigDecimal h = profile.getHeightCm().divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP);
            vo.setBmi(latest.divide(h.multiply(h), 1, RoundingMode.HALF_UP));
        }

        // 营养目标 + BMR
        try {
            NutritionTarget target = nutritionService.getTarget(userId, today);
            vo.setTarget(target);
            if (completed) {
                BigDecimal weight = latest != null ? latest : profile.getTargetWeight();
                int age = Period.between(profile.getBirthday(), today).getYears();
                if (weight != null && age > 0 && age <= 120) {
                    vo.setBmr(calcEngine.calcBmr(profile.getGender(), weight, profile.getHeightCm(), age));
                }
            }
        } catch (BizException ignored) {
            // 信息不全就没目标
        }

        // 当天摄入
        NutritionTarget intake = new NutritionTarget();
        try {
            DietSummaryVO ds = dietService.dailySummary(userId, today);
            intake.setCalories(ds.getCalories());
            intake.setProtein(ds.getProtein());
            intake.setFat(ds.getFat());
            intake.setCarb(ds.getCarb());
            intake.setFiber(ds.getFiber());
            intake.setSodium(ds.getSodium());
        } catch (Exception ignored) {
            // 没记录就是空
        }
        vo.setIntake(intake);

        // 运动消耗
        BigDecimal burned = BigDecimal.ZERO;
        for (ExerciseRecord r : exerciseMapper.selectList(
                new LambdaQueryWrapper<ExerciseRecord>()
                        .eq(ExerciseRecord::getUserId, userId)
                        .eq(ExerciseRecord::getRecordDate, today))) {
            if (r.getCaloriesBurned() != null) {
                burned = burned.add(r.getCaloriesBurned());
            }
        }
        vo.setExerciseBurned(burned.setScale(1, RoundingMode.HALF_UP));

        // 饮水
        try {
            WaterDayVO water = waterService.getToday(userId, today);
            vo.setWaterDrunk(water.getTotalMl());
            vo.setWaterGoal(water.getGoalMl());
        } catch (Exception ignored) {
            vo.setWaterDrunk(0);
            vo.setWaterGoal(profile != null && profile.getWaterGoalMl() != null ? profile.getWaterGoalMl() : 1800);
        }
        return vo;
    }
}

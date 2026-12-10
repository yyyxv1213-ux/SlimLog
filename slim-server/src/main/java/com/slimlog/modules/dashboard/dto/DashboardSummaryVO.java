package com.slimlog.modules.dashboard.dto;

import com.slimlog.entity.NutritionTarget;

import java.math.BigDecimal;

/** 首页当日汇总 */
public class DashboardSummaryVO {

    private String date;
    private BigDecimal latestWeight;
    private BigDecimal targetWeight;
    private BigDecimal bmi;
    /** 较上一次称重的变化 kg，负为下降 */
    private BigDecimal weightDelta;
    private NutritionTarget intake;
    private NutritionTarget target;
    private BigDecimal exerciseBurned;
    private BigDecimal bmr;
    private Integer waterDrunk;
    private Integer waterGoal;
    private Boolean profileCompleted;

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public BigDecimal getLatestWeight() { return latestWeight; }
    public void setLatestWeight(BigDecimal latestWeight) { this.latestWeight = latestWeight; }
    public BigDecimal getTargetWeight() { return targetWeight; }
    public void setTargetWeight(BigDecimal targetWeight) { this.targetWeight = targetWeight; }
    public BigDecimal getBmi() { return bmi; }
    public void setBmi(BigDecimal bmi) { this.bmi = bmi; }
    public BigDecimal getWeightDelta() { return weightDelta; }
    public void setWeightDelta(BigDecimal weightDelta) { this.weightDelta = weightDelta; }
    public NutritionTarget getIntake() { return intake; }
    public void setIntake(NutritionTarget intake) { this.intake = intake; }
    public NutritionTarget getTarget() { return target; }
    public void setTarget(NutritionTarget target) { this.target = target; }
    public BigDecimal getExerciseBurned() { return exerciseBurned; }
    public void setExerciseBurned(BigDecimal exerciseBurned) { this.exerciseBurned = exerciseBurned; }
    public BigDecimal getBmr() { return bmr; }
    public void setBmr(BigDecimal bmr) { this.bmr = bmr; }
    public Integer getWaterDrunk() { return waterDrunk; }
    public void setWaterDrunk(Integer waterDrunk) { this.waterDrunk = waterDrunk; }
    public Integer getWaterGoal() { return waterGoal; }
    public void setWaterGoal(Integer waterGoal) { this.waterGoal = waterGoal; }
    public Boolean getProfileCompleted() { return profileCompleted; }
    public void setProfileCompleted(Boolean profileCompleted) { this.profileCompleted = profileCompleted; }
}

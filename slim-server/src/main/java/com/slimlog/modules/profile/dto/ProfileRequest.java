package com.slimlog.modules.profile.dto;

import javax.validation.constraints.DecimalMax;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 个人基础信息保存请求
 */
public class ProfileRequest {

    /** 性别 male/female，基础信息必须 */
    @NotNull(message = "请选择性别")
    private String gender;

    @NotNull(message = "请选择生日")
    private LocalDate birthday;

    @NotNull(message = "请填写身高")
    @DecimalMin(value = "100", message = "身高不能低于 100cm")
    @DecimalMax(value = "250", message = "身高不能高于 250cm")
    private BigDecimal heightCm;

    /** 活动水平 sedentary/light/moderate/active/extra */
    @NotNull(message = "请选择活动水平")
    private String activityLevel;

    /** 目标类型 lose/gain/maintain，可暂不填 */
    private String goalType;

    private BigDecimal targetWeight;

    private LocalDate targetDeadline;

    @Min(value = 500, message = "饮水目标不能低于 500ml")
    @Max(value = 6000, message = "饮水目标不能高于 6000ml")
    private Integer waterGoalMl;

    /** 饮水提醒开关 0/1 */
    private Integer remindEnabled;

    @Min(value = 15, message = "提醒间隔不能短于 15 分钟")
    @Max(value = 240, message = "提醒间隔不能长于 240 分钟")
    private Integer remindIntervalMin;

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public LocalDate getBirthday() { return birthday; }
    public void setBirthday(LocalDate birthday) { this.birthday = birthday; }
    public BigDecimal getHeightCm() { return heightCm; }
    public void setHeightCm(BigDecimal heightCm) { this.heightCm = heightCm; }
    public String getActivityLevel() { return activityLevel; }
    public void setActivityLevel(String activityLevel) { this.activityLevel = activityLevel; }
    public String getGoalType() { return goalType; }
    public void setGoalType(String goalType) { this.goalType = goalType; }
    public BigDecimal getTargetWeight() { return targetWeight; }
    public void setTargetWeight(BigDecimal targetWeight) { this.targetWeight = targetWeight; }
    public LocalDate getTargetDeadline() { return targetDeadline; }
    public void setTargetDeadline(LocalDate targetDeadline) { this.targetDeadline = targetDeadline; }
    public Integer getWaterGoalMl() { return waterGoalMl; }
    public void setWaterGoalMl(Integer waterGoalMl) { this.waterGoalMl = waterGoalMl; }
    public Integer getRemindEnabled() { return remindEnabled; }
    public void setRemindEnabled(Integer remindEnabled) { this.remindEnabled = remindEnabled; }
    public Integer getRemindIntervalMin() { return remindIntervalMin; }
    public void setRemindIntervalMin(Integer remindIntervalMin) { this.remindIntervalMin = remindIntervalMin; }
}

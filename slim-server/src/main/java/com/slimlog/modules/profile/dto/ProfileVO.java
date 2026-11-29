package com.slimlog.modules.profile.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 个人基础信息视图对象：在原始字段上补了年龄与完整性标记
 */
public class ProfileVO {

    private Long userId;
    private String gender;
    private LocalDate birthday;
    private Integer age;
    private BigDecimal heightCm;
    private String activityLevel;
    private String goalType;
    private BigDecimal targetWeight;
    private LocalDate targetDeadline;
    private Integer waterGoalMl;
    private Integer remindEnabled;
    private Integer remindIntervalMin;
    /** 基础信息是否完整（能算出 BMR 的最低要求） */
    private Boolean completed;

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public LocalDate getBirthday() { return birthday; }
    public void setBirthday(LocalDate birthday) { this.birthday = birthday; }
    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }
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
    public Boolean getCompleted() { return completed; }
    public void setCompleted(Boolean completed) { this.completed = completed; }
}

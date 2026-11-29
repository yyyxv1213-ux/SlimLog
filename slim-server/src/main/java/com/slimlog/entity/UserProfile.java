package com.slimlog.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 用户基础信息（与用户一对一，主键即 user_id）
 */
@TableName("user_profile")
public class UserProfile implements Serializable {

    @TableId(type = IdType.INPUT)
    private Long userId;

    /** 性别：male / female */
    private String gender;

    private LocalDate birthday;

    /** 身高 cm */
    private BigDecimal heightCm;

    /** 活动水平：sedentary/light/moderate/active/extra */
    private String activityLevel;

    /** 目标类型：lose/gain/maintain */
    private String goalType;

    /** 目标体重 kg */
    private BigDecimal targetWeight;

    /** 目标达成日期 */
    private LocalDate targetDeadline;

    /** 每日饮水目标 ml */
    private Integer waterGoalMl;

    /** 饮水提醒开关 0关 1开 */
    private Integer remindEnabled;

    /** 饮水提醒间隔（分钟） */
    private Integer remindIntervalMin;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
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
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
}

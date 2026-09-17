package com.slimlog.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 健康周报
 */
@TableName("weekly_report")
public class WeeklyReport implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    /** 周起始日（周一） */
    private LocalDate weekStart;

    private BigDecimal avgWeight;

    /** 体重变化 kg（负为下降） */
    private BigDecimal weightDelta;

    /** 营养达标率 % */
    private BigDecimal nutritionPassRate;

    /** 运动总消耗 kcal */
    private BigDecimal exerciseTotal;

    /** 饮水达标率 % */
    private BigDecimal waterPassRate;

    /** 文字总结 */
    private String summary;

    private LocalDateTime createTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public LocalDate getWeekStart() { return weekStart; }
    public void setWeekStart(LocalDate weekStart) { this.weekStart = weekStart; }
    public BigDecimal getAvgWeight() { return avgWeight; }
    public void setAvgWeight(BigDecimal avgWeight) { this.avgWeight = avgWeight; }
    public BigDecimal getWeightDelta() { return weightDelta; }
    public void setWeightDelta(BigDecimal weightDelta) { this.weightDelta = weightDelta; }
    public BigDecimal getNutritionPassRate() { return nutritionPassRate; }
    public void setNutritionPassRate(BigDecimal nutritionPassRate) { this.nutritionPassRate = nutritionPassRate; }
    public BigDecimal getExerciseTotal() { return exerciseTotal; }
    public void setExerciseTotal(BigDecimal exerciseTotal) { this.exerciseTotal = exerciseTotal; }
    public BigDecimal getWaterPassRate() { return waterPassRate; }
    public void setWaterPassRate(BigDecimal waterPassRate) { this.waterPassRate = waterPassRate; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}

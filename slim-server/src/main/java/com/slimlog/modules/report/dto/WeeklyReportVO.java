package com.slimlog.modules.report.dto;

import java.math.BigDecimal;
import java.util.List;

/** 健康周报视图 */
public class WeeklyReportVO {

    private String weekStart;
    private String weekEnd;
    private BigDecimal avgWeight;
    private BigDecimal weightDelta;
    private BigDecimal nutritionPassRate;
    private BigDecimal exerciseTotal;
    private BigDecimal waterPassRate;
    private String summary;
    /** 本周打卡天数（有体重或饮食记录） */
    private Integer checkinDays;
    /** 本周每日体重，给前端画图 */
    private List<DailyWeight> dailyWeights;

    public static class DailyWeight {
        private String date;
        private BigDecimal weight;

        public DailyWeight() {
        }
        public DailyWeight(String date, BigDecimal weight) {
            this.date = date;
            this.weight = weight;
        }
        public String getDate() { return date; }
        public void setDate(String date) { this.date = date; }
        public BigDecimal getWeight() { return weight; }
        public void setWeight(BigDecimal weight) { this.weight = weight; }
    }

    public String getWeekStart() { return weekStart; }
    public void setWeekStart(String weekStart) { this.weekStart = weekStart; }
    public String getWeekEnd() { return weekEnd; }
    public void setWeekEnd(String weekEnd) { this.weekEnd = weekEnd; }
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
    public Integer getCheckinDays() { return checkinDays; }
    public void setCheckinDays(Integer checkinDays) { this.checkinDays = checkinDays; }
    public List<DailyWeight> getDailyWeights() { return dailyWeights; }
    public void setDailyWeights(List<DailyWeight> dailyWeights) { this.dailyWeights = dailyWeights; }
}

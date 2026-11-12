package com.slimlog.modules.goal.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 体重目标进度分析结果
 */
public class GoalProgressVO {

    private String goalType;
    private BigDecimal startWeight;
    private BigDecimal currentWeight;
    private BigDecimal targetWeight;
    private LocalDate startDate;
    private LocalDate deadline;
    private Integer daysElapsed;
    private Integer daysLeft;
    /** 已减/已增体重，正数代表朝目标前进了多少 */
    private BigDecimal weightLost;
    /** 距离目标还差多少 kg */
    private BigDecimal weightRemaining;
    /** 线性回归得到的日均体重变化 kg/天，负数表示在下降 */
    private BigDecimal avgDailyChange;
    /** 按当前速度预测到达目标的日期，达不到则为 null */
    private LocalDate predictedReachDate;
    /** 能否在 deadline 前达成 */
    private Boolean onTrack;
    /** 若滞后，建议的每日热量缺口 kcal（1kg 脂肪约 7700kcal） */
    private Integer suggestedDailyDeficit;
    private String suggestion;
    private List<WeightPoint> history;

    public static class WeightPoint {
        private String date;
        private BigDecimal weight;

        public WeightPoint() {
        }
        public WeightPoint(String date, BigDecimal weight) {
            this.date = date;
            this.weight = weight;
        }
        public String getDate() { return date; }
        public void setDate(String date) { this.date = date; }
        public BigDecimal getWeight() { return weight; }
        public void setWeight(BigDecimal weight) { this.weight = weight; }
    }

    public String getGoalType() { return goalType; }
    public void setGoalType(String goalType) { this.goalType = goalType; }
    public BigDecimal getStartWeight() { return startWeight; }
    public void setStartWeight(BigDecimal startWeight) { this.startWeight = startWeight; }
    public BigDecimal getCurrentWeight() { return currentWeight; }
    public void setCurrentWeight(BigDecimal currentWeight) { this.currentWeight = currentWeight; }
    public BigDecimal getTargetWeight() { return targetWeight; }
    public void setTargetWeight(BigDecimal targetWeight) { this.targetWeight = targetWeight; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getDeadline() { return deadline; }
    public void setDeadline(LocalDate deadline) { this.deadline = deadline; }
    public Integer getDaysElapsed() { return daysElapsed; }
    public void setDaysElapsed(Integer daysElapsed) { this.daysElapsed = daysElapsed; }
    public Integer getDaysLeft() { return daysLeft; }
    public void setDaysLeft(Integer daysLeft) { this.daysLeft = daysLeft; }
    public BigDecimal getWeightLost() { return weightLost; }
    public void setWeightLost(BigDecimal weightLost) { this.weightLost = weightLost; }
    public BigDecimal getWeightRemaining() { return weightRemaining; }
    public void setWeightRemaining(BigDecimal weightRemaining) { this.weightRemaining = weightRemaining; }
    public BigDecimal getAvgDailyChange() { return avgDailyChange; }
    public void setAvgDailyChange(BigDecimal avgDailyChange) { this.avgDailyChange = avgDailyChange; }
    public LocalDate getPredictedReachDate() { return predictedReachDate; }
    public void setPredictedReachDate(LocalDate predictedReachDate) { this.predictedReachDate = predictedReachDate; }
    public Boolean getOnTrack() { return onTrack; }
    public void setOnTrack(Boolean onTrack) { this.onTrack = onTrack; }
    public Integer getSuggestedDailyDeficit() { return suggestedDailyDeficit; }
    public void setSuggestedDailyDeficit(Integer suggestedDailyDeficit) { this.suggestedDailyDeficit = suggestedDailyDeficit; }
    public String getSuggestion() { return suggestion; }
    public void setSuggestion(String suggestion) { this.suggestion = suggestion; }
    public List<WeightPoint> getHistory() { return history; }
    public void setHistory(List<WeightPoint> history) { this.history = history; }
}

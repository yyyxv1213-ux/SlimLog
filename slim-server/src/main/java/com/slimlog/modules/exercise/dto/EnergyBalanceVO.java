package com.slimlog.modules.exercise.dto;

import java.math.BigDecimal;

/** 能量天平：摄入 - 运动消耗 = 净摄入，再和目标对比 */
public class EnergyBalanceVO {

    private String date;
    private BigDecimal intakeCalories;
    private BigDecimal burnedCalories;
    private BigDecimal netCalories;
    private BigDecimal targetCalories;
    /** 目标 - 净摄入，正数代表还可摄入，负数代表超了 */
    private BigDecimal remaining;

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public BigDecimal getIntakeCalories() { return intakeCalories; }
    public void setIntakeCalories(BigDecimal intakeCalories) { this.intakeCalories = intakeCalories; }
    public BigDecimal getBurnedCalories() { return burnedCalories; }
    public void setBurnedCalories(BigDecimal burnedCalories) { this.burnedCalories = burnedCalories; }
    public BigDecimal getNetCalories() { return netCalories; }
    public void setNetCalories(BigDecimal netCalories) { this.netCalories = netCalories; }
    public BigDecimal getTargetCalories() { return targetCalories; }
    public void setTargetCalories(BigDecimal targetCalories) { this.targetCalories = targetCalories; }
    public BigDecimal getRemaining() { return remaining; }
    public void setRemaining(BigDecimal remaining) { this.remaining = remaining; }
}

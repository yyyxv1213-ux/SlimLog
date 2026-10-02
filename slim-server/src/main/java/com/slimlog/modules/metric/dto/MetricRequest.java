package com.slimlog.modules.metric.dto;

import javax.validation.constraints.DecimalMax;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 身体指标保存请求
 * recordDate 不传默认今天；同一天再次保存会覆盖旧记录（upsert）
 */
public class MetricRequest {

    private LocalDate recordDate;

    @NotNull(message = "体重不能为空")
    @DecimalMin(value = "20", message = "体重不太对劲吧")
    @DecimalMax(value = "500", message = "体重不太对劲吧")
    private BigDecimal weightKg;

    @DecimalMin(value = "1")
    @DecimalMax(value = "80")
    private BigDecimal bodyFatRate;

    @DecimalMin(value = "5")
    @DecimalMax(value = "200")
    private BigDecimal muscleMass;

    @DecimalMin(value = "1")
    @DecimalMax(value = "30")
    private BigDecimal visceralFat;

    @DecimalMin(value = "30")
    @DecimalMax(value = "300")
    private BigDecimal waistCm;

    private String note;

    public LocalDate getRecordDate() { return recordDate; }
    public void setRecordDate(LocalDate recordDate) { this.recordDate = recordDate; }
    public BigDecimal getWeightKg() { return weightKg; }
    public void setWeightKg(BigDecimal weightKg) { this.weightKg = weightKg; }
    public BigDecimal getBodyFatRate() { return bodyFatRate; }
    public void setBodyFatRate(BigDecimal bodyFatRate) { this.bodyFatRate = bodyFatRate; }
    public BigDecimal getMuscleMass() { return muscleMass; }
    public void setMuscleMass(BigDecimal muscleMass) { this.muscleMass = muscleMass; }
    public BigDecimal getVisceralFat() { return visceralFat; }
    public void setVisceralFat(BigDecimal visceralFat) { this.visceralFat = visceralFat; }
    public BigDecimal getWaistCm() { return waistCm; }
    public void setWaistCm(BigDecimal waistCm) { this.waistCm = waistCm; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}

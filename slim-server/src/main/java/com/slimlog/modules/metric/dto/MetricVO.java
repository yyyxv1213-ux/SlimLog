package com.slimlog.modules.metric.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 身体指标展示对象，比实体多了 BMI 和评价
 */
public class MetricVO {

    private Long id;
    private LocalDate recordDate;
    private BigDecimal weightKg;
    private BigDecimal bodyFatRate;
    private BigDecimal muscleMass;
    private BigDecimal visceralFat;
    private BigDecimal waistCm;
    private String note;

    /** 算出来的 BMI，没填身高就是 null */
    private BigDecimal bmi;
    /** BMI 档位：偏瘦 / 正常 / 偏胖 / 肥胖 */
    private String bmiLevel;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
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
    public BigDecimal getBmi() { return bmi; }
    public void setBmi(BigDecimal bmi) { this.bmi = bmi; }
    public String getBmiLevel() { return bmiLevel; }
    public void setBmiLevel(String bmiLevel) { this.bmiLevel = bmiLevel; }
}

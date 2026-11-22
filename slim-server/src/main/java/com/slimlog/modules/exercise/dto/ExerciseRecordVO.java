package com.slimlog.modules.exercise.dto;

import java.math.BigDecimal;

/** 运动记录展示（带运动名和 MET） */
public class ExerciseRecordVO {

    private Long id;
    private String recordDate;
    private Long exerciseTypeId;
    private String exerciseTypeName;
    private BigDecimal met;
    private Integer durationMin;
    private BigDecimal caloriesBurned;
    private String note;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getRecordDate() { return recordDate; }
    public void setRecordDate(String recordDate) { this.recordDate = recordDate; }
    public Long getExerciseTypeId() { return exerciseTypeId; }
    public void setExerciseTypeId(Long exerciseTypeId) { this.exerciseTypeId = exerciseTypeId; }
    public String getExerciseTypeName() { return exerciseTypeName; }
    public void setExerciseTypeName(String exerciseTypeName) { this.exerciseTypeName = exerciseTypeName; }
    public BigDecimal getMet() { return met; }
    public void setMet(BigDecimal met) { this.met = met; }
    public Integer getDurationMin() { return durationMin; }
    public void setDurationMin(Integer durationMin) { this.durationMin = durationMin; }
    public BigDecimal getCaloriesBurned() { return caloriesBurned; }
    public void setCaloriesBurned(BigDecimal caloriesBurned) { this.caloriesBurned = caloriesBurned; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}

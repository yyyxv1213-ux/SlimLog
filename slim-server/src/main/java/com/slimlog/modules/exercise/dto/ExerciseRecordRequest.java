package com.slimlog.modules.exercise.dto;

import java.time.LocalDate;

/** 新增运动记录请求 */
public class ExerciseRecordRequest {

    private Long exerciseTypeId;
    private Integer durationMin;
    private String note;
    /** 不填默认今天 */
    private LocalDate recordDate;

    public Long getExerciseTypeId() { return exerciseTypeId; }
    public void setExerciseTypeId(Long exerciseTypeId) { this.exerciseTypeId = exerciseTypeId; }
    public Integer getDurationMin() { return durationMin; }
    public void setDurationMin(Integer durationMin) { this.durationMin = durationMin; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public LocalDate getRecordDate() { return recordDate; }
    public void setRecordDate(LocalDate recordDate) { this.recordDate = recordDate; }
}

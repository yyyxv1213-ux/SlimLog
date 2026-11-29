package com.slimlog.modules.water.dto;

/** 单条饮水记录展示 */
public class WaterRecordVO {

    private Long id;
    private Integer amountMl;
    /** 格式 HH:mm */
    private String recordTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Integer getAmountMl() { return amountMl; }
    public void setAmountMl(Integer amountMl) { this.amountMl = amountMl; }
    public String getRecordTime() { return recordTime; }
    public void setRecordTime(String recordTime) { this.recordTime = recordTime; }
}

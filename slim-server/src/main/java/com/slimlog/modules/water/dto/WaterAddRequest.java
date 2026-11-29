package com.slimlog.modules.water.dto;

import java.time.LocalDate;

/** 新增一条饮水记录 */
public class WaterAddRequest {

    private Integer amountMl;
    /** 不填默认今天 */
    private LocalDate recordDate;

    public Integer getAmountMl() { return amountMl; }
    public void setAmountMl(Integer amountMl) { this.amountMl = amountMl; }
    public LocalDate getRecordDate() { return recordDate; }
    public void setRecordDate(LocalDate recordDate) { this.recordDate = recordDate; }
}

package com.slimlog.modules.water.dto;

import java.util.List;

/** 某日饮水汇总 */
public class WaterDayVO {

    private String date;
    private Integer totalMl;
    private Integer goalMl;
    /** 0~100 */
    private Integer percent;
    private List<WaterRecordVO> records;

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public Integer getTotalMl() { return totalMl; }
    public void setTotalMl(Integer totalMl) { this.totalMl = totalMl; }
    public Integer getGoalMl() { return goalMl; }
    public void setGoalMl(Integer goalMl) { this.goalMl = goalMl; }
    public Integer getPercent() { return percent; }
    public void setPercent(Integer percent) { this.percent = percent; }
    public List<WaterRecordVO> getRecords() { return records; }
    public void setRecords(List<WaterRecordVO> records) { this.records = records; }
}

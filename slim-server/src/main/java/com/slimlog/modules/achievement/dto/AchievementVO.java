package com.slimlog.modules.achievement.dto;

/** 成就展示（含是否达成与达成日期） */
public class AchievementVO {

    private String code;
    private String name;
    private String desc;
    private String icon;
    private Boolean achieved;
    private String achievedDate;

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDesc() { return desc; }
    public void setDesc(String desc) { this.desc = desc; }
    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }
    public Boolean getAchieved() { return achieved; }
    public void setAchieved(Boolean achieved) { this.achieved = achieved; }
    public String getAchievedDate() { return achievedDate; }
    public void setAchievedDate(String achievedDate) { this.achievedDate = achievedDate; }
}

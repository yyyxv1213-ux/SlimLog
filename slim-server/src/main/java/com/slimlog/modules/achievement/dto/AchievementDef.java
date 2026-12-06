package com.slimlog.modules.achievement.dto;

/** 成就定义 */
public class AchievementDef {

    private String code;
    private String name;
    private String desc;
    private String icon;

    public AchievementDef(String code, String name, String desc, String icon) {
        this.code = code;
        this.name = name;
        this.desc = desc;
        this.icon = icon;
    }

    public String getCode() { return code; }
    public String getName() { return name; }
    public String getDesc() { return desc; }
    public String getIcon() { return icon; }
}

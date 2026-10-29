package com.slimlog.modules.suggestion.dto;

import java.util.List;

/**
 * 一条饮食建议：类型 + 标题 + 详情 + 推荐食物
 */
public class SuggestionItem {

    /** good 达标 / info 提示 / warn 警告 */
    private String type;
    private String title;
    private String detail;
    private List<FoodBrief> foods;

    public static class FoodBrief {
        private Long id;
        private String name;

        public FoodBrief() {
        }
        public FoodBrief(Long id, String name) {
            this.id = id;
            this.name = name;
        }
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
    }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDetail() { return detail; }
    public void setDetail(String detail) { this.detail = detail; }
    public List<FoodBrief> getFoods() { return foods; }
    public void setFoods(List<FoodBrief> foods) { this.foods = foods; }
}

package com.slimlog.modules.diet.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * 某日饮食营养汇总：总摄入 + 各餐热量分布
 */
public class DietSummaryVO {

    private BigDecimal calories = BigDecimal.ZERO;
    private BigDecimal protein = BigDecimal.ZERO;
    private BigDecimal fat = BigDecimal.ZERO;
    private BigDecimal carb = BigDecimal.ZERO;
    private BigDecimal fiber = BigDecimal.ZERO;
    private BigDecimal sodium = BigDecimal.ZERO;
    private List<MealCalories> meals;

    public static class MealCalories {
        private String mealType;
        private BigDecimal calories;

        public MealCalories(String mealType, BigDecimal calories) {
            this.mealType = mealType;
            this.calories = calories;
        }
        public String getMealType() { return mealType; }
        public void setMealType(String mealType) { this.mealType = mealType; }
        public BigDecimal getCalories() { return calories; }
        public void setCalories(BigDecimal calories) { this.calories = calories; }
    }

    public BigDecimal getCalories() { return calories; }
    public void setCalories(BigDecimal calories) { this.calories = calories; }
    public BigDecimal getProtein() { return protein; }
    public void setProtein(BigDecimal protein) { this.protein = protein; }
    public BigDecimal getFat() { return fat; }
    public void setFat(BigDecimal fat) { this.fat = fat; }
    public BigDecimal getCarb() { return carb; }
    public void setCarb(BigDecimal carb) { this.carb = carb; }
    public BigDecimal getFiber() { return fiber; }
    public void setFiber(BigDecimal fiber) { this.fiber = fiber; }
    public BigDecimal getSodium() { return sodium; }
    public void setSodium(BigDecimal sodium) { this.sodium = sodium; }
    public List<MealCalories> getMeals() { return meals; }
    public void setMeals(List<MealCalories> meals) { this.meals = meals; }
}

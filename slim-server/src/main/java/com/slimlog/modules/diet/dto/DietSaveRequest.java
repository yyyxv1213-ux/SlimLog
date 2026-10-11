package com.slimlog.modules.diet.dto;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;

/**
 * 保存一餐：同一天同一餐次再次保存会覆盖旧记录
 */
public class DietSaveRequest {

    @NotNull(message = "日期不能为空")
    private LocalDate recordDate;

    /** breakfast / lunch / dinner / snack */
    @NotBlank(message = "餐次不能为空")
    private String mealType;

    @NotEmpty(message = "至少添加一种食物")
    @Valid
    private List<DietItemRequest> items;

    public LocalDate getRecordDate() { return recordDate; }
    public void setRecordDate(LocalDate recordDate) { this.recordDate = recordDate; }
    public String getMealType() { return mealType; }
    public void setMealType(String mealType) { this.mealType = mealType; }
    public List<DietItemRequest> getItems() { return items; }
    public void setItems(List<DietItemRequest> items) { this.items = items; }
}

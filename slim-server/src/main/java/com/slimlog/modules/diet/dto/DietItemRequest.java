package com.slimlog.modules.diet.dto;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 一条饮食明细：吃了哪个食物、多少克
 */
public class DietItemRequest {

    @NotNull(message = "食物不能为空")
    private Long foodItemId;

    @NotNull(message = "摄入量不能为空")
    @DecimalMin(value = "0.1", message = "摄入量不能小于 0.1g")
    private BigDecimal quantityG;

    /** 前端展示用的单位，比如 "1碗"，可空 */
    private String unit;

    public Long getFoodItemId() { return foodItemId; }
    public void setFoodItemId(Long foodItemId) { this.foodItemId = foodItemId; }
    public BigDecimal getQuantityG() { return quantityG; }
    public void setQuantityG(BigDecimal quantityG) { this.quantityG = quantityG; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
}

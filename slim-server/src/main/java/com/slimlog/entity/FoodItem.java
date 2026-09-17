package com.slimlog.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 食物营养库：营养值均为每 100g 可食部
 */
@TableName("food_item")
public class FoodItem implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long categoryId;

    private String name;

    /** 拼音首字母，搜索用 */
    private String namePinyin;

    /** 热量 kcal/100g */
    private BigDecimal calories;

    /** 蛋白质 g/100g */
    private BigDecimal protein;

    /** 脂肪 g/100g */
    private BigDecimal fat;

    /** 碳水 g/100g */
    private BigDecimal carb;

    /** 膳食纤维 g/100g */
    private BigDecimal fiber;

    /** 钠 mg/100g */
    private BigDecimal sodium;

    /** 常见单位描述，如 "1碗" */
    private String unitDesc;

    /** 常见单位对应克重 */
    private BigDecimal unitGrams;

    /** 可食部比例 0~1 */
    private BigDecimal edibleRatio;

    /** 是否常见食物：1是 0否 */
    private Integer isCommon;

    private Long createBy;

    @Version
    private Integer version;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @JsonIgnore
    @TableLogic
    private Integer deleted;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getNamePinyin() { return namePinyin; }
    public void setNamePinyin(String namePinyin) { this.namePinyin = namePinyin; }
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
    public String getUnitDesc() { return unitDesc; }
    public void setUnitDesc(String unitDesc) { this.unitDesc = unitDesc; }
    public BigDecimal getUnitGrams() { return unitGrams; }
    public void setUnitGrams(BigDecimal unitGrams) { this.unitGrams = unitGrams; }
    public BigDecimal getEdibleRatio() { return edibleRatio; }
    public void setEdibleRatio(BigDecimal edibleRatio) { this.edibleRatio = edibleRatio; }
    public Integer getIsCommon() { return isCommon; }
    public void setIsCommon(Integer isCommon) { this.isCommon = isCommon; }
    public Long getCreateBy() { return createBy; }
    public void setCreateBy(Long createBy) { this.createBy = createBy; }
    public Integer getVersion() { return version; }
    public void setVersion(Integer version) { this.version = version; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
    public Integer getDeleted() { return deleted; }
    public void setDeleted(Integer deleted) { this.deleted = deleted; }
}

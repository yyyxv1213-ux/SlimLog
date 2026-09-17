package com.slimlog.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 运动类型（含 MET 值，用于计算消耗）
 */
@TableName("exercise_type")
public class ExerciseType implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    /** MET 代谢当量 */
    private BigDecimal met;

    /** 分类：有氧/力量/柔韧 */
    private String category;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public BigDecimal getMet() { return met; }
    public void setMet(BigDecimal met) { this.met = met; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
}

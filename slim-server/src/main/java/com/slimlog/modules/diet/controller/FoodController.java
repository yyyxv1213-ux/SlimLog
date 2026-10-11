package com.slimlog.modules.diet.controller;

import com.slimlog.common.PageResult;
import com.slimlog.common.Result;
import com.slimlog.entity.FoodCategory;
import com.slimlog.entity.FoodItem;
import com.slimlog.modules.diet.FoodService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 食物营养库接口
 */
@Tag(name = "食物库模块", description = "食物分类、搜索、常见食物")
@RestController
@RequestMapping("/food")
public class FoodController {

    private final FoodService foodService;

    public FoodController(FoodService foodService) {
        this.foodService = foodService;
    }

    @Operation(summary = "食物分类列表")
    @GetMapping("/categories")
    public Result<List<FoodCategory>> categories() {
        return Result.success(foodService.listCategories());
    }

    @Operation(summary = "搜索食物（名称/拼音，支持分类过滤）")
    @GetMapping("/search")
    public Result<PageResult<FoodItem>> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "20") long size) {
        return Result.success(foodService.search(keyword, categoryId, current, size));
    }

    @Operation(summary = "常见食物（快速添加）")
    @GetMapping("/common")
    public Result<List<FoodItem>> common() {
        return Result.success(foodService.commonFoods());
    }
}

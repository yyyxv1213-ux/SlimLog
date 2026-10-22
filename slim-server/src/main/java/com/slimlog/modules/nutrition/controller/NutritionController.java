package com.slimlog.modules.nutrition.controller;

import com.slimlog.common.Result;
import com.slimlog.entity.NutritionTarget;
import com.slimlog.modules.nutrition.NutritionService;
import com.slimlog.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

/**
 * 营养目标接口
 */
@Tag(name = "营养目标模块", description = "动态计算每日热量与宏量目标")
@RestController
@RequestMapping("/nutrition")
public class NutritionController {

    private final NutritionService nutritionService;

    public NutritionController(NutritionService nutritionService) {
        this.nutritionService = nutritionService;
    }

    @Operation(summary = "获取某天营养目标（默认今天，没有则自动生成）")
    @GetMapping("/target")
    public Result<NutritionTarget> target(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return Result.success(nutritionService.getTarget(SecurityUtils.getUserId(), date));
    }

    @Operation(summary = "按最新身体数据重新生成今日目标")
    @PostMapping("/regenerate")
    public Result<NutritionTarget> regenerate() {
        return Result.success(nutritionService.regenerate(SecurityUtils.getUserId()));
    }
}

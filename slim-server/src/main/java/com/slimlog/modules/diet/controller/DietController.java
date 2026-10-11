package com.slimlog.modules.diet.controller;

import com.slimlog.common.Result;
import com.slimlog.entity.DietRecord;
import com.slimlog.modules.diet.DietService;
import com.slimlog.modules.diet.dto.DietSaveRequest;
import com.slimlog.modules.diet.dto.DietSummaryVO;
import com.slimlog.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 饮食记录接口
 */
@Tag(name = "饮食记录模块", description = "按日按餐次记录，自动折算营养")
@RestController
@RequestMapping("/diet")
public class DietController {

    private final DietService dietService;

    public DietController(DietService dietService) {
        this.dietService = dietService;
    }

    @Operation(summary = "获取某天的饮食记录（默认今天）")
    @GetMapping
    public Result<List<DietRecord>> list(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return Result.success(dietService.getByDate(SecurityUtils.getUserId(),
                date == null ? LocalDate.now() : date));
    }

    @Operation(summary = "保存一餐（当天同餐次会覆盖）")
    @PostMapping
    public Result<DietRecord> save(@Validated @RequestBody DietSaveRequest request) {
        return Result.success(dietService.saveMeal(SecurityUtils.getUserId(), request));
    }

    @Operation(summary = "删除一餐")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        dietService.deleteMeal(SecurityUtils.getUserId(), id);
        return Result.success();
    }

    @Operation(summary = "某天营养汇总")
    @GetMapping("/summary")
    public Result<DietSummaryVO> summary(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return Result.success(dietService.dailySummary(SecurityUtils.getUserId(),
                date == null ? LocalDate.now() : date));
    }
}

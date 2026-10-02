package com.slimlog.modules.metric.controller;

import com.slimlog.common.Result;
import com.slimlog.modules.metric.BodyMetricService;
import com.slimlog.modules.metric.dto.MetricRequest;
import com.slimlog.modules.metric.dto.MetricVO;
import com.slimlog.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 身体指标接口
 */
@Tag(name = "身体指标模块", description = "体重、体脂等每日记录与趋势")
@RestController
@RequestMapping("/metric")
public class BodyMetricController {

    private final BodyMetricService metricService;

    public BodyMetricController(BodyMetricService metricService) {
        this.metricService = metricService;
    }

    @Operation(summary = "保存（当天已有则覆盖）")
    @PostMapping
    public Result<MetricVO> save(@Validated @RequestBody MetricRequest request) {
        return Result.success(metricService.saveRecord(SecurityUtils.getUserId(), request));
    }

    @Operation(summary = "区间列表（趋势图用）")
    @GetMapping("/list")
    public Result<List<MetricVO>> list(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return Result.success(metricService.listRange(SecurityUtils.getUserId(), startDate, endDate));
    }

    @Operation(summary = "最新一条指标")
    @GetMapping("/latest")
    public Result<MetricVO> latest() {
        return Result.success(metricService.getLatest(SecurityUtils.getUserId()));
    }

    @Operation(summary = "删除一条指标")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        metricService.deleteRecord(SecurityUtils.getUserId(), id);
        return Result.success();
    }
}

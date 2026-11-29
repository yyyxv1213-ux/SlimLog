package com.slimlog.modules.water.controller;

import com.slimlog.common.Result;
import com.slimlog.modules.water.WaterService;
import com.slimlog.modules.water.dto.WaterAddRequest;
import com.slimlog.modules.water.dto.WaterDayVO;
import com.slimlog.modules.water.dto.WaterRecordVO;
import com.slimlog.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

/** 饮水模块接口 */
@Tag(name = "饮水模块", description = "饮水记录与目标进度")
@RestController
@RequestMapping("/water")
public class WaterController {

    private final WaterService waterService;

    public WaterController(WaterService waterService) {
        this.waterService = waterService;
    }

    @Operation(summary = "获取某日饮水汇总")
    @GetMapping("/today")
    public Result<WaterDayVO> today(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return Result.success(waterService.getToday(SecurityUtils.getUserId(), date));
    }

    @Operation(summary = "记一笔饮水")
    @PostMapping
    public Result<WaterRecordVO> add(@RequestBody WaterAddRequest request) {
        return Result.success(waterService.add(SecurityUtils.getUserId(), request));
    }

    @Operation(summary = "删除一条饮水记录")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        waterService.delete(SecurityUtils.getUserId(), id);
        return Result.success();
    }
}

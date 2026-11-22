package com.slimlog.modules.exercise.controller;

import com.slimlog.common.Result;
import com.slimlog.entity.ExerciseType;
import com.slimlog.modules.exercise.ExerciseService;
import com.slimlog.modules.exercise.dto.EnergyBalanceVO;
import com.slimlog.modules.exercise.dto.ExerciseRecordRequest;
import com.slimlog.modules.exercise.dto.ExerciseRecordVO;
import com.slimlog.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/** 运动模块接口 */
@Tag(name = "运动模块", description = "运动类型、记录与能量天平")
@RestController
@RequestMapping("/exercise")
public class ExerciseController {

    private final ExerciseService exerciseService;

    public ExerciseController(ExerciseService exerciseService) {
        this.exerciseService = exerciseService;
    }

    @Operation(summary = "运动类型列表")
    @GetMapping("/types")
    public Result<List<ExerciseType>> types(@RequestParam(required = false) String category) {
        return Result.success(exerciseService.listTypes(category));
    }

    @Operation(summary = "某日运动记录")
    @GetMapping("/records")
    public Result<List<ExerciseRecordVO>> records(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return Result.success(exerciseService.listRecords(SecurityUtils.getUserId(), date));
    }

    @Operation(summary = "新增运动记录")
    @PostMapping("/records")
    public Result<ExerciseRecordVO> add(@RequestBody ExerciseRecordRequest request) {
        return Result.success(exerciseService.addRecord(SecurityUtils.getUserId(), request));
    }

    @Operation(summary = "删除运动记录")
    @DeleteMapping("/records/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        exerciseService.deleteRecord(SecurityUtils.getUserId(), id);
        return Result.success();
    }

    @Operation(summary = "能量天平：摄入 - 消耗 vs 目标")
    @GetMapping("/balance")
    public Result<EnergyBalanceVO> balance(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return Result.success(exerciseService.getBalance(SecurityUtils.getUserId(), date));
    }
}

package com.slimlog.modules.goal.controller;

import com.slimlog.common.Result;
import com.slimlog.modules.goal.GoalService;
import com.slimlog.modules.goal.dto.GoalProgressVO;
import com.slimlog.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 体重目标接口
 */
@Tag(name = "体重目标模块", description = "目标进度分析与预测")
@RestController
@RequestMapping("/goal")
public class GoalController {

    private final GoalService goalService;

    public GoalController(GoalService goalService) {
        this.goalService = goalService;
    }

    @Operation(summary = "获取当前体重目标的进度分析")
    @GetMapping("/progress")
    public Result<GoalProgressVO> progress() {
        return Result.success(goalService.getProgress(SecurityUtils.getUserId()));
    }
}

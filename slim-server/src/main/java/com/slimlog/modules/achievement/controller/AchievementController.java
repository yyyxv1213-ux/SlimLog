package com.slimlog.modules.achievement.controller;

import com.slimlog.common.Result;
import com.slimlog.modules.achievement.AchievementService;
import com.slimlog.modules.achievement.dto.AchievementVO;
import com.slimlog.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 成就接口 */
@Tag(name = "成就模块", description = "成就列表与达成判定")
@RestController
@RequestMapping("/achievement")
public class AchievementController {

    private final AchievementService achievementService;

    public AchievementController(AchievementService achievementService) {
        this.achievementService = achievementService;
    }

    @Operation(summary = "获取成就列表（自动判定新成就）")
    @GetMapping("/list")
    public Result<List<AchievementVO>> list() {
        return Result.success(achievementService.list(SecurityUtils.getUserId()));
    }
}

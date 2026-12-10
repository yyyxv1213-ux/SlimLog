package com.slimlog.modules.dashboard.controller;

import com.slimlog.common.Result;
import com.slimlog.modules.dashboard.DashboardService;
import com.slimlog.modules.dashboard.dto.DashboardSummaryVO;
import com.slimlog.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 首页聚合接口 */
@Tag(name = "仪表盘", description = "首页当日数据汇总")
@RestController
@RequestMapping("/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @Operation(summary = "获取首页当日汇总")
    @GetMapping("/today")
    public Result<DashboardSummaryVO> today() {
        return Result.success(dashboardService.today(SecurityUtils.getUserId()));
    }
}

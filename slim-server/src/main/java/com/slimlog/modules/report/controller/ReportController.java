package com.slimlog.modules.report.controller;

import com.slimlog.common.Result;
import com.slimlog.modules.report.ReportService;
import com.slimlog.modules.report.dto.WeeklyReportVO;
import com.slimlog.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 周报接口 */
@Tag(name = "周报模块", description = "健康周报聚合与查询")
@RestController
@RequestMapping("/report")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @Operation(summary = "获取健康周报，offset=0 本周 -1 上周")
    @GetMapping("/weekly")
    public Result<WeeklyReportVO> weekly(@RequestParam(required = false, defaultValue = "0") Integer offset) {
        return Result.success(reportService.getWeekly(SecurityUtils.getUserId(), offset));
    }
}

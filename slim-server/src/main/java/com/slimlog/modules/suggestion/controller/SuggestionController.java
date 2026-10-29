package com.slimlog.modules.suggestion.controller;

import com.slimlog.common.Result;
import com.slimlog.modules.suggestion.SuggestionService;
import com.slimlog.modules.suggestion.dto.SuggestionItem;
import com.slimlog.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 饮食建议接口
 */
@Tag(name = "饮食建议模块", description = "缺口计算与食物推荐")
@RestController
@RequestMapping("/suggestion")
public class SuggestionController {

    private final SuggestionService suggestionService;

    public SuggestionController(SuggestionService suggestionService) {
        this.suggestionService = suggestionService;
    }

    @Operation(summary = "获取某天饮食建议（默认今天）")
    @GetMapping
    public Result<List<SuggestionItem>> get(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return Result.success(suggestionService.getSuggestion(SecurityUtils.getUserId(), date));
    }

    @Operation(summary = "按最新饮食重新生成今日建议")
    @PostMapping("/regenerate")
    public Result<List<SuggestionItem>> regenerate() {
        return Result.success(suggestionService.regenerate(SecurityUtils.getUserId()));
    }
}

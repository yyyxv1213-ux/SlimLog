package com.slimlog.modules.admin.controller;

import com.slimlog.common.PageResult;
import com.slimlog.common.Result;
import com.slimlog.entity.FoodItem;
import com.slimlog.modules.admin.AdminService;
import com.slimlog.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

/** 管理端：食物库管理 */
@Tag(name = "管理端-食物库", description = "食物营养库的增删改查")
@RestController
@RequestMapping("/admin/foods")
public class AdminFoodController {

    private final AdminService adminService;

    public AdminFoodController(AdminService adminService) {
        this.adminService = adminService;
    }

    @Operation(summary = "分页查询食物")
    @GetMapping
    public Result<PageResult<FoodItem>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId) {
        return Result.success(adminService.pageFoods(page, size, keyword, categoryId));
    }

    @Operation(summary = "新增食物")
    @PostMapping
    public Result<FoodItem> create(@RequestBody FoodItem food) {
        return Result.success(adminService.createFood(SecurityUtils.getUserId(), food));
    }

    @Operation(summary = "修改食物")
    @PutMapping("/{id}")
    public Result<FoodItem> update(@PathVariable Long id, @RequestBody FoodItem food) {
        return Result.success(adminService.updateFood(id, food));
    }

    @Operation(summary = "删除食物")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        adminService.deleteFood(id);
        return Result.success();
    }
}

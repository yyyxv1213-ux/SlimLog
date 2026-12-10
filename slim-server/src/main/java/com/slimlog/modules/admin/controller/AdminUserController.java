package com.slimlog.modules.admin.controller;

import com.slimlog.common.PageResult;
import com.slimlog.common.Result;
import com.slimlog.entity.SysUser;
import com.slimlog.modules.admin.AdminService;
import com.slimlog.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

/** 管理端：用户管理 */
@Tag(name = "管理端-用户管理", description = "用户列表与状态管理")
@RestController
@RequestMapping("/admin/users")
public class AdminUserController {

    private final AdminService adminService;

    public AdminUserController(AdminService adminService) {
        this.adminService = adminService;
    }

    @Operation(summary = "分页查询用户")
    @GetMapping
    public Result<PageResult<SysUser>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        return Result.success(adminService.pageUsers(page, size, keyword));
    }

    @Operation(summary = "启用/禁用用户")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        adminService.updateUserStatus(SecurityUtils.getUserId(), id, status);
        return Result.success();
    }
}

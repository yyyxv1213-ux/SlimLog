package com.slimlog.modules.profile.controller;

import com.slimlog.common.Result;
import com.slimlog.modules.profile.ProfileService;
import com.slimlog.modules.profile.dto.ProfileRequest;
import com.slimlog.modules.profile.dto.ProfileVO;
import com.slimlog.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 个人基础信息接口
 */
@Tag(name = "基础信息模块", description = "身高、性别、生日、活动水平等")
@RestController
@RequestMapping("/profile")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @Operation(summary = "获取当前用户基础信息")
    @GetMapping
    public Result<ProfileVO> get() {
        return Result.success(profileService.getProfile(SecurityUtils.getUserId()));
    }

    @Operation(summary = "保存当前用户基础信息")
    @PutMapping
    public Result<ProfileVO> save(@Validated @RequestBody ProfileRequest request) {
        return Result.success(profileService.saveProfile(SecurityUtils.getUserId(), request));
    }
}

package com.slimlog.modules.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.slimlog.common.BizException;
import com.slimlog.common.ErrorCode;
import com.slimlog.common.PageResult;
import com.slimlog.entity.FoodItem;
import com.slimlog.entity.SysUser;
import com.slimlog.mapper.FoodItemMapper;
import com.slimlog.mapper.SysUserMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 管理端服务：用户管理 + 食物库管理
 */
@Service
public class AdminService {

    private final SysUserMapper userMapper;
    private final FoodItemMapper foodMapper;

    public AdminService(SysUserMapper userMapper, FoodItemMapper foodMapper) {
        this.userMapper = userMapper;
        this.foodMapper = foodMapper;
    }

    public PageResult<SysUser> pageUsers(int page, int size, String keyword) {
        Page<SysUser> p = new Page<>(page, size);
        LambdaQueryWrapper<SysUser> qw = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            qw.and(w -> w.like(SysUser::getUsername, keyword)
                    .or().like(SysUser::getNickname, keyword));
        }
        qw.orderByDesc(SysUser::getCreateTime);
        userMapper.selectPage(p, qw);
        return PageResult.of(p);
    }

    public void updateUserStatus(Long currentUserId, Long id, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new BizException(ErrorCode.PARAM_ERROR, "状态值不合法");
        }
        if (id.equals(currentUserId)) {
            throw new BizException(ErrorCode.PARAM_ERROR, "不能修改自己的状态");
        }
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BizException(ErrorCode.RECORD_NOT_FOUND, "用户不存在");
        }
        user.setStatus(status);
        userMapper.updateById(user);
    }

    public PageResult<FoodItem> pageFoods(int page, int size, String keyword, Long categoryId) {
        Page<FoodItem> p = new Page<>(page, size);
        LambdaQueryWrapper<FoodItem> qw = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            qw.and(w -> w.like(FoodItem::getName, keyword)
                    .or().like(FoodItem::getNamePinyin, keyword));
        }
        if (categoryId != null) {
            qw.eq(FoodItem::getCategoryId, categoryId);
        }
        qw.orderByDesc(FoodItem::getIsCommon).orderByAsc(FoodItem::getId);
        foodMapper.selectPage(p, qw);
        return PageResult.of(p);
    }

    public FoodItem createFood(Long userId, FoodItem food) {
        if (food.getName() == null || food.getName().trim().isEmpty()) {
            throw new BizException(ErrorCode.PARAM_ERROR, "食物名称必填");
        }
        food.setId(null);
        food.setCreateBy(userId);
        foodMapper.insert(food);
        return food;
    }

    public FoodItem updateFood(Long id, FoodItem food) {
        FoodItem exist = foodMapper.selectById(id);
        if (exist == null) {
            throw new BizException(ErrorCode.RECORD_NOT_FOUND, "食物不存在");
        }
        food.setId(id);
        food.setCreateBy(exist.getCreateBy());
        foodMapper.updateById(food);
        return food;
    }

    public void deleteFood(Long id) {
        FoodItem exist = foodMapper.selectById(id);
        if (exist == null) {
            throw new BizException(ErrorCode.RECORD_NOT_FOUND, "食物不存在");
        }
        foodMapper.deleteById(id);
    }
}

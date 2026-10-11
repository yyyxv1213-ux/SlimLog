package com.slimlog.modules.diet;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.slimlog.common.PageResult;
import com.slimlog.entity.FoodCategory;
import com.slimlog.entity.FoodItem;
import com.slimlog.mapper.FoodCategoryMapper;
import com.slimlog.mapper.FoodItemMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 食物营养库：分类 + 搜索 + 常见食物
 */
@Service
public class FoodService {

    private final FoodItemMapper foodMapper;
    private final FoodCategoryMapper categoryMapper;

    public FoodService(FoodItemMapper foodMapper, FoodCategoryMapper categoryMapper) {
        this.foodMapper = foodMapper;
        this.categoryMapper = categoryMapper;
    }

    public List<FoodCategory> listCategories() {
        return categoryMapper.selectList(
                new LambdaQueryWrapper<FoodCategory>().orderByAsc(FoodCategory::getSort));
    }

    /** 名称或拼音模糊搜索，可按分类过滤，常见食物排前面 */
    public PageResult<FoodItem> search(String keyword, Long categoryId, long current, long size) {
        Page<FoodItem> page = new Page<>(current, size);
        LambdaQueryWrapper<FoodItem> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(FoodItem::getName, keyword)
                    .or().like(FoodItem::getNamePinyin, keyword.toLowerCase()));
        }
        if (categoryId != null) {
            wrapper.eq(FoodItem::getCategoryId, categoryId);
        }
        wrapper.orderByDesc(FoodItem::getIsCommon).orderByAsc(FoodItem::getId);
        foodMapper.selectPage(page, wrapper);
        return PageResult.of(page);
    }

    /** 常见食物，给快速添加用，最多 20 个 */
    public List<FoodItem> commonFoods() {
        return foodMapper.selectList(
                new LambdaQueryWrapper<FoodItem>()
                        .eq(FoodItem::getIsCommon, 1)
                        .orderByAsc(FoodItem::getId)
                        .last("limit 20"));
    }
}

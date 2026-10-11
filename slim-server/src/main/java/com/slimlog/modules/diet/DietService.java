package com.slimlog.modules.diet;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.slimlog.common.BizException;
import com.slimlog.common.ErrorCode;
import com.slimlog.entity.DietRecord;
import com.slimlog.entity.DietRecordItem;
import com.slimlog.entity.FoodItem;
import com.slimlog.mapper.DietRecordItemMapper;
import com.slimlog.mapper.DietRecordMapper;
import com.slimlog.mapper.FoodItemMapper;
import com.slimlog.modules.diet.dto.DietItemRequest;
import com.slimlog.modules.diet.dto.DietSaveRequest;
import com.slimlog.modules.diet.dto.DietSummaryVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 饮食记录服务：按日按餐次保存，营养按可食部折算后快照
 */
@Service
public class DietService {

    private static final Set<String> MEAL_TYPES = new HashSet<>(Arrays.asList("breakfast", "lunch", "dinner", "snack"));

    private final DietRecordMapper recordMapper;
    private final DietRecordItemMapper itemMapper;
    private final FoodItemMapper foodMapper;

    public DietService(DietRecordMapper recordMapper, DietRecordItemMapper itemMapper, FoodItemMapper foodMapper) {
        this.recordMapper = recordMapper;
        this.itemMapper = itemMapper;
        this.foodMapper = foodMapper;
    }

    /** 当天所有餐次的记录（带明细） */
    public List<DietRecord> getByDate(Long userId, LocalDate date) {
        List<DietRecord> records = recordMapper.selectList(
                new LambdaQueryWrapper<DietRecord>()
                        .eq(DietRecord::getUserId, userId)
                        .eq(DietRecord::getRecordDate, date)
                        .orderByAsc(DietRecord::getId));
        for (DietRecord r : records) {
            r.setItems(itemMapper.selectList(
                    new LambdaQueryWrapper<DietRecordItem>()
                            .eq(DietRecordItem::getDietRecordId, r.getId())
                            .orderByAsc(DietRecordItem::getId)));
        }
        return records;
    }

    /** 保存一餐：当天同餐次已有记录则先覆盖 */
    @Transactional(rollbackFor = Exception.class)
    public DietRecord saveMeal(Long userId, DietSaveRequest request) {
        String meal = request.getMealType().toLowerCase();
        if (!MEAL_TYPES.contains(meal)) {
            throw new BizException(ErrorCode.PARAM_ERROR, "餐次只支持 breakfast/lunch/dinner/snack");
        }
        // 先把所有食物查出来校验，避免插了一半才发现食物不存在
        List<FoodItem> foods = new ArrayList<>();
        for (DietItemRequest req : request.getItems()) {
            FoodItem food = foodMapper.selectById(req.getFoodItemId());
            if (food == null) {
                throw new BizException(ErrorCode.FOOD_NOT_FOUND, "食物不存在，id=" + req.getFoodItemId());
            }
            foods.add(food);
        }
        // 覆盖旧记录
        DietRecord old = recordMapper.selectOne(
                new LambdaQueryWrapper<DietRecord>()
                        .eq(DietRecord::getUserId, userId)
                        .eq(DietRecord::getRecordDate, request.getRecordDate())
                        .eq(DietRecord::getMealType, meal));
        if (old != null) {
            itemMapper.delete(new LambdaQueryWrapper<DietRecordItem>()
                    .eq(DietRecordItem::getDietRecordId, old.getId()));
            recordMapper.deleteById(old.getId());
        }
        DietRecord record = new DietRecord();
        record.setUserId(userId);
        record.setRecordDate(request.getRecordDate());
        record.setMealType(meal);
        recordMapper.insert(record);

        List<DietRecordItem> items = new ArrayList<>();
        for (int i = 0; i < request.getItems().size(); i++) {
            DietRecordItem item = calcItem(foods.get(i), request.getItems().get(i));
            item.setDietRecordId(record.getId());
            itemMapper.insert(item);
            items.add(item);
        }
        record.setItems(items);
        return record;
    }

    /** 删除一餐（连明细一起删），只能删自己的 */
    @Transactional(rollbackFor = Exception.class)
    public void deleteMeal(Long userId, Long id) {
        DietRecord record = recordMapper.selectById(id);
        if (record == null || !userId.equals(record.getUserId())) {
            throw new BizException(ErrorCode.RECORD_NOT_FOUND, "记录不存在或无权操作");
        }
        itemMapper.delete(new LambdaQueryWrapper<DietRecordItem>()
                .eq(DietRecordItem::getDietRecordId, id));
        recordMapper.deleteById(id);
    }

    /** 当天营养汇总 */
    public DietSummaryVO dailySummary(Long userId, LocalDate date) {
        List<DietRecord> records = getByDate(userId, date);
        DietSummaryVO sum = new DietSummaryVO();
        Map<String, BigDecimal> mealMap = new LinkedHashMap<>();
        for (String m : new String[]{"breakfast", "lunch", "dinner", "snack"}) {
            mealMap.put(m, BigDecimal.ZERO);
        }
        for (DietRecord r : records) {
            if (r.getItems() == null) continue;
            BigDecimal mealCal = BigDecimal.ZERO;
            for (DietRecordItem it : r.getItems()) {
                sum.setCalories(sum.getCalories().add(it.getCalories()));
                sum.setProtein(sum.getProtein().add(it.getProtein()));
                sum.setFat(sum.getFat().add(it.getFat()));
                sum.setCarb(sum.getCarb().add(it.getCarb()));
                sum.setFiber(sum.getFiber().add(it.getFiber()));
                sum.setSodium(sum.getSodium().add(it.getSodium()));
                mealCal = mealCal.add(it.getCalories());
            }
            mealMap.put(r.getMealType(), mealCal.setScale(1, RoundingMode.HALF_UP));
        }
        sum.setCalories(sum.getCalories().setScale(1, RoundingMode.HALF_UP));
        sum.setProtein(sum.getProtein().setScale(1, RoundingMode.HALF_UP));
        sum.setFat(sum.getFat().setScale(1, RoundingMode.HALF_UP));
        sum.setCarb(sum.getCarb().setScale(1, RoundingMode.HALF_UP));
        sum.setFiber(sum.getFiber().setScale(1, RoundingMode.HALF_UP));
        sum.setSodium(sum.getSodium().setScale(1, RoundingMode.HALF_UP));
        List<DietSummaryVO.MealCalories> meals = new ArrayList<>();
        for (Map.Entry<String, BigDecimal> e : mealMap.entrySet()) {
            meals.add(new DietSummaryVO.MealCalories(e.getKey(), e.getValue()));
        }
        sum.setMeals(meals);
        return sum;
    }

    /** 按可食部折算：实际营养 = 数量(g) × 可食部比例 / 100 × 每100g含量 */
    private DietRecordItem calcItem(FoodItem food, DietItemRequest req) {
        BigDecimal ratio = food.getEdibleRatio() == null ? BigDecimal.ONE : food.getEdibleRatio();
        BigDecimal actual = req.getQuantityG().multiply(ratio);
        BigDecimal factor = actual.divide(new BigDecimal("100"), 6, RoundingMode.HALF_UP);
        DietRecordItem item = new DietRecordItem();
        item.setFoodItemId(food.getId());
        item.setFoodName(food.getName());
        item.setQuantityG(req.getQuantityG());
        item.setUnit(req.getUnit());
        item.setCalories(food.getCalories().multiply(factor).setScale(1, RoundingMode.HALF_UP));
        item.setProtein(food.getProtein().multiply(factor).setScale(1, RoundingMode.HALF_UP));
        item.setFat(food.getFat().multiply(factor).setScale(1, RoundingMode.HALF_UP));
        item.setCarb(food.getCarb().multiply(factor).setScale(1, RoundingMode.HALF_UP));
        item.setFiber(food.getFiber().multiply(factor).setScale(1, RoundingMode.HALF_UP));
        item.setSodium(food.getSodium().multiply(factor).setScale(1, RoundingMode.HALF_UP));
        return item;
    }
}

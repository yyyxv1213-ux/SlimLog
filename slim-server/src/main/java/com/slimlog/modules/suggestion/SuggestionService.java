package com.slimlog.modules.suggestion;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.slimlog.entity.DietSuggestion;
import com.slimlog.entity.FoodItem;
import com.slimlog.entity.NutritionTarget;
import com.slimlog.mapper.DietSuggestionMapper;
import com.slimlog.mapper.FoodItemMapper;
import com.slimlog.modules.diet.DietService;
import com.slimlog.modules.diet.dto.DietSummaryVO;
import com.slimlog.modules.nutrition.NutritionService;
import com.slimlog.modules.suggestion.dto.SuggestionItem;
import com.slimlog.modules.suggestion.dto.SuggestionItem.FoodBrief;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 缺口替换建议引擎：对比当日摄入与目标，给缺口推荐、给超标警告
 */
@Service
public class SuggestionService {

    private final NutritionService nutritionService;
    private final DietService dietService;
    private final FoodItemMapper foodMapper;
    private final DietSuggestionMapper suggestionMapper;
    private final ObjectMapper objectMapper;

    public SuggestionService(NutritionService nutritionService, DietService dietService,
                             FoodItemMapper foodMapper, DietSuggestionMapper suggestionMapper,
                             ObjectMapper objectMapper) {
        this.nutritionService = nutritionService;
        this.dietService = dietService;
        this.foodMapper = foodMapper;
        this.suggestionMapper = suggestionMapper;
        this.objectMapper = objectMapper;
    }

    /** 取某天建议，有快照就反序列化返回，没有就现场生成 */
    public List<SuggestionItem> getSuggestion(Long userId, LocalDate date) {
        LocalDate day = date == null ? LocalDate.now() : date;
        DietSuggestion latest = suggestionMapper.selectOne(
                new LambdaQueryWrapper<DietSuggestion>()
                        .eq(DietSuggestion::getUserId, userId)
                        .eq(DietSuggestion::getRecordDate, day)
                        .orderByDesc(DietSuggestion::getId)
                        .last("limit 1"));
        if (latest != null) {
            try {
                return objectMapper.readValue(latest.getContent(),
                        new TypeReference<List<SuggestionItem>>() {});
            } catch (Exception e) {
                // 老数据解析不了就重新生成一份
            }
        }
        return generate(userId, day);
    }

    public List<SuggestionItem> regenerate(Long userId) {
        return generate(userId, LocalDate.now());
    }

    @Transactional(rollbackFor = Exception.class)
    public List<SuggestionItem> generate(Long userId, LocalDate day) {
        NutritionTarget target = nutritionService.getTarget(userId, day);
        DietSummaryVO intake = dietService.dailySummary(userId, day);
        List<SuggestionItem> items = buildItems(target, intake);

        // 快照留存，序列化失败也不影响接口返回
        try {
            DietSuggestion snapshot = new DietSuggestion();
            snapshot.setUserId(userId);
            snapshot.setRecordDate(day);
            snapshot.setContent(objectMapper.writeValueAsString(items));
            suggestionMapper.insert(snapshot);
        } catch (Exception ignored) {
        }
        return items;
    }

    private List<SuggestionItem> buildItems(NutritionTarget target, DietSummaryVO intake) {
        List<SuggestionItem> items = new ArrayList<>();

        BigDecimal calGap = target.getCalories().subtract(intake.getCalories());
        BigDecimal proteinGap = target.getProtein().subtract(intake.getProtein());
        BigDecimal fiberGap = target.getFiber().subtract(intake.getFiber());
        BigDecimal sodiumGap = target.getSodium().subtract(intake.getSodium());

        // 1. 热量总评
        BigDecimal pct = target.getCalories().signum() == 0
                ? BigDecimal.ZERO
                : intake.getCalories().divide(target.getCalories(), 2, RoundingMode.HALF_UP);
        SuggestionItem overall = new SuggestionItem();
        if (pct.compareTo(new BigDecimal("0.9")) >= 0 && pct.compareTo(new BigDecimal("1.1")) <= 0) {
            overall.setType("good");
            overall.setTitle("今日热量摄入很均衡");
            overall.setDetail(String.format("目标 %s kcal，已摄入 %s kcal，达成率 %d%%。",
                    target.getCalories(), intake.getCalories(), pct.multiply(new BigDecimal("100")).intValue()));
        } else if (pct.compareTo(new BigDecimal("0.9")) < 0) {
            overall.setType("info");
            overall.setTitle("热量摄入不足");
            overall.setDetail(String.format("还差约 %s kcal 才到目标，可在加餐补充优质蛋白或复合碳水。",
                    calGap.setScale(0, RoundingMode.HALF_UP)));
        } else {
            overall.setType("warn");
            overall.setTitle("热量已超标");
            BigDecimal over = calGap.abs();
            overall.setDetail(String.format("已超出目标约 %s kcal，%s。",
                    over.setScale(0, RoundingMode.HALF_UP), biggestMealTip(intake)));
        }
        items.add(overall);

        // 2. 蛋白质
        SuggestionItem protein = new SuggestionItem();
        if (proteinGap.compareTo(new BigDecimal("10")) > 0) {
            protein.setType("info");
            protein.setTitle("蛋白质不够，还差 " + proteinGap.setScale(0, RoundingMode.HALF_UP) + " g");
            protein.setDetail("高蛋白食物饱腹感强、还能保住肌肉，下面这些单位热量蛋白密度最高：");
            protein.setFoods(topProteinDensity(4));
        } else if (proteinGap.compareTo(new BigDecimal("-10")) >= 0) {
            protein.setType("good");
            protein.setTitle("蛋白质摄入达标");
            protein.setDetail("继续保持这个量。");
        } else {
            protein.setType("info");
            protein.setTitle("蛋白质已充足");
            protein.setDetail("不用刻意再补，多余的蛋白会被当热量消耗掉。");
        }
        items.add(protein);

        // 3. 膳食纤维
        SuggestionItem fiber = new SuggestionItem();
        if (fiberGap.compareTo(new BigDecimal("5")) > 0) {
            fiber.setType("info");
            fiber.setTitle("膳食纤维还差 " + fiberGap.setScale(0, RoundingMode.HALF_UP) + " g");
            fiber.setDetail("多吃蔬菜、全谷和豆类，有助于控糖和肠道健康，推荐：");
            fiber.setFoods(topFiber(4));
        } else {
            fiber.setType("good");
            fiber.setTitle("膳食纤维达标");
            fiber.setDetail("每天 25g 左右就不错。");
        }
        items.add(fiber);

        // 4. 钠（盐）
        if (sodiumGap.compareTo(BigDecimal.ZERO) < 0) {
            SuggestionItem sodium = new SuggestionItem();
            sodium.setType("warn");
            sodium.setTitle("钠（盐）摄入超标");
            sodium.setDetail(String.format("今日钠 %s mg，已超过建议上限 %s mg。少放酱油、少吃腌制和加工食品。",
                    intake.getSodium().setScale(0, RoundingMode.HALF_UP),
                    target.getSodium().setScale(0, RoundingMode.HALF_UP)));
            items.add(sodium);
        }
        return items;
    }

    private String biggestMealTip(DietSummaryVO intake) {
        if (intake.getMeals() == null || intake.getMeals().isEmpty()) {
            return "明天注意控制总量";
        }
        DietSummaryVO.MealCalories top = intake.getMeals().stream()
                .max(Comparator.comparing(DietSummaryVO.MealCalories::getCalories))
                .orElse(null);
        if (top == null || top.getCalories() == null || top.getCalories().signum() == 0) {
            return "明天注意控制总量";
        }
        String name = mealName(top.getMealType());
        return name + " 吃得最多（" + top.getCalories().setScale(0, RoundingMode.HALF_UP) + " kcal），可适当减少";
    }

    private String mealName(String key) {
        switch (key) {
            case "breakfast": return "早餐";
            case "lunch": return "午餐";
            case "dinner": return "晚餐";
            case "snack": return "加餐";
            default: return "这一餐";
        }
    }

    /** 按蛋白密度（蛋白 g / 热量 kcal）排序，密度越高越适合补蛋白 */
    private List<FoodBrief> topProteinDensity(int n) {
        List<FoodItem> all = foodMapper.selectList(null);
        return all.stream()
                .filter(f -> f.getCalories() != null && f.getCalories().signum() > 0)
                .sorted(Comparator.comparing((FoodItem f) ->
                        f.getProtein().divide(f.getCalories(), 4, RoundingMode.HALF_UP)).reversed())
                .limit(n)
                .map(f -> new FoodBrief(f.getId(), f.getName()))
                .collect(Collectors.toList());
    }

    private List<FoodBrief> topFiber(int n) {
        List<FoodItem> all = foodMapper.selectList(null);
        return all.stream()
                .sorted(Comparator.comparing(FoodItem::getFiber).reversed())
                .limit(n)
                .map(f -> new FoodBrief(f.getId(), f.getName()))
                .collect(Collectors.toList());
    }
}

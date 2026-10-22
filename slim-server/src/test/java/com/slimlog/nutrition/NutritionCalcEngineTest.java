package com.slimlog.nutrition;

import com.slimlog.common.BizException;
import com.slimlog.entity.NutritionTarget;
import com.slimlog.modules.nutrition.NutritionCalcEngine;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 营养计算引擎单测：主要盯住 BMR 公式和宏量能量守恒
 */
class NutritionCalcEngineTest {

    private final NutritionCalcEngine engine = new NutritionCalcEngine();

    private static BigDecimal bd(String v) {
        return new BigDecimal(v);
    }

    @Test
    void bmr_male_mifflin() {
        // 男 30 岁 175cm 70kg：10*70 + 6.25*175 - 5*30 + 5 = 1648.75 ≈ 1649
        BigDecimal bmr = engine.calcBmr("male", bd("70"), bd("175"), 30);
        assertEquals(0, bd("1649").compareTo(bmr));
    }

    @Test
    void bmr_female_mifflin() {
        // 女 25 岁 165cm 60kg：10*60 + 6.25*165 - 5*25 - 161 = 1345.25 ≈ 1345
        BigDecimal bmr = engine.calcBmr("female", bd("60"), bd("165"), 25);
        assertEquals(0, bd("1345").compareTo(bmr));
    }

    @Test
    void tdee_activity_factor() {
        // 1649 * 1.55(moderate) = 2555.95 ≈ 2556
        BigDecimal tdee = engine.calcTdee(bd("1649"), "moderate");
        assertEquals(0, bd("2556").compareTo(tdee));
    }

    @Test
    void target_maintain_macro_balance() {
        NutritionTarget t = engine.calcTarget("male", LocalDate.of(1996, 1, 1),
                bd("175"), bd("70"), "moderate", "maintain", null, LocalDate.now());
        // 蛋白 1.6*70=112，脂肪 0.9*70=63
        assertEquals(0, bd("112").compareTo(t.getProtein()));
        assertEquals(0, bd("63").compareTo(t.getFat()));
        // 三大产能营养素热量之和应约等于目标热量（取整误差 ±4 以内）
        int sum = t.getProtein().intValue() * 4 + t.getFat().intValue() * 9 + t.getCarb().intValue() * 4;
        assertTrue(Math.abs(sum - t.getCalories().intValue()) <= 4,
                "宏量热量 " + sum + " 与目标 " + t.getCalories() + " 偏差过大");
    }

    @Test
    void target_lose_lower_than_maintain() {
        LocalDate bday = LocalDate.of(1996, 1, 1);
        NutritionTarget maintain = engine.calcTarget("male", bday, bd("175"), bd("70"), "moderate", "maintain", null, LocalDate.now());
        NutritionTarget lose = engine.calcTarget("male", bday, bd("175"), bd("70"), "moderate", "lose", null, LocalDate.now());
        // 减重比维持少 500 kcal（此例不触发 BMR 钳制）
        assertEquals(0, bd("500").compareTo(maintain.getCalories().subtract(lose.getCalories())));
        // 减重蛋白给得更高（2.0 vs 1.6 g/kg）
        assertTrue(lose.getProtein().compareTo(maintain.getProtein()) > 0);
    }

    @Test
    void target_lose_not_below_bmr() {
        // 瘦小久坐男性：BMR≈1193，TDEE(sedentary)≈1432，减重-500 会低于 BMR，必须钳回 BMR
        NutritionTarget lose = engine.calcTarget("male", LocalDate.of(1996, 1, 1),
                bd("150"), bd("40"), "sedentary", "lose", null, LocalDate.now());
        BigDecimal bmr = engine.calcBmr("male", bd("40"), bd("150"), 30);
        assertTrue(lose.getCalories().compareTo(bmr) >= 0,
                "减重目标 " + lose.getCalories() + " 不应低于 BMR " + bmr);
    }

    @Test
    void target_incomplete_profile_throws() {
        // 缺性别
        assertThrows(BizException.class, () ->
                engine.calcTarget(null, LocalDate.of(1996, 1, 1), bd("175"), bd("70"), "moderate", "maintain", null, LocalDate.now()));
        // 缺活动水平
        assertThrows(BizException.class, () ->
                engine.calcTarget("male", LocalDate.of(1996, 1, 1), bd("175"), bd("70"), null, "maintain", null, LocalDate.now()));
    }
}

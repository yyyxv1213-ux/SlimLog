package com.slimlog.modules.nutrition;

import com.slimlog.common.BizException;
import com.slimlog.common.ErrorCode;
import com.slimlog.entity.NutritionTarget;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/**
 * 营养目标计算引擎（核心算法）
 *
 * 1. BMR 用 Mifflin-St Jeor 公式
 *    男：10×体重 + 6.25×身高 − 5×年龄 + 5
 *    女：10×体重 + 6.25×身高 − 5×年龄 − 161
 * 2. TDEE = BMR × 活动系数
 * 3. 目标热量按目标类型偏移：维持=TDEE，减重=TDEE−500，增重=TDEE+300
 *    减重时不允许低于 BMR（保护基础代谢），整体不低于 1000 kcal
 * 4. 宏量分配：蛋白质按 1.6~2.2 g/kg 体重（目标越激进蛋白越高），
 *    脂肪固定 0.9 g/kg，剩余热量全部给碳水；膳食纤维按 25g/1000kcal 折算
 */
@Component
public class NutritionCalcEngine {

    /** 活动水平 → TDEE 系数（WHO/FAO 推荐） */
    private static final Map<String, BigDecimal> ACTIVITY_FACTOR = new HashMap<>();
    static {
        ACTIVITY_FACTOR.put("sedentary", new BigDecimal("1.2"));
        ACTIVITY_FACTOR.put("light", new BigDecimal("1.375"));
        ACTIVITY_FACTOR.put("moderate", new BigDecimal("1.55"));
        ACTIVITY_FACTOR.put("active", new BigDecimal("1.725"));
        ACTIVITY_FACTOR.put("extra", new BigDecimal("1.9"));
    }

    /** 不同目标下的蛋白质供给 g/kg 体重 */
    private static final Map<String, BigDecimal> PROTEIN_PER_KG = new HashMap<>();
    static {
        PROTEIN_PER_KG.put("lose", new BigDecimal("2.0"));
        PROTEIN_PER_KG.put("maintain", new BigDecimal("1.6"));
        PROTEIN_PER_KG.put("gain", new BigDecimal("2.2"));
    }

    private static final BigDecimal FAT_PER_KG = new BigDecimal("0.9");
    private static final BigDecimal FIBER_PER_KCAL = new BigDecimal("0.025"); // 25g / 1000kcal
    private static final BigDecimal SODIUM_LIMIT = new BigDecimal("2000");    // mg，中国居民上限
    private static final BigDecimal MIN_CALORIES = new BigDecimal("1000");
    private static final BigDecimal KCAL_PROTEIN = new BigDecimal("4");
    private static final BigDecimal KCAL_FAT = new BigDecimal("9");
    private static final BigDecimal KCAL_CARB = new BigDecimal("4");

    /** Mifflin-St Jeor BMR */
    public BigDecimal calcBmr(String gender, BigDecimal weightKg, BigDecimal heightCm, int age) {
        if (weightKg == null || heightCm == null) {
            throw new BizException(ErrorCode.PROFILE_INCOMPLETE, "缺少体重或身高，无法计算 BMR");
        }
        BigDecimal base = new BigDecimal("10").multiply(weightKg)
                .add(new BigDecimal("6.25").multiply(heightCm))
                .subtract(new BigDecimal("5").multiply(new BigDecimal(age)));
        BigDecimal bmr;
        if ("male".equalsIgnoreCase(gender)) {
            bmr = base.add(new BigDecimal("5"));
        } else if ("female".equalsIgnoreCase(gender)) {
            bmr = base.subtract(new BigDecimal("161"));
        } else {
            throw new BizException(ErrorCode.PROFILE_INCOMPLETE, "性别信息缺失，无法计算 BMR");
        }
        return bmr.setScale(0, RoundingMode.HALF_UP);
    }

    /** BMR × 活动系数 */
    public BigDecimal calcTdee(BigDecimal bmr, String activityLevel) {
        BigDecimal factor = ACTIVITY_FACTOR.get(activityLevel == null ? "" : activityLevel.toLowerCase());
        if (factor == null) {
            throw new BizException(ErrorCode.PROFILE_INCOMPLETE, "活动水平缺失，无法计算 TDEE");
        }
        return bmr.multiply(factor).setScale(0, RoundingMode.HALF_UP);
    }

    /**
     * 计算完整营养目标
     * @param goalType lose / maintain / gain，缺省按 maintain
     */
    public NutritionTarget calcTarget(String gender, LocalDate birthday, BigDecimal heightCm,
                                      BigDecimal weightKg, String activityLevel, String goalType,
                                      BigDecimal targetWeight, LocalDate effectiveDate) {
        if (birthday == null) {
            throw new BizException(ErrorCode.PROFILE_INCOMPLETE, "生日缺失，无法计算年龄");
        }
        // 体重优先用最新称重，没有就拿目标体重兜底，都没有就算不了
        BigDecimal weight = weightKg != null ? weightKg : targetWeight;
        if (weight == null) {
            throw new BizException(ErrorCode.PROFILE_INCOMPLETE, "还没有体重记录，也没设目标体重，无法计算");
        }
        int age = java.time.Period.between(birthday, LocalDate.now()).getYears();
        if (age <= 0 || age > 120) {
            throw new BizException(ErrorCode.PROFILE_INCOMPLETE, "年龄不合法，请检查生日");
        }

        BigDecimal bmr = calcBmr(gender, weight, heightCm, age);
        BigDecimal tdee = calcTdee(bmr, activityLevel);

        String goal = (goalType == null || goalType.isEmpty()) ? "maintain" : goalType.toLowerCase();
        BigDecimal targetCal;
        switch (goal) {
            case "lose":
                targetCal = tdee.subtract(new BigDecimal("500"));
                // 减重也不能低于基础代谢，否则掉肌肉、伤代谢
                targetCal = targetCal.max(bmr);
                break;
            case "gain":
                targetCal = tdee.add(new BigDecimal("300"));
                break;
            default:
                targetCal = tdee;
        }
        targetCal = targetCal.max(MIN_CALORIES);

        BigDecimal proteinPerKg = PROTEIN_PER_KG.getOrDefault(goal, PROTEIN_PER_KG.get("maintain"));
        BigDecimal protein = weight.multiply(proteinPerKg).setScale(0, RoundingMode.HALF_UP);
        BigDecimal fat = weight.multiply(FAT_PER_KG).setScale(0, RoundingMode.HALF_UP);

        BigDecimal proteinCal = protein.multiply(KCAL_PROTEIN);
        BigDecimal fatCal = fat.multiply(KCAL_FAT);
        BigDecimal carbCal = targetCal.subtract(proteinCal).subtract(fatCal);
        if (carbCal.compareTo(BigDecimal.ZERO) < 0) {
            carbCal = BigDecimal.ZERO;
        }
        BigDecimal carb = carbCal.divide(KCAL_CARB, 0, RoundingMode.HALF_UP);
        BigDecimal fiber = targetCal.multiply(FIBER_PER_KCAL).setScale(0, RoundingMode.HALF_UP);

        NutritionTarget target = new NutritionTarget();
        target.setEffectiveDate(effectiveDate);
        target.setCalories(targetCal);
        target.setProtein(protein);
        target.setFat(fat);
        target.setCarb(carb);
        target.setFiber(fiber);
        target.setSodium(SODIUM_LIMIT);
        target.setSource("calc");
        return target;
    }
}

package com.slimlog.modules.nutrition;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.slimlog.common.BizException;
import com.slimlog.common.ErrorCode;
import com.slimlog.entity.BodyMetricRecord;
import com.slimlog.entity.NutritionTarget;
import com.slimlog.entity.UserProfile;
import com.slimlog.mapper.BodyMetricRecordMapper;
import com.slimlog.mapper.NutritionTargetMapper;
import com.slimlog.mapper.UserProfileMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 营养目标服务：按天动态生成，留存历史不覆盖旧记录
 */
@Service
public class NutritionService {

    private final UserProfileMapper profileMapper;
    private final BodyMetricRecordMapper metricMapper;
    private final NutritionTargetMapper targetMapper;
    private final NutritionCalcEngine calcEngine;

    public NutritionService(UserProfileMapper profileMapper, BodyMetricRecordMapper metricMapper,
                            NutritionTargetMapper targetMapper, NutritionCalcEngine calcEngine) {
        this.profileMapper = profileMapper;
        this.metricMapper = metricMapper;
        this.targetMapper = targetMapper;
        this.calcEngine = calcEngine;
    }

    /** 取某天的目标：有就返回，没有就现场算一个并落库 */
    public NutritionTarget getTarget(Long userId, LocalDate date) {
        LocalDate day = date == null ? LocalDate.now() : date;
        NutritionTarget exist = targetMapper.selectOne(
                new LambdaQueryWrapper<NutritionTarget>()
                        .eq(NutritionTarget::getUserId, userId)
                        .eq(NutritionTarget::getEffectiveDate, day)
                        .last("limit 1"));
        if (exist != null) {
            return exist;
        }
        return generate(userId, day);
    }

    /** 强制按最新基础信息重新生成当天目标（覆盖当天已有的计算记录） */
    public NutritionTarget regenerate(Long userId) {
        return generate(userId, LocalDate.now());
    }

    private NutritionTarget generate(Long userId, LocalDate day) {
        UserProfile profile = profileMapper.selectById(userId);
        if (profile == null || profile.getGender() == null || profile.getBirthday() == null
                || profile.getHeightCm() == null || profile.getActivityLevel() == null) {
            throw new BizException(ErrorCode.PROFILE_INCOMPLETE);
        }
        BigDecimal latestWeight = getLatestWeight(userId);
        NutritionTarget target = calcEngine.calcTarget(
                profile.getGender(), profile.getBirthday(), profile.getHeightCm(),
                latestWeight, profile.getActivityLevel(), profile.getGoalType(),
                profile.getTargetWeight(), day);
        target.setUserId(userId);
        if (profile.getWaterGoalMl() != null) {
            target.setWaterMl(profile.getWaterGoalMl());
        } else {
            target.setWaterMl(1800);
        }
        // 同一天已有计算记录就覆盖，没有就新增（手动改的 source=manual 不在这里覆盖）
        NutritionTarget old = targetMapper.selectOne(
                new LambdaQueryWrapper<NutritionTarget>()
                        .eq(NutritionTarget::getUserId, userId)
                        .eq(NutritionTarget::getEffectiveDate, day)
                        .eq(NutritionTarget::getSource, "calc")
                        .last("limit 1"));
        if (old != null) {
            target.setId(old.getId());
            targetMapper.updateById(target);
        } else {
            targetMapper.insert(target);
        }
        return target;
    }

    private BigDecimal getLatestWeight(Long userId) {
        BodyMetricRecord latest = metricMapper.selectOne(
                new LambdaQueryWrapper<BodyMetricRecord>()
                        .eq(BodyMetricRecord::getUserId, userId)
                        .orderByDesc(BodyMetricRecord::getRecordDate)
                        .last("limit 1"));
        return latest == null ? null : latest.getWeightKg();
    }
}

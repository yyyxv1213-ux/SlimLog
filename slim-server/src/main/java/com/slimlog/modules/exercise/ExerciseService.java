package com.slimlog.modules.exercise;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.slimlog.common.BizException;
import com.slimlog.common.ErrorCode;
import com.slimlog.entity.BodyMetricRecord;
import com.slimlog.entity.ExerciseRecord;
import com.slimlog.entity.ExerciseType;
import com.slimlog.entity.NutritionTarget;
import com.slimlog.mapper.BodyMetricRecordMapper;
import com.slimlog.mapper.ExerciseRecordMapper;
import com.slimlog.mapper.ExerciseTypeMapper;
import com.slimlog.modules.diet.DietService;
import com.slimlog.modules.exercise.dto.EnergyBalanceVO;
import com.slimlog.modules.exercise.dto.ExerciseRecordRequest;
import com.slimlog.modules.exercise.dto.ExerciseRecordVO;
import com.slimlog.modules.nutrition.NutritionService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 运动记录 + 能量天平服务
 * 消耗计算：kcal = MET × 体重kg × 时长min / 60
 */
@Service
public class ExerciseService {

    private final ExerciseTypeMapper typeMapper;
    private final ExerciseRecordMapper recordMapper;
    private final BodyMetricRecordMapper metricMapper;
    private final DietService dietService;
    private final NutritionService nutritionService;

    public ExerciseService(ExerciseTypeMapper typeMapper, ExerciseRecordMapper recordMapper,
                           BodyMetricRecordMapper metricMapper, DietService dietService,
                           NutritionService nutritionService) {
        this.typeMapper = typeMapper;
        this.recordMapper = recordMapper;
        this.metricMapper = metricMapper;
        this.dietService = dietService;
        this.nutritionService = nutritionService;
    }

    public List<ExerciseType> listTypes(String category) {
        LambdaQueryWrapper<ExerciseType> qw = new LambdaQueryWrapper<>();
        if (category != null && !category.isEmpty()) {
            qw.eq(ExerciseType::getCategory, category);
        }
        qw.orderByAsc(ExerciseType::getCategory).orderByAsc(ExerciseType::getId);
        return typeMapper.selectList(qw);
    }

    public List<ExerciseRecordVO> listRecords(Long userId, LocalDate date) {
        LocalDate day = date == null ? LocalDate.now() : date;
        List<ExerciseRecord> records = recordMapper.selectList(
                new LambdaQueryWrapper<ExerciseRecord>()
                        .eq(ExerciseRecord::getUserId, userId)
                        .eq(ExerciseRecord::getRecordDate, day)
                        .orderByDesc(ExerciseRecord::getId));
        if (records.isEmpty()) {
            return new ArrayList<>();
        }
        // 一次把运动类型查出来拼成 name/met
        List<Long> typeIds = records.stream().map(ExerciseRecord::getExerciseTypeId).distinct().collect(Collectors.toList());
        Map<Long, ExerciseType> typeMap = new HashMap<>();
        for (ExerciseType t : typeMapper.selectBatchIds(typeIds)) {
            typeMap.put(t.getId(), t);
        }
        return records.stream().map(r -> {
            ExerciseRecordVO vo = new ExerciseRecordVO();
            vo.setId(r.getId());
            vo.setRecordDate(r.getRecordDate().toString());
            vo.setExerciseTypeId(r.getExerciseTypeId());
            vo.setDurationMin(r.getDurationMin());
            vo.setCaloriesBurned(r.getCaloriesBurned());
            vo.setNote(r.getNote());
            ExerciseType t = typeMap.get(r.getExerciseTypeId());
            if (t != null) {
                vo.setExerciseTypeName(t.getName());
                vo.setMet(t.getMet());
            }
            return vo;
        }).collect(Collectors.toList());
    }

    public ExerciseRecordVO addRecord(Long userId, ExerciseRecordRequest req) {
        if (req.getExerciseTypeId() == null || req.getDurationMin() == null || req.getDurationMin() <= 0) {
            throw new BizException(ErrorCode.PARAM_ERROR, "运动类型和时长（分钟）必填");
        }
        ExerciseType type = typeMapper.selectById(req.getExerciseTypeId());
        if (type == null) {
            throw new BizException(ErrorCode.PARAM_ERROR, "运动类型不存在");
        }
        LocalDate day = req.getRecordDate() == null ? LocalDate.now() : req.getRecordDate();
        BigDecimal weight = getLatestWeight(userId);
        // kcal = MET × kg × min / 60
        BigDecimal burned = type.getMet()
                .multiply(weight)
                .multiply(new BigDecimal(req.getDurationMin()))
                .divide(new BigDecimal("60"), 1, RoundingMode.HALF_UP);

        ExerciseRecord record = new ExerciseRecord();
        record.setUserId(userId);
        record.setRecordDate(day);
        record.setExerciseTypeId(type.getId());
        record.setDurationMin(req.getDurationMin());
        record.setCaloriesBurned(burned);
        record.setNote(req.getNote());
        recordMapper.insert(record);

        ExerciseRecordVO vo = new ExerciseRecordVO();
        vo.setId(record.getId());
        vo.setRecordDate(day.toString());
        vo.setExerciseTypeId(type.getId());
        vo.setExerciseTypeName(type.getName());
        vo.setMet(type.getMet());
        vo.setDurationMin(req.getDurationMin());
        vo.setCaloriesBurned(burned);
        vo.setNote(req.getNote());
        return vo;
    }

    public void deleteRecord(Long userId, Long id) {
        ExerciseRecord record = recordMapper.selectById(id);
        if (record == null || !userId.equals(record.getUserId())) {
            throw new BizException(ErrorCode.RECORD_NOT_FOUND, "记录不存在或无权操作");
        }
        recordMapper.deleteById(id);
    }

    /** 能量天平：摄入 - 消耗 = 净摄入，对比目标 */
    public EnergyBalanceVO getBalance(Long userId, LocalDate date) {
        LocalDate day = date == null ? LocalDate.now() : date;
        EnergyBalanceVO vo = new EnergyBalanceVO();
        vo.setDate(day.toString());

        BigDecimal intake = dietService.dailySummary(userId, day).getCalories();
        BigDecimal burned = BigDecimal.ZERO;
        for (ExerciseRecordVO r : listRecords(userId, day)) {
            if (r.getCaloriesBurned() != null) {
                burned = burned.add(r.getCaloriesBurned());
            }
        }
        vo.setIntakeCalories(intake.setScale(1, RoundingMode.HALF_UP));
        vo.setBurnedCalories(burned.setScale(1, RoundingMode.HALF_UP));
        vo.setNetCalories(intake.subtract(burned).setScale(1, RoundingMode.HALF_UP));

        // 目标可能没设定（信息不全），容错
        try {
            NutritionTarget target = nutritionService.getTarget(userId, day);
            if (target.getCalories() != null) {
                vo.setTargetCalories(target.getCalories().setScale(0, RoundingMode.HALF_UP));
                vo.setRemaining(target.getCalories().subtract(vo.getNetCalories()).setScale(1, RoundingMode.HALF_UP));
            }
        } catch (BizException ignored) {
            // 没目标就不显示目标对比
        }
        return vo;
    }

    /** 取最新体重，没有就用 60 兜底（首次使用还没录体重也能算个大概） */
    private BigDecimal getLatestWeight(Long userId) {
        BodyMetricRecord latest = metricMapper.selectOne(
                new LambdaQueryWrapper<BodyMetricRecord>()
                        .eq(BodyMetricRecord::getUserId, userId)
                        .orderByDesc(BodyMetricRecord::getRecordDate)
                        .last("limit 1"));
        return latest == null ? new BigDecimal("60") : latest.getWeightKg();
    }
}

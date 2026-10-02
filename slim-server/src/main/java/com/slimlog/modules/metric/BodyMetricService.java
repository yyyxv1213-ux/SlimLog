package com.slimlog.modules.metric;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.slimlog.common.ErrorCode;
import com.slimlog.common.BizException;
import com.slimlog.entity.BodyMetricRecord;
import com.slimlog.entity.UserProfile;
import com.slimlog.mapper.BodyMetricRecordMapper;
import com.slimlog.mapper.UserProfileMapper;
import com.slimlog.modules.metric.dto.MetricRequest;
import com.slimlog.modules.metric.dto.MetricVO;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 身体指标服务：按天 upsert + 区间查询 + 最新一条
 */
@Service
public class BodyMetricService {

    private final BodyMetricRecordMapper metricMapper;
    private final UserProfileMapper profileMapper;

    public BodyMetricService(BodyMetricRecordMapper metricMapper, UserProfileMapper profileMapper) {
        this.metricMapper = metricMapper;
        this.profileMapper = profileMapper;
    }

    /** 保存或覆盖当天的指标记录 */
    public MetricVO saveRecord(Long userId, MetricRequest request) {
        LocalDate date = request.getRecordDate() != null ? request.getRecordDate() : LocalDate.now();
        BodyMetricRecord record = metricMapper.selectOne(
                new LambdaQueryWrapper<BodyMetricRecord>()
                        .eq(BodyMetricRecord::getUserId, userId)
                        .eq(BodyMetricRecord::getRecordDate, date));
        boolean isNew = record == null;
        if (isNew) {
            record = new BodyMetricRecord();
            record.setUserId(userId);
            record.setRecordDate(date);
        }
        record.setWeightKg(request.getWeightKg());
        record.setBodyFatRate(request.getBodyFatRate());
        record.setMuscleMass(request.getMuscleMass());
        record.setVisceralFat(request.getVisceralFat());
        record.setWaistCm(request.getWaistCm());
        record.setNote(request.getNote());
        if (isNew) {
            metricMapper.insert(record);
        } else {
            metricMapper.updateById(record);
        }
        return toVO(record, getHeightCm(userId));
    }

    /** 区间内的记录列表，按日期升序，用于画趋势图 */
    public List<MetricVO> listRange(Long userId, LocalDate start, LocalDate end) {
        List<BodyMetricRecord> list = metricMapper.selectList(
                new LambdaQueryWrapper<BodyMetricRecord>()
                        .eq(BodyMetricRecord::getUserId, userId)
                        .ge(BodyMetricRecord::getRecordDate, start)
                        .le(BodyMetricRecord::getRecordDate, end)
                        .orderByAsc(BodyMetricRecord::getRecordDate));
        BigDecimal height = getHeightCm(userId);
        return list.stream().map(r -> toVO(r, height)).collect(Collectors.toList());
    }

    /** 最新一条指标，没有就返回 null */
    public MetricVO getLatest(Long userId) {
        BodyMetricRecord record = metricMapper.selectOne(
                new LambdaQueryWrapper<BodyMetricRecord>()
                        .eq(BodyMetricRecord::getUserId, userId)
                        .orderByDesc(BodyMetricRecord::getRecordDate)
                        .last("limit 1"));
        if (record == null) {
            return null;
        }
        return toVO(record, getHeightCm(userId));
    }

    /** 删除记录，只能删自己的 */
    public void deleteRecord(Long userId, Long id) {
        BodyMetricRecord record = metricMapper.selectById(id);
        if (record == null || !userId.equals(record.getUserId())) {
            throw new BizException(ErrorCode.RECORD_NOT_FOUND, "记录不存在或无权操作");
        }
        metricMapper.deleteById(id);
    }

    private BigDecimal getHeightCm(Long userId) {
        UserProfile profile = profileMapper.selectById(userId);
        return profile == null ? null : profile.getHeightCm();
    }

    private MetricVO toVO(BodyMetricRecord r, BigDecimal heightCm) {
        MetricVO vo = new MetricVO();
        vo.setId(r.getId());
        vo.setRecordDate(r.getRecordDate());
        vo.setWeightKg(r.getWeightKg());
        vo.setBodyFatRate(r.getBodyFatRate());
        vo.setMuscleMass(r.getMuscleMass());
        vo.setVisceralFat(r.getVisceralFat());
        vo.setWaistCm(r.getWaistCm());
        vo.setNote(r.getNote());
        // 有身高才算 BMI
        if (heightCm != null && heightCm.compareTo(BigDecimal.ZERO) > 0 && r.getWeightKg() != null) {
            BigDecimal heightM = heightCm.divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP);
            BigDecimal bmi = r.getWeightKg().divide(heightM.multiply(heightM), 1, RoundingMode.HALF_UP);
            vo.setBmi(bmi);
            vo.setBmiLevel(evalBmiLevel(bmi));
        }
        return vo;
    }

    /** 中国成人 BMI 标准 */
    private String evalBmiLevel(BigDecimal bmi) {
        if (bmi.compareTo(new BigDecimal("18.5")) < 0) return "偏瘦";
        if (bmi.compareTo(new BigDecimal("24")) < 0) return "正常";
        if (bmi.compareTo(new BigDecimal("28")) < 0) return "偏胖";
        return "肥胖";
    }
}

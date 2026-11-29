package com.slimlog.modules.water;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.slimlog.common.BizException;
import com.slimlog.common.ErrorCode;
import com.slimlog.entity.UserProfile;
import com.slimlog.entity.WaterRecord;
import com.slimlog.mapper.UserProfileMapper;
import com.slimlog.mapper.WaterRecordMapper;
import com.slimlog.modules.water.dto.WaterAddRequest;
import com.slimlog.modules.water.dto.WaterDayVO;
import com.slimlog.modules.water.dto.WaterRecordVO;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 饮水记录服务：按天累加，目标取 user_profile.water_goal_ml
 */
@Service
public class WaterService {

    private static final DateTimeFormatter HM = DateTimeFormatter.ofPattern("HH:mm");

    private final WaterRecordMapper recordMapper;
    private final UserProfileMapper profileMapper;

    public WaterService(WaterRecordMapper recordMapper, UserProfileMapper profileMapper) {
        this.recordMapper = recordMapper;
        this.profileMapper = profileMapper;
    }

    public WaterDayVO getToday(Long userId, LocalDate date) {
        LocalDate day = date == null ? LocalDate.now() : date;
        List<WaterRecord> records = recordMapper.selectList(
                new LambdaQueryWrapper<WaterRecord>()
                        .eq(WaterRecord::getUserId, userId)
                        .eq(WaterRecord::getRecordDate, day)
                        .orderByDesc(WaterRecord::getId));
        int total = records.stream().mapToInt(WaterRecord::getAmountMl).sum();

        UserProfile profile = profileMapper.selectById(userId);
        int goal = (profile != null && profile.getWaterGoalMl() != null) ? profile.getWaterGoalMl() : 1800;
        int percent = goal > 0 ? Math.min(100, total * 100 / goal) : 0;

        WaterDayVO vo = new WaterDayVO();
        vo.setDate(day.toString());
        vo.setTotalMl(total);
        vo.setGoalMl(goal);
        vo.setPercent(percent);
        vo.setRecords(records.stream().map(r -> {
            WaterRecordVO v = new WaterRecordVO();
            v.setId(r.getId());
            v.setAmountMl(r.getAmountMl());
            v.setRecordTime(r.getRecordTime() == null ? null : HM.format(r.getRecordTime()));
            return v;
        }).collect(Collectors.toList()));
        return vo;
    }

    public WaterRecordVO add(Long userId, WaterAddRequest request) {
        if (request.getAmountMl() == null || request.getAmountMl() <= 0) {
            throw new BizException(ErrorCode.PARAM_ERROR, "饮水量要大于 0");
        }
        if (request.getAmountMl() > 3000) {
            throw new BizException(ErrorCode.PARAM_ERROR, "单次饮水不能超过 3000ml");
        }
        LocalDate day = request.getRecordDate() == null ? LocalDate.now() : request.getRecordDate();
        WaterRecord record = new WaterRecord();
        record.setUserId(userId);
        record.setRecordDate(day);
        record.setAmountMl(request.getAmountMl());
        record.setRecordTime(LocalDateTime.now());
        recordMapper.insert(record);

        WaterRecordVO vo = new WaterRecordVO();
        vo.setId(record.getId());
        vo.setAmountMl(record.getAmountMl());
        vo.setRecordTime(HM.format(record.getRecordTime()));
        return vo;
    }

    public void delete(Long userId, Long id) {
        WaterRecord record = recordMapper.selectById(id);
        if (record == null || !userId.equals(record.getUserId())) {
            throw new BizException(ErrorCode.RECORD_NOT_FOUND, "记录不存在或无权操作");
        }
        recordMapper.deleteById(id);
    }
}

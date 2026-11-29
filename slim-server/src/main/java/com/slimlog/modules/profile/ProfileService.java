package com.slimlog.modules.profile;

import com.slimlog.entity.UserProfile;
import com.slimlog.mapper.UserProfileMapper;
import com.slimlog.modules.profile.dto.ProfileRequest;
import com.slimlog.modules.profile.dto.ProfileVO;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Period;

/**
 * 个人基础信息服务
 */
@Service
public class ProfileService {

    private final UserProfileMapper profileMapper;

    public ProfileService(UserProfileMapper profileMapper) {
        this.profileMapper = profileMapper;
    }

    /** 获取当前用户基础信息，没填过就返回空对象（前端引导用） */
    public ProfileVO getProfile(Long userId) {
        UserProfile profile = profileMapper.selectById(userId);
        return toVO(profile, userId);
    }

    /** 保存：有则更新，无则插入 */
    public ProfileVO saveProfile(Long userId, ProfileRequest request) {
        UserProfile profile = profileMapper.selectById(userId);
        boolean isNew = profile == null;
        if (isNew) {
            profile = new UserProfile();
            profile.setUserId(userId);
        }
        profile.setGender(request.getGender());
        profile.setBirthday(request.getBirthday());
        profile.setHeightCm(request.getHeightCm());
        profile.setActivityLevel(request.getActivityLevel());
        profile.setGoalType(request.getGoalType());
        profile.setTargetWeight(request.getTargetWeight());
        profile.setTargetDeadline(request.getTargetDeadline());
        if (request.getWaterGoalMl() != null) {
            profile.setWaterGoalMl(request.getWaterGoalMl());
        }
        if (request.getRemindEnabled() != null) {
            profile.setRemindEnabled(request.getRemindEnabled());
        }
        if (request.getRemindIntervalMin() != null) {
            profile.setRemindIntervalMin(request.getRemindIntervalMin());
        }
        if (isNew) {
            profileMapper.insert(profile);
        } else {
            profileMapper.updateById(profile);
        }
        return toVO(profile, userId);
    }

    private ProfileVO toVO(UserProfile profile, Long userId) {
        ProfileVO vo = new ProfileVO();
        vo.setUserId(userId);
        if (profile == null) {
            vo.setCompleted(false);
            vo.setWaterGoalMl(1800);
            vo.setRemindEnabled(0);
            vo.setRemindIntervalMin(60);
            return vo;
        }
        vo.setGender(profile.getGender());
        vo.setBirthday(profile.getBirthday());
        vo.setHeightCm(profile.getHeightCm());
        vo.setActivityLevel(profile.getActivityLevel());
        vo.setGoalType(profile.getGoalType());
        vo.setTargetWeight(profile.getTargetWeight());
        vo.setTargetDeadline(profile.getTargetDeadline());
        vo.setWaterGoalMl(profile.getWaterGoalMl() == null ? 1800 : profile.getWaterGoalMl());
        vo.setRemindEnabled(profile.getRemindEnabled() == null ? 0 : profile.getRemindEnabled());
        vo.setRemindIntervalMin(profile.getRemindIntervalMin() == null ? 60 : profile.getRemindIntervalMin());
        if (profile.getBirthday() != null) {
            vo.setAge(Period.between(profile.getBirthday(), LocalDate.now()).getYears());
        }
        // 能算 BMR 的最低要求：性别、生日、身高、活动水平齐全
        vo.setCompleted(profile.getGender() != null && profile.getBirthday() != null
                && profile.getHeightCm() != null && profile.getActivityLevel() != null);
        return vo;
    }
}

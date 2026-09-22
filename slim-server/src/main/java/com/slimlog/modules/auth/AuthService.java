package com.slimlog.modules.auth;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.slimlog.common.BizException;
import com.slimlog.common.ErrorCode;
import com.slimlog.entity.LoginLog;
import com.slimlog.entity.SysRole;
import com.slimlog.entity.SysUser;
import com.slimlog.entity.SysUserRole;
import com.slimlog.mapper.LoginLogMapper;
import com.slimlog.mapper.SysRoleMapper;
import com.slimlog.mapper.SysUserMapper;
import com.slimlog.mapper.SysUserRoleMapper;
import com.slimlog.modules.auth.dto.LoginRequest;
import com.slimlog.modules.auth.dto.RefreshRequest;
import com.slimlog.modules.auth.dto.RegisterRequest;
import com.slimlog.modules.auth.dto.TokenResponse;
import com.slimlog.security.JwtUtil;
import com.slimlog.security.LoginAttemptService;
import com.slimlog.security.TokenBlacklist;
import io.jsonwebtoken.Claims;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 认证服务：登录 / 注册 / 刷新令牌 / 注销 / 当前用户
 */
@Service
public class AuthService {

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final LoginLogMapper loginLogMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final TokenBlacklist tokenBlacklist;
    private final LoginAttemptService loginAttemptService;

    public AuthService(SysUserMapper userMapper, SysRoleMapper roleMapper,
                       SysUserRoleMapper userRoleMapper, LoginLogMapper loginLogMapper,
                       PasswordEncoder passwordEncoder, JwtUtil jwtUtil,
                       TokenBlacklist tokenBlacklist, LoginAttemptService loginAttemptService) {
        this.userMapper = userMapper;
        this.roleMapper = roleMapper;
        this.userRoleMapper = userRoleMapper;
        this.loginLogMapper = loginLogMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.tokenBlacklist = tokenBlacklist;
        this.loginAttemptService = loginAttemptService;
    }

    /** 用户名密码登录：失败计数 -> 校验密码 -> 签发双 Token -> 写日志 */
    public TokenResponse login(LoginRequest request, String ip) {
        String username = request.getUsername() == null ? null : request.getUsername().trim();
        if (username != null && loginAttemptService.isLocked(username)) {
            saveLog(null, username, ip, 0, "登录失败次数过多，已临时锁定");
            throw new BizException(ErrorCode.LOGIN_TOO_FREQUENT);
        }
        SysUser user = username == null ? null : userMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username));
        if (user == null) {
            saveLog(null, username, ip, 0, "用户不存在");
            throw new BizException(ErrorCode.USER_NOT_FOUND, "用户不存在");
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            int remain = loginAttemptService.recordFail(username);
            String msg = remain > 0 ? "密码错误，还可尝试 " + remain + " 次" : "密码错误次数过多，账号已临时锁定 15 分钟";
            saveLog(user.getId(), username, ip, 0, "密码错误");
            throw new BizException(ErrorCode.LOGIN_FAILED, msg);
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            saveLog(user.getId(), username, ip, 0, "账号被禁用");
            throw new BizException(ErrorCode.ACCOUNT_DISABLED);
        }
        loginAttemptService.reset(username);
        saveLog(user.getId(), username, ip, 1, "登录成功");
        return buildTokenResponse(user);
    }

    /** 注册：默认分配 USER 角色，用户名与邮箱唯一 */
    @Transactional(rollbackFor = Exception.class)
    public TokenResponse register(RegisterRequest request) {
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new BizException(ErrorCode.PARAM_ERROR, "两次输入的密码不一致");
        }
        Long count = userMapper.selectCount(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, request.getUsername()));
        if (count > 0) {
            throw new BizException(ErrorCode.USERNAME_EXISTS);
        }
        String email = request.getEmail().trim();
        Long emailCount = userMapper.selectCount(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getEmail, email));
        if (emailCount > 0) {
            throw new BizException(ErrorCode.EMAIL_EXISTS);
        }
        SysUser user = new SysUser();
        user.setUsername(request.getUsername());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(request.getNickname() == null || request.getNickname().isEmpty()
                ? request.getUsername() : request.getNickname());
        user.setStatus(1);
        userMapper.insert(user);

        // 新用户默认普通用户角色
        SysRole userRole = roleMapper.selectOne(
                new LambdaQueryWrapper<SysRole>().eq(SysRole::getCode, "USER"));
        if (userRole != null) {
            SysUserRole rel = new SysUserRole();
            rel.setUserId(user.getId());
            rel.setRoleId(userRole.getId());
            userRoleMapper.insert(rel);
        }
        return buildTokenResponse(user);
    }

    /** 刷新令牌：旧 refresh 拉黑，签发新双 Token（一次性旋转） */
    public TokenResponse refresh(RefreshRequest request) {
        String refreshToken = request.getRefreshToken();
        if (tokenBlacklist.contains(refreshToken)) {
            throw new BizException(ErrorCode.TOKEN_BLACKLISTED);
        }
        Claims claims;
        try {
            claims = jwtUtil.parse(refreshToken);
        } catch (Exception e) {
            throw new BizException(ErrorCode.TOKEN_INVALID);
        }
        if (!JwtUtil.TYPE_REFRESH.equals(jwtUtil.getType(claims))) {
            throw new BizException(ErrorCode.TOKEN_INVALID, "请使用 refreshToken 刷新");
        }
        Long userId = jwtUtil.getUserId(claims);
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BizException(ErrorCode.ACCOUNT_DISABLED);
        }
        tokenBlacklist.add(refreshToken, claims.getExpiration().getTime());
        return buildTokenResponse(user);
    }

    /** 注销：当前 access token 加入黑名单 */
    public void logout(String accessToken) {
        if (accessToken != null && jwtUtil.validate(accessToken)) {
            Claims claims = jwtUtil.parse(accessToken);
            tokenBlacklist.add(accessToken, claims.getExpiration().getTime());
        }
    }

    /** 当前登录用户信息 */
    public TokenResponse.UserInfo currentUser(Long userId) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }
        List<String> roles = queryRoleCodes(user.getId());
        return new TokenResponse.UserInfo(user.getId(), user.getUsername(),
                user.getEmail(), user.getNickname(), roles);
    }

    private TokenResponse buildTokenResponse(SysUser user) {
        String accessToken = jwtUtil.generateAccessToken(user.getId(), user.getUsername());
        String refreshToken = jwtUtil.generateRefreshToken(user.getId(), user.getUsername());
        List<String> roles = queryRoleCodes(user.getId());
        TokenResponse.UserInfo info = new TokenResponse.UserInfo(
                user.getId(), user.getUsername(), user.getEmail(), user.getNickname(), roles);
        return new TokenResponse(accessToken, refreshToken,
                jwtUtil.getAccessExpireSeconds(), info);
    }

    private List<String> queryRoleCodes(Long userId) {
        List<SysUserRole> relations = userRoleMapper.selectList(
                new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, userId));
        if (relations.isEmpty()) {
            return java.util.Collections.emptyList();
        }
        List<Long> roleIds = relations.stream().map(SysUserRole::getRoleId).collect(Collectors.toList());
        return roleMapper.selectBatchIds(roleIds).stream()
                .map(SysRole::getCode)
                .collect(Collectors.toList());
    }

    private void saveLog(Long userId, String username, String ip, Integer success, String message) {
        LoginLog log = new LoginLog();
        log.setUserId(userId);
        log.setUsername(username);
        log.setIp(ip);
        log.setSuccess(success);
        log.setMessage(message);
        loginLogMapper.insert(log);
    }
}

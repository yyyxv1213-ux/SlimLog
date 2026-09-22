package com.slimlog.modules.auth.dto;

import java.util.List;

/**
 * 登录 / 注册 / 刷新成功后返回的令牌信息
 */
public class TokenResponse {

    private String accessToken;
    private String refreshToken;
    private Long expiresIn;
    private UserInfo userInfo;

    public TokenResponse() {
    }

    public TokenResponse(String accessToken, String refreshToken, Long expiresIn, UserInfo userInfo) {
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.expiresIn = expiresIn;
        this.userInfo = userInfo;
    }

    public String getAccessToken() { return accessToken; }
    public void setAccessToken(String accessToken) { this.accessToken = accessToken; }
    public String getRefreshToken() { return refreshToken; }
    public void setRefreshToken(String refreshToken) { this.refreshToken = refreshToken; }
    public Long getExpiresIn() { return expiresIn; }
    public void setExpiresIn(Long expiresIn) { this.expiresIn = expiresIn; }
    public UserInfo getUserInfo() { return userInfo; }
    public void setUserInfo(UserInfo userInfo) { this.userInfo = userInfo; }

    /** 当前登录用户的简要信息，前端初始化用 */
    public static class UserInfo {
        private Long id;
        private String username;
        private String email;
        private String nickname;
        private List<String> roles;

        public UserInfo() {
        }

        public UserInfo(Long id, String username, String email, String nickname, List<String> roles) {
            this.id = id;
            this.username = username;
            this.email = email;
            this.nickname = nickname;
            this.roles = roles;
        }

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getNickname() { return nickname; }
        public void setNickname(String nickname) { this.nickname = nickname; }
        public List<String> getRoles() { return roles; }
        public void setRoles(List<String> roles) { this.roles = roles; }
    }
}

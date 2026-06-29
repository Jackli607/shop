package com.nancy.dto;

import java.util.List;

/**
 * JWT 中的用户信息
 * 网关解析 JWT 后将此对象 JSON 字符串放入 X-Request-User 请求头
 */
public class LoginInfo {

    /** 角色常量 */
    public static final String BUSINESS_ROLE = "business";
    public static final String PLATFORM_ROLE = "platform";
    public static final String USER_ROLE = "user";

    /** 用户ID */
    private String userId;
    /** 用户名 */
    private String username;
    /** 角色 */
    private String role;
    /** 权限列表 */
    private List<String> perms;

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public List<String> getPerms() { return perms; }
    public void setPerms(List<String> perms) { this.perms = perms; }
}

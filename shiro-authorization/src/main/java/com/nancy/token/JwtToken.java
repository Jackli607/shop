package com.nancy.token;

import org.apache.shiro.authc.AuthenticationToken;

/**
 * JWT 认证令牌 — 无状态
 * 存储从网关传递过来的用户 JSON 字符串
 */
public class JwtToken implements AuthenticationToken {

    private String token; // 用户信息的 JSON 字符串

    public JwtToken(String token) {
        this.token = token;
    }

    @Override
    public Object getPrincipal() {
        return token;
    }

    @Override
    public Object getCredentials() {
        return token;
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
}

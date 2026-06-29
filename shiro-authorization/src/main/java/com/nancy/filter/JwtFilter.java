package com.nancy.filter;

import com.alibaba.fastjson.JSONObject;
import com.nancy.constant.CodeMsgConstant;
import com.nancy.token.JwtToken;
import com.nancy.util.Result;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.shiro.web.filter.authc.BasicHttpAuthenticationFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 自定义 Shiro JWT 过滤器
 * 处理所有需要携带登录信息的请求
 */
public class JwtFilter extends BasicHttpAuthenticationFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtFilter.class);

    // 判断请求中是否带有 X-Request-User 请求头
    @Override
    protected boolean isLoginAttempt(ServletRequest request, ServletResponse response) {
        HttpServletRequest req = (HttpServletRequest) request;
        String userJsonStr = req.getHeader("X-Request-User");
        return userJsonStr != null;
    }

    // 执行登录
    @Override
    protected boolean executeLogin(ServletRequest request, ServletResponse response) throws Exception {
        HttpServletRequest req = (HttpServletRequest) request;
        String userJsonStr = req.getHeader("X-Request-User");
        JwtToken jwtToken = new JwtToken(userJsonStr);
        getSubject(request, response).login(jwtToken);
        return true;
    }

    // 当访问被拒绝时（未携带 X-Request-User），返回未登录
    @Override
    protected boolean onAccessDenied(ServletRequest request, ServletResponse response) throws Exception {
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        httpResponse.setContentType("application/json;charset=UTF-8");
        if (isLoginAttempt(request, response)) {
            try {
                executeLogin(request, response);
                return true;
            } catch (Exception e) {
                log.warn("JWT 认证失败: {}", e.getMessage());
                Result fail = Result.fail(CodeMsgConstant.UNLOGIN_ERROR);
                httpResponse.getWriter().write(JSONObject.toJSONString(fail));
                return false;
            }
        }
        // 没有 token，响应未登录
        Result fail = Result.fail(CodeMsgConstant.UNLOGIN_ERROR);
        httpResponse.getWriter().write(JSONObject.toJSONString(fail));
        return false;
    }
}

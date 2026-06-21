package com.nancy.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.authc.UsernamePasswordToken;
import org.apache.shiro.mgt.SecurityManager;
import org.apache.shiro.subject.Subject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

/**
 * 自定义拦截器 - 用于处理基于 Shiro 的用户认证
 * 
 * 功能说明:
 * 1. 从请求头获取用户ID(X-Request-UserId)
 * 2. 使用 Shiro 执行自动登录
 * 3. 请求完成后自动退出登录
 * 
 * 使用场景:
 * - 网关统一认证后,通过请求头传递用户身份
 * - 微服务内部自动完成 Shiro 安全上下文的建立和清理
 */
public class MyInterceptor implements HandlerInterceptor {
    // 日志记录器
    private static final Logger log = LoggerFactory.getLogger(MyInterceptor.class);

    /**
     * 在请求处理之前执行(预处理阶段)
     * 
     * 执行流程:
     * 1. 从请求头获取用户ID
     * 2. 如果没有用户ID,说明是未经过网关的内部调用,直接放行
     * 3. 检查 Shiro SecurityManager 是否已正确初始化
     * 4. 使用用户ID执行自动登录
     * 
     * @param request  HTTP请求对象
     * @param response HTTP响应对象
     * @param handler  被请求的处理器(Controller方法)
     * @return true-继续处理请求, false-中断请求
     * @throws Exception 处理过程中可能抛出的异常
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 从请求头获取用户ID(由网关在统一认证后注入)
        String loginUserId = request.getHeader("X-Request-UserId");
    
        // 没有用户ID的请求(如未经过网关的内部调用),直接放行
        // 这样可以保证微服务间的内部调用不受影响
        if (loginUserId == null || loginUserId.isEmpty()) {
            return true;
        }
    
        // 检查 SecurityManager 是否已初始化
        // SecurityManager 是 Shiro 的核心组件,负责管理所有 Subject 的认证和授权
        try {
            SecurityUtils.getSecurityManager();
        } catch (Exception e) {
            // 如果无法获取 SecurityManager,说明 Shiro 配置有问题
            // 记录错误但继续放行,避免阻塞正常业务流程
            log.error("无法获取 SecurityManager,Shiro 配置可能有问题: {}", e.getMessage());
            return true;
        }
    
        // 获取 Subject(当前用户的安全上下文)并执行登录
        try {
            // 获取当前线程绑定的 Subject 对象
            Subject subject = SecurityUtils.getSubject();
                
            // 创建认证令牌: 使用用户ID作为用户名,固定密码"1234"
            // 注意: 实际密码由 SellerRealm 验证,这里的密码只是一个占位符
            UsernamePasswordToken usernamePasswordToken = new UsernamePasswordToken(loginUserId, "1234");
                
            // 执行登录,触发 SellerRealm 的认证逻辑
            subject.login(usernamePasswordToken);
                
            // 记录登录成功日志(调试级别)
            log.debug("用户 {} 登录成功", loginUserId);
        } catch (Exception e) {
            // 登录失败时记录错误日志
            // 可能的原因: 用户不存在、密码错误、账户被锁定等
            log.error("用户登录失败, userId: {}", loginUserId, e);
        }
    
        // 无论登录成功或失败,都放行请求
        // 具体的权限校验由 Controller 方法上的 @RequiresPermissions/@RequiresRoles 注解处理
        return true;
    }

    /**
     * 在请求处理完成后、视图渲染之前执行(后处理阶段)
     * 
     * 说明:
     * - 当前实现直接调用父类方法,没有额外逻辑
     * - 可以在此处添加模型数据修改、日志记录等功能
     * 
     * @param request      HTTP请求对象
     * @param response     HTTP响应对象
     * @param handler      被请求的处理器
     * @param modelAndView 模型和视图对象(可能为null)
     * @throws Exception 处理过程中可能抛出的异常
     */
    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) throws Exception {
        // 调用父类默认实现
        HandlerInterceptor.super.postHandle(request, response, handler, modelAndView);
    }

    /**
     * 在整个请求完成后执行(包括视图渲染完成)
     * 
     * 功能:
     * - 执行 Shiro 退出登录操作,清理当前线程的安全上下文
     * - 防止用户信息在线程池复用时的数据泄露
     * 
     * 重要性:
     * 在微服务架构中,请求通常由线程池处理。如果不清理 Subject,
     * 可能导致下一个请求使用到上一个请求的用户信息,造成严重的安全问题。
     * 
     * @param request  HTTP请求对象
     * @param response HTTP响应对象
     * @param handler  被请求的处理器
     * @param ex       请求处理过程中发生的异常(如果有)
     * @throws Exception 清理过程中可能抛出的异常
     */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        // 退出登录,清理当前线程的 Subject
        try {
            Subject subject = SecurityUtils.getSubject();
            // 登出操作会清除当前用户的所有认证和授权信息
            subject.logout();
        } catch (Exception e) {
            // 退出登录时发生异常通常是因为用户已经退出或未登录
            // 使用 debug 级别记录,不影响正常业务流程
            log.debug("退出登录时发生异常(可能已经退出)", e);
        }
    }
}

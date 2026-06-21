package com.nancy.shiro;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.mgt.SecurityManager;
import org.apache.shiro.spring.LifecycleBeanPostProcessor;
import org.apache.shiro.spring.web.ShiroFilterFactoryBean;
import org.apache.shiro.web.mgt.DefaultWebSecurityManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Shiro配置类
 * 配置SecurityManager和Filter
 */
@Configuration
public class ShiroConfig {

    /**
     * 配置LifecycleBeanPostProcessor
     * 确保Shiro Bean的生命周期正确管理
     */
    @Bean
    public LifecycleBeanPostProcessor lifecycleBeanPostProcessor() {
        return new LifecycleBeanPostProcessor();
    }

    /**
     * 创建Realm Bean
     * 并配置凭证匹配器
     */
    @Bean
    public SellerRealm sellerRealm() {
        SellerRealm realm = new SellerRealm();
        return realm;
    }

    /**
     * 配置SecurityManager
     * SecurityManager是Shiro的核心，负责协调所有组件
     */
    @Bean("securityManager")
    public SecurityManager securityManager() {
        DefaultWebSecurityManager securityManager = new DefaultWebSecurityManager();
        // 注入Realm
        securityManager.setRealm(sellerRealm());
        // 显式设置为 VM 静态单例，确保 SecurityUtils.getSecurityManager() 能获取到
        SecurityUtils.setSecurityManager(securityManager);
        return securityManager;
    }

    /**
     * 配置ShiroFilter
     * 定义哪些URL需要认证，哪些可以匿名访问
     */
    @Bean
    public ShiroFilterFactoryBean shiroFilterFactoryBean(SecurityManager securityManager) {
        ShiroFilterFactoryBean shiroFilter = new ShiroFilterFactoryBean();
        shiroFilter.setSecurityManager(securityManager);

        // 配置过滤规则
        Map<String, String> filterChainDefinitionMap = new LinkedHashMap<>();
        
        // 登录接口允许匿名访问
        filterChainDefinitionMap.put("/**", "anon");

        shiroFilter.setFilterChainDefinitionMap(filterChainDefinitionMap);
        return shiroFilter;
    }

}

package com.nancy.config;

import com.nancy.realm.SellerRealm;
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
     * 配置SecurityManager
     * 只注册一个统一 Realm：SellerRealm（内部先查商家再查平台）
     */
    @Bean
    public SecurityManager securityManager(SellerRealm sellerRealm) {
        DefaultWebSecurityManager securityManager = new DefaultWebSecurityManager();
        securityManager.setRealm(sellerRealm);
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
        filterChainDefinitionMap.put("/login/**", "anon");

        // Swagger文档允许匿名访问
        filterChainDefinitionMap.put("/swagger-ui/**", "anon");
        filterChainDefinitionMap.put("/v3/api-docs/**", "anon");

        shiroFilter.setFilterChainDefinitionMap(filterChainDefinitionMap);
        return shiroFilter;
    }
}

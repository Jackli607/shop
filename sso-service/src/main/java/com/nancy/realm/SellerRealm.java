package com.nancy.realm;

import cn.hutool.json.JSONUtil;
import com.nancy.feignclients.PlatformFeignClient;
import com.nancy.feignclients.SellerFeignClient;
import com.nancy.feignclients.UserFeignClient;
import com.nancy.pojo.TbPlatform;
import com.nancy.pojo.TbSeller;
import com.nancy.pojo.TbUser;
import com.nancy.util.Result;
import org.apache.shiro.authc.*;
import org.apache.shiro.authc.credential.HashedCredentialsMatcher;
import org.apache.shiro.realm.AuthenticatingRealm;
import org.apache.shiro.util.ByteSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;

/**
 * 统一认证 Realm（商家 + 平台运营）
 * 继承 AuthenticatingRealm 只做认证，先查商家再查平台
 */
@Component
public class SellerRealm extends AuthenticatingRealm {

    private static final Logger log = LoggerFactory.getLogger(SellerRealm.class);

    @Autowired
    private SellerFeignClient sellerFeignClient;

    @Autowired
    private PlatformFeignClient platformFeignClient;

    @Autowired
    private UserFeignClient userFeignClient;

    /**
     * 初始化时配置凭证匹配器：MD5 + 7次迭代
     */
    @PostConstruct
    public void initCredentialsMatcher() {
        HashedCredentialsMatcher credentialsMatcher = new HashedCredentialsMatcher();
        credentialsMatcher.setHashAlgorithmName("MD5");
        credentialsMatcher.setHashIterations(7);
        setCredentialsMatcher(credentialsMatcher);
    }

    /**
     * 认证方法 - Shiro 在 subject.login() 时自动调用
     * 先尝试商家认证，查不到再尝试平台认证
     */
    @Override
    protected AuthenticationInfo doGetAuthenticationInfo(AuthenticationToken token) throws AuthenticationException {
        UsernamePasswordToken usernamePasswordToken = (UsernamePasswordToken) token;
        String username = usernamePasswordToken.getUsername();

        // 1. 先尝试商家认证
        TbSeller seller = getSellerFromDatabase(username);
        if (seller != null) {
            // 只允许审核通过的商家登录
            if (!"1".equals(seller.getStatus())) {
                if ("0".equals(seller.getStatus())) {
                    throw new LockedAccountException("账号未审核，请联系平台审核");
                } else if ("2".equals(seller.getStatus())) {
                    throw new LockedAccountException("账号审核未通过");
                } else if ("3".equals(seller.getStatus())) {
                    throw new LockedAccountException("账号已被封禁");
                }
                throw new LockedAccountException("账号状态异常，无法登录");
            }
            log.info("商家认证成功: sellerId={}", seller.getSellerId());
            String salt = seller.getSalt();
            return new SimpleAuthenticationInfo(
                seller,
                seller.getPassword(),
                salt != null ? ByteSource.Util.bytes(salt) : ByteSource.Util.bytes(""),
                getName()
            );
        }

        // 2. 再尝试平台运营认证
        TbPlatform platform = getPlatformFromDatabase(username);
        if (platform != null) {
            log.info("平台认证成功: username={}", platform.getUsername());
            String salt = platform.getSalt();
            return new SimpleAuthenticationInfo(
                platform,
                platform.getPassword(),
                salt != null ? ByteSource.Util.bytes(salt) : ByteSource.Util.bytes(""),
                getName()
            );
        }

        // 3. 再尝试普通用户认证
        TbUser user = getUserFromDatabase(username);
        if (user != null) {
            log.info("用户认证成功: username={}", user.getUsername());
            String salt = user.getSalt();
            return new SimpleAuthenticationInfo(
                user,
                user.getPassword(),
                salt != null ? ByteSource.Util.bytes(salt) : ByteSource.Util.bytes(""),
                getName()
            );
        }

        // 4. 都没找到 → 抛异常，由 GlobalExceptionHandler 统一处理
        throw new UnknownAccountException("账号不存在: " + username);
    }

    /**
     * 从 business-service 查询商家信息
     */
    private TbSeller getSellerFromDatabase(String username) {
        try {
            Result result = sellerFeignClient.queryBySellerId(username);
            if (result != null && "200".equals(result.getCode()) && result.getData() != null) {
                String jsonStr = JSONUtil.toJsonStr(result.getData());
                return JSONUtil.toBean(jsonStr, TbSeller.class);
            }
        } catch (Exception e) {
            log.warn("查询商家信息失败 (business-service 可能未启动): {}", e.getMessage());
        }
        return null;
    }

    /**
     * 从 platform-service 查询平台用户信息
     */
    private TbPlatform getPlatformFromDatabase(String username) {
        try {
            Result result = platformFeignClient.queryByUsername(username);
            if (result != null && "200".equals(result.getCode()) && result.getData() != null) {
                String jsonStr = JSONUtil.toJsonStr(result.getData());
                return JSONUtil.toBean(jsonStr, TbPlatform.class);
            }
        } catch (Exception e) {
            log.warn("查询平台用户失败 (platform-service 可能未启动): {}", e.getMessage());
        }
        return null;
    }

    /**
     * 从 user-service 查询普通用户信息
     */
    private TbUser getUserFromDatabase(String username) {
        try {
            Result result = userFeignClient.queryByUsername(username);
            if (result != null && "200".equals(result.getCode()) && result.getData() != null) {
                String jsonStr = JSONUtil.toJsonStr(result.getData());
                return JSONUtil.toBean(jsonStr, TbUser.class);
            }
        } catch (Exception e) {
            log.warn("查询用户信息失败 (user-service 可能未启动): {}", e.getMessage());
        }
        return null;
    }
}

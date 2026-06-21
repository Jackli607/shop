package com.nancy.shiro;

import org.apache.shiro.authc.*;
import org.apache.shiro.realm.AuthenticatingRealm;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 统一认证Realm（供各业务服务使用）
 * 注意：这里用于配合 MyInterceptor，根据网关传入的 X-Request-UserId 建立 Shiro Subject
 * 如果需要授权功能，应该继承 AuthorizingRealm
 */
public class SellerRealm extends AuthenticatingRealm {

    private static final Logger log = LoggerFactory.getLogger(SellerRealm.class);

    /**
     * 认证方法 - Shiro会自动调用
     */
    @Override
    protected AuthenticationInfo doGetAuthenticationInfo(AuthenticationToken token) throws AuthenticationException {
        UsernamePasswordToken usernamePasswordToken = (UsernamePasswordToken) token;

        String loginUserId = usernamePasswordToken.getUsername();
        String password = new String(usernamePasswordToken.getPassword());

        // 防护：principal 不能为 null，否则 SimpleAuthenticationInfo 构造会抛 NPE
        if (loginUserId == null) {
            throw new UnknownAccountException("用户ID不能为空");
        }
        if (password == null) {
            throw new IncorrectCredentialsException("密码不能为空");
        }

        log.debug("Realm认证: userId={}", loginUserId);

        return new SimpleAuthenticationInfo(
            loginUserId,
            password,
            getName()
        );
    }
}

package com.nancy.realm;

import com.alibaba.fastjson.JSONObject;
import com.nancy.dto.LoginInfo;
import com.nancy.token.JwtToken;
import org.apache.shiro.authc.AuthenticationInfo;
import org.apache.shiro.authc.AuthenticationToken;
import org.apache.shiro.authc.SimpleAuthenticationInfo;
import org.apache.shiro.authz.AuthorizationInfo;
import org.apache.shiro.authz.SimpleAuthorizationInfo;
import org.apache.shiro.realm.AuthorizingRealm;
import org.apache.shiro.subject.PrincipalCollection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 自定义 JWT Realm
 * 只处理 JwtToken，从 X-Request-User 中解析用户信息
 */
public class JwtRealm extends AuthorizingRealm {

    private static final Logger log = LoggerFactory.getLogger(JwtRealm.class);

    // 这个 Realm 只处理 JwtToken
    @Override
    public boolean supports(AuthenticationToken token) {
        return token instanceof JwtToken;
    }

    // 认证：解析用户 JSON，将 LoginInfo 交给 Shiro
    @Override
    protected AuthenticationInfo doGetAuthenticationInfo(AuthenticationToken authcToken) {
        String userJsonStr = (String) authcToken.getCredentials();
        LoginInfo loginInfo = JSONObject.parseObject(userJsonStr, LoginInfo.class);
        log.debug("JWT 认证成功: userId={}, role={}", loginInfo.getUserId(), loginInfo.getRole());
        return new SimpleAuthenticationInfo(loginInfo, userJsonStr, getName());
    }

    // 授权：返回当前用户的权限
    @Override
    protected AuthorizationInfo doGetAuthorizationInfo(PrincipalCollection principals) {
        LoginInfo loginInfo = (LoginInfo) principals.getPrimaryPrincipal();
        SimpleAuthorizationInfo info = new SimpleAuthorizationInfo();
        if (loginInfo.getPerms() != null) {
            info.addStringPermissions(loginInfo.getPerms());
        }
        return info;
    }
}

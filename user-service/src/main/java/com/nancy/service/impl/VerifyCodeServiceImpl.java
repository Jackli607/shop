package com.nancy.service.impl;

import com.nancy.service.IVerifyCodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class VerifyCodeServiceImpl implements IVerifyCodeService {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    /** 验证码 Redis 前缀 */
    private static final String CODE_PREFIX = "verify_code:";
    /** 验证码有效期（分钟） */
    private static final long CODE_TTL = 5;

    @Override
    public String generateCode(String phone) {
        // 生成6位随机数字验证码
        String code = String.valueOf((int) ((Math.random() * 9 + 1) * 100000));
        // 存入 Redis，5分钟有效
        stringRedisTemplate.opsForValue().set(CODE_PREFIX + phone, code, CODE_TTL, TimeUnit.MINUTES);
        // 实际项目中这里调用短信服务商接口发送短信
        // smsService.sendSms(phone, code);
        return code;
    }

    @Override
    public boolean verifyCode(String phone, String code) {
        String key = CODE_PREFIX + phone;
        String savedCode = stringRedisTemplate.opsForValue().get(key);
        if (savedCode != null && savedCode.equals(code)) {
            // 验证通过后删除缓存
            stringRedisTemplate.delete(key);
            return true;
        }
        return false;
    }
}

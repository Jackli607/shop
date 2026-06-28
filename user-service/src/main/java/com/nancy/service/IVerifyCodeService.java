package com.nancy.service;

public interface IVerifyCodeService {
    /**
     * 生成验证码并存入 Redis，返回验证码
     */
    String generateCode(String phone);

    /**
     * 校验验证码
     */
    boolean verifyCode(String phone, String code);
}

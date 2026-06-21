package com.nancy.util;

import org.apache.shiro.crypto.hash.SimpleHash;
import org.apache.shiro.util.ByteSource;

/**
 * 密码加密工具类
 */
public class PasswordUtil {
    
    /**
     * 加密算法
     */
    private static final String ALGORITHM = "MD5";
    
    /**
     * 迭代次数
     */
    private static final int HASH_ITERATIONS = 7;
    
    /**
     * 生成MD5加密密码(加盐 + MD5 7次迭代)
     * 
     * @param password 明文密码
     * @param salt 盐值
     * @return 加密后的密码(十六进制字符串)
     */
    public static String encryptPassword(String password, String salt) {
        SimpleHash simpleHash = new SimpleHash(
            ALGORITHM,
            password,
            ByteSource.Util.bytes(salt),
            HASH_ITERATIONS
        );
        return simpleHash.toHex();
    }
    
    /**
     * 生成随机盐值
     * 
     * @return 随机盐值
     */
    public static String generateSalt() {
        return java.util.UUID.randomUUID().toString().replace("-", "");
    }
}
package com.nancy.config;

import com.alipay.api.AlipayConfig;

/**
 * 支付宝配置
 * 使用沙箱环境：https://openapi-sandbox.dl.alipaydev.com/gateway.do
 * 生产环境：https://openapi.alipay.com/gateway.do
 */
public class AlipayConfigs {

    private static final String APP_ID = "";
    private static final String APP_PRIVATE_KEY = "";
    private static final String ALIPAY_PUBLIC_KEY = "";

    public static AlipayConfig getAlipayConfig() {
        AlipayConfig alipayConfig = new AlipayConfig();
        alipayConfig.setServerUrl("https://openapi-sandbox.dl.alipaydev.com/gateway.do");
        alipayConfig.setAppId(APP_ID);
        alipayConfig.setPrivateKey(APP_PRIVATE_KEY);
        alipayConfig.setAlipayPublicKey(ALIPAY_PUBLIC_KEY);
        alipayConfig.setFormat("json");
        alipayConfig.setCharset("UTF-8");
        alipayConfig.setSignType("RSA2");
        return alipayConfig;
    }
}

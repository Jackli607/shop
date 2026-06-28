package com.nancy.controller;

import com.nancy.service.IVerifyCodeService;
import com.nancy.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
public class VerifyCodeController {

    @Autowired
    private IVerifyCodeService verifyCodeService;

    /**
     * 发送验证码
     */
    @PostMapping("/user/sendCode")
    public Result sendCode(@RequestBody Map<String, String> params) {
        String phone = params.get("phone");
        if (phone == null || phone.isEmpty()) {
            return Result.fail("50000", "手机号不能为空");
        }
        String code = verifyCodeService.generateCode(phone);
        // 开发环境返回验证码方便调试，生产环境应去掉
        return Result.success(code);
    }

    /**
     * 校验验证码
     */
    @PostMapping("/user/verifyCode")
    public Result verifyCode(@RequestBody Map<String, String> params) {
        String phone = params.get("phone");
        String code = params.get("code");
        if (phone == null || code == null) {
            return Result.fail("50000", "参数不能为空");
        }
        boolean valid = verifyCodeService.verifyCode(phone, code);
        if (valid) {
            return Result.success();
        } else {
            return Result.fail("50001", "验证码错误或已过期");
        }
    }
}

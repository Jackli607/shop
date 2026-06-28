package com.nancy.controller;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.nancy.constant.CodeMsgConstant;
import com.nancy.dto.LoginParamDto;
import com.nancy.pojo.TbPlatform;
import com.nancy.pojo.TbSeller;
import com.nancy.pojo.TbUser;
import com.nancy.util.JwtUtil;
import com.nancy.util.Result;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.authc.UsernamePasswordToken;
import org.apache.shiro.subject.Subject;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/login")
public class LoginController {

    /**
     * 商家登录接口
     */

    @PostMapping("/business")
    public Result businessLogin(@RequestBody LoginParamDto loginParamDto){
        String username = loginParamDto.getUsername();
        String password = loginParamDto.getPassword();
        if (StrUtil.isBlank(username) || StrUtil.isBlank(password)){
             return Result.fail(CodeMsgConstant.PARAMETER_BLANK);
        }
        /*
        * 使用shiro框架登录
        * */
        //将前端传入的用户信息封装成临时token
        UsernamePasswordToken usernamePasswordToken = new UsernamePasswordToken(username, password);
        //获取subject主体
        Subject subject = SecurityUtils.getSubject();
        //调用realm作用域的认证方法
        //报错先让他被全局异常捕获
        subject.login(usernamePasswordToken);
        //上一步登录成功，获取主体（用户）中的principal'这里的subject主体就是登陆的商家'
        Object principal = subject.getPrincipal();
        if (principal == null) {
            return Result.fail(CodeMsgConstant.PARAMETER_BLANK);
        }
        TbSeller tbSeller = (TbSeller) principal;
        //将取到的所有商家信息转成json字符串
        String jsonStr = JSONUtil.toJsonStr(tbSeller);
        //根据拿到的商家信息生成JWT token
        String jwt = JwtUtil.createJwt(tbSeller.getSellerId(), jsonStr, null);

        //得到token以后，清空当前登录用户
        subject.logout();
        return Result.success(jwt);


    }



    /**
     * 平台运营登录接口
     */
    @PostMapping("/platform")
    public Result platformLogin(@RequestBody LoginParamDto loginParamDto){
        String username = loginParamDto.getUsername();
        String password = loginParamDto.getPassword();
        if (StrUtil.isBlank(username) || StrUtil.isBlank(password)){
            return Result.fail(CodeMsgConstant.PARAMETER_BLANK);
        }
        // 将前端传入的用户信息封装成临时token
        UsernamePasswordToken usernamePasswordToken = new UsernamePasswordToken(username, password);
        // 获取subject主体
        Subject subject = SecurityUtils.getSubject();
        // 调用realm作用域的认证方法（Shiro 会遍历所有 Realm，任一成功即通过）
        subject.login(usernamePasswordToken);
        // 登录成功，获取主体中的 principal（此处为 TbPlatform 对象）
        Object principal = subject.getPrincipal();
        if (principal == null) {
            return Result.fail(CodeMsgConstant.PARAMETER_BLANK);
        }
        TbPlatform tbPlatform = (TbPlatform) principal;
        // 将平台用户信息转成 JSON 字符串
        String jsonStr = JSONUtil.toJsonStr(tbPlatform);
        // 根据平台用户信息生成 JWT token（jti = 平台用户ID）
        String jwt = JwtUtil.createJwt(tbPlatform.getId().toString(), jsonStr, null);

        // 生成 token 后清空当前登录状态
        subject.logout();
        return Result.success(jwt);
    }

    /**
     * 普通用户登录接口
     */
    @PostMapping("/user")
    public Result userLogin(@RequestBody LoginParamDto loginParamDto){
        String username = loginParamDto.getUsername();
        String password = loginParamDto.getPassword();
        if (StrUtil.isBlank(username) || StrUtil.isBlank(password)){
            return Result.fail(CodeMsgConstant.PARAMETER_BLANK);
        }
        UsernamePasswordToken usernamePasswordToken = new UsernamePasswordToken(username, password);
        Subject subject = SecurityUtils.getSubject();
        subject.login(usernamePasswordToken);
        Object principal = subject.getPrincipal();
        if (principal == null) {
            return Result.fail(CodeMsgConstant.PARAMETER_BLANK);
        }
        TbUser tbUser = (TbUser) principal;
        String jsonStr = JSONUtil.toJsonStr(tbUser);
        String jwt = JwtUtil.createJwt(tbUser.getId().toString(), jsonStr, null);
        subject.logout();
        return Result.success(jwt);
    }


}

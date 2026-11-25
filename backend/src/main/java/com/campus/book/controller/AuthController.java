package com.campus.book.controller;

import com.campus.book.entity.SysUser;
import com.campus.book.service.UserService;
import com.campus.book.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 认证控制器 - 登录、注册、获取当前用户信息
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    /** 登录 */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> params) {
        String username = params.get("username");
        String password = params.get("password");
        if (username == null || password == null) {
            return Result.error("用户名和密码不能为空");
        }
        return userService.login(username, password);
    }

    /** 注册 */
    @PostMapping("/register")
    public Result<?> register(@RequestBody SysUser user) {
        if (user.getUsername() == null || user.getPassword() == null) {
            return Result.error("用户名和密码不能为空");
        }
        return userService.register(user);
    }

    /** 获取当前用户信息 */
    @GetMapping("/info")
    public Result<Map<String, Object>> getCurrentUser(@RequestAttribute("userId") Long userId) {
        return userService.getCurrentUser(userId);
    }

    /** 小程序端获取当前用户信息（简化版） */
    @GetMapping("/current")
    public Result<SysUser> currentUser(@RequestAttribute("userId") Long userId) {
        SysUser user = userService.findById(userId);
        return user != null ? Result.success(user) : Result.error("用户不存在");
    }

    /** 重置密码（通过用户名和手机号验证） */
    @PostMapping("/resetPassword")
    public Result<?> resetPassword(@RequestBody Map<String, String> params) {
        String username = params.get("username");
        String phone = params.get("phone");
        String newPassword = params.get("newPassword");
        if (username == null || phone == null || newPassword == null) {
            return Result.error("参数不完整");
        }
        return userService.resetPassword(username, phone, newPassword);
    }
}

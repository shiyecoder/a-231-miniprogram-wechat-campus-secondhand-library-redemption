package com.campus.book.controller;

import com.campus.book.entity.SysUser;
import com.campus.book.service.FileService;
import com.campus.book.service.RoleService;
import com.campus.book.service.UserService;
import com.campus.book.util.Result;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * 用户管理控制器（后台管理端）
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;
    @Autowired
    private RoleService roleService;
    @Autowired
    private FileService fileService;

    /** 分页查询用户列表 */
    @GetMapping("/list")
    public Result<PageInfo<SysUser>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String nickname,
            @RequestParam(required = false) Integer authStatus,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Integer userType) {
        return Result.success(userService.findList(pageNum, pageSize, username, nickname, authStatus, status, userType));
    }

    /** 更新用户信息 */
    @PutMapping("/update")
    public Result<?> update(@RequestBody SysUser user) {
        return userService.update(user);
    }

    /** 修改密码 */
    @PutMapping("/password")
    public Result<?> changePassword(@RequestAttribute("userId") Long userId, @RequestBody Map<String, String> params) {
        return userService.changePassword(userId, params.get("oldPassword"), params.get("newPassword"));
    }

    /** 上传头像 */
    @PostMapping("/avatar")
    public Result<?> uploadAvatar(@RequestAttribute("userId") Long userId, @RequestParam("file") MultipartFile file) {
        try {
            String path = fileService.upload(file, "avatar");
            userService.updateAvatar(userId, path);
            return Result.success("上传成功", path);
        } catch (Exception e) {
            return Result.error("上传失败：" + e.getMessage());
        }
    }

    /** 获取个人信息 */
    @GetMapping("/profile")
    public Result<SysUser> getProfile(@RequestAttribute("userId") Long userId) {
        return Result.success(userService.findById(userId));
    }

    /** 更新个人信息（含完善资料积分奖励） */
    @PutMapping("/profile")
    public Result<?> updateProfile(@RequestAttribute("userId") Long userId, @RequestBody SysUser user) {
        user.setId(userId);
        // 安全：防止用户自行修改敏感字段
        user.setStatus(null);
        user.setUserType(null);
        user.setAuthStatus(null);
        user.setCreditLevel(null);
        user.setPoints(null);
        return userService.updateProfileAndReward(userId, user);
    }

    /** 分配角色 */
    @PostMapping("/assignRole")
    public Result<?> assignRole(@RequestBody Map<String, Long> params) {
        return roleService.assignRole(params.get("userId"), params.get("roleId"));
    }

    /** 根据ID获取用户 */
    @GetMapping("/{id}")
    public Result<SysUser> getById(@PathVariable Long id) {
        return Result.success(userService.findById(id));
    }

    /** 管理员调整用户积分 */
    @PostMapping("/adjustPoints")
    public Result<?> adjustPoints(@RequestBody Map<String, Object> params) {
        Long userId = Long.valueOf(params.get("userId").toString());
        int points = Integer.parseInt(params.get("points").toString());
        String description = params.get("description") != null ? params.get("description").toString() : null;
        return userService.adjustPoints(userId, points, description);
    }

    /** 分享获取积分（小程序） */
    @PostMapping("/shareReward")
    public Result<?> shareReward(@RequestAttribute("userId") Long userId) {
        return userService.shareReward(userId);
    }
}

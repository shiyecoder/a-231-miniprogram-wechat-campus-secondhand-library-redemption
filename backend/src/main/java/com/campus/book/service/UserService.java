package com.campus.book.service;

import com.campus.book.entity.PointsRecord;
import com.campus.book.entity.SysUser;
import com.campus.book.mapper.PointsRecordMapper;
import com.campus.book.mapper.UserMapper;
import com.campus.book.mapper.RoleMapper;
import com.campus.book.util.JwtUtil;
import com.campus.book.util.Result;
import com.campus.book.util.Sha256Util;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 用户服务
 */
@Service
public class UserService {

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private RoleMapper roleMapper;
    @Autowired
    private PointsRecordMapper pointsRecordMapper;
    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 用户登录
     */
    public Result<Map<String, Object>> login(String username, String password) {
        SysUser user = userMapper.findByUsername(username);
        if (user == null) {
            return Result.error("用户名不存在");
        }
        if (!Sha256Util.verify(password, user.getPassword())) {
            return Result.error("密码错误");
        }
        if (user.getStatus() == 0) {
            return Result.error("账号已被禁用");
        }
        // 生成JWT令牌
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getUserType());
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        user.setPassword(null); // 不返回密码
        data.put("user", user);
        // 查询角色
        data.put("roles", roleMapper.findByUserId(user.getId()));
        return Result.success("登录成功", data);
    }

    /**
     * 用户注册
     */
    public Result<?> register(SysUser user) {
        // 检查用户名是否已存在
        if (userMapper.findByUsername(user.getUsername()) != null) {
            return Result.error("用户名已存在");
        }
        // 加密密码
        user.setPassword(Sha256Util.encrypt(user.getPassword()));
        user.setStatus(1);
        user.setUserType(1);  // 普通用户
        user.setAuthStatus(0); // 未认证
        user.setCreditLevel(100);
        user.setPoints(50); // 新手任务奖励
        userMapper.insert(user);
        // 新手任务积分记录
        PointsRecord record = new PointsRecord();
        record.setUserId(user.getId());
        record.setPoints(50);
        record.setType(5);
        record.setSource("新手任务");
        record.setDescription("注册账号奖励50积分");
        pointsRecordMapper.insert(record);
        return Result.success("注册成功");
    }

    /**
     * 获取当前用户信息
     */
    public Result<Map<String, Object>> getCurrentUser(Long userId) {
        SysUser user = userMapper.findById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        user.setPassword(null);
        Map<String, Object> data = new HashMap<>();
        data.put("user", user);
        data.put("roles", roleMapper.findByUserId(userId));
        return Result.success(data);
    }

    /**
     * 分页查询用户列表
     */
    public PageInfo<SysUser> findList(int pageNum, int pageSize, String username, String nickname,
                                      Integer authStatus, Integer status, Integer userType) {
        PageHelper.startPage(pageNum, pageSize);
        List<SysUser> list = userMapper.findList(username, nickname, authStatus, status, userType);
        // 清空密码
        list.forEach(u -> u.setPassword(null));
        return new PageInfo<>(list);
    }

    /**
     * 更新用户信息
     */
    public Result<?> update(SysUser user) {
        userMapper.update(user);
        return Result.success("更新成功");
    }

    /**
     * 修改密码
     */
    public Result<?> changePassword(Long userId, String oldPassword, String newPassword) {
        SysUser user = userMapper.findById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        if (!Sha256Util.verify(oldPassword, user.getPassword())) {
            return Result.error("原密码错误");
        }
        SysUser updateUser = new SysUser();
        updateUser.setId(userId);
        updateUser.setPassword(Sha256Util.encrypt(newPassword));
        userMapper.update(updateUser);
        return Result.success("密码修改成功");
    }

    /**
     * 更新头像
     */
    public Result<?> updateAvatar(Long userId, String avatar) {
        SysUser user = new SysUser();
        user.setId(userId);
        user.setAvatar(avatar);
        userMapper.update(user);
        return Result.success("头像更新成功");
    }

    /**
     * 根据ID获取用户
     */
    public SysUser findById(Long id) {
        SysUser user = userMapper.findById(id);
        if (user != null) {
            user.setPassword(null);
        }
        return user;
    }

    /**
     * 更新个人资料并检查完善资料积分奖励（type 4）
     * 当用户首次同时设置了 nickname 和 avatar 时，奖励10积分
     */
    public Result<?> updateProfileAndReward(Long userId, SysUser user) {
        SysUser old = userMapper.findById(userId);
        userMapper.update(user);
        // 检查是否首次完善资料（之前没有avatar或nickname，现在都有了）
        boolean wasIncomplete = old.getAvatar() == null || old.getAvatar().isEmpty()
                || old.getNickname() == null || old.getNickname().isEmpty();
        String newAvatar = user.getAvatar() != null ? user.getAvatar() : old.getAvatar();
        String newNickname = user.getNickname() != null ? user.getNickname() : old.getNickname();
        boolean nowComplete = newAvatar != null && !newAvatar.isEmpty()
                && newNickname != null && !newNickname.isEmpty();
        if (wasIncomplete && nowComplete) {
            // 检查是否已经领过完善资料积分
            int already = pointsRecordMapper.countTodayPoints(userId, 4);
            // 用 countTodayPoints 只查当天的，换用 findList 检查历史
            List<PointsRecord> history = pointsRecordMapper.findList(userId, 4);
            if (history == null || history.isEmpty()) {
                userMapper.updatePoints(userId, 10);
                PointsRecord record = new PointsRecord();
                record.setUserId(userId);
                record.setPoints(10);
                record.setType(4);
                record.setSource("完善资料");
                record.setDescription("首次完善个人资料奖励10积分");
                pointsRecordMapper.insert(record);
            }
        }
        return Result.success("更新成功");
    }

    /**
     * 管理员调整积分（type 8）
     */
    public Result<?> adjustPoints(Long userId, int points, String description) {
        SysUser user = userMapper.findById(userId);
        if (user == null) return Result.error("用户不存在");
        if (points < 0 && user.getPoints() + points < 0) {
            return Result.error("扣减后积分不能为负");
        }
        userMapper.updatePoints(userId, points);
        PointsRecord record = new PointsRecord();
        record.setUserId(userId);
        record.setPoints(points);
        record.setType(8);
        record.setSource("管理员调整");
        record.setDescription(description != null ? description : (points > 0 ? "管理员增加积分" : "管理员扣减积分"));
        pointsRecordMapper.insert(record);
        return Result.success("积分调整成功");
    }

    /**
     * 分享获取积分（type 6），每天限3次，每次5积分
     */
    public Result<?> shareReward(Long userId) {
        int todayCount = pointsRecordMapper.countTodayPoints(userId, 6);
        if (todayCount >= 15) {
            return Result.error("今日分享积分已达上限");
        }
        userMapper.updatePoints(userId, 5);
        PointsRecord record = new PointsRecord();
        record.setUserId(userId);
        record.setPoints(5);
        record.setType(6);
        record.setSource("分享图书");
        record.setDescription("分享图书获得5积分");
        pointsRecordMapper.insert(record);
        return Result.success("分享成功，获得5积分");
    }

    /**
     * 重置密码（通过用户名+手机号验证身份）
     */
    public Result<?> resetPassword(String username, String phone, String newPassword) {
        SysUser user = userMapper.findByUsername(username);
        if (user == null) {
            return Result.error("用户名不存在");
        }
        if (user.getPhone() == null || !user.getPhone().equals(phone)) {
            return Result.error("手机号与注册信息不匹配");
        }
        SysUser updateUser = new SysUser();
        updateUser.setId(user.getId());
        updateUser.setPassword(Sha256Util.encrypt(newPassword));
        userMapper.update(updateUser);
        return Result.success("密码重置成功");
    }
}

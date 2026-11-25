package com.campus.book.service;

import com.campus.book.entity.*;
import com.campus.book.mapper.*;
import com.campus.book.util.Result;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

/**
 * 校园认证服务
 */
@Service
public class CampusAuthService {

    @Autowired
    private CampusAuthMapper campusAuthMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private NotificationMapper notificationMapper;
    @Autowired
    private PointsRecordMapper pointsRecordMapper;

    /** 提交认证申请（支持已通过后重新编辑提交） */
    public Result<?> submit(CampusAuth auth) {
        CampusAuth existing = campusAuthMapper.findByUserId(auth.getUserId());
        if (existing != null && existing.getStatus() == 0) {
            return Result.error("已有待审核的认证申请");
        }
        if (existing != null && existing.getStatus() == 1) {
            // 已通过，允许修改后重新提交审核
            existing.setRealName(auth.getRealName());
            existing.setStudentId(auth.getStudentId());
            existing.setSchool(auth.getSchool());
            existing.setCollege(auth.getCollege());
            existing.setCardImage(auth.getCardImage());
            existing.setStatus(0);
            existing.setRejectReason(null);
            campusAuthMapper.update(existing);
            SysUser user = new SysUser();
            user.setId(auth.getUserId());
            user.setAuthStatus(1); // 待审核
            userMapper.update(user);
            return Result.success("认证信息已更新，等待重新审核");
        }
        auth.setStatus(0);
        campusAuthMapper.insert(auth);
        // 更新用户认证状态
        SysUser user = new SysUser();
        user.setId(auth.getUserId());
        user.setAuthStatus(1); // 待审核
        userMapper.update(user);
        return Result.success("认证申请已提交");
    }

    /** 审核认证 */
    @Transactional
    public Result<?> review(Long authId, Integer status, String rejectReason, Long reviewerId) {
        CampusAuth auth = campusAuthMapper.findById(authId);
        if (auth == null) {
            return Result.error("认证记录不存在");
        }
        auth.setStatus(status); // 1通过 2拒绝
        auth.setReviewerId(reviewerId);
        auth.setReviewTime(new Date());
        if (status == 2) {
            auth.setRejectReason(rejectReason);
        }
        campusAuthMapper.update(auth);
        // 更新用户认证状态
        SysUser userUpdate = new SysUser();
        userUpdate.setId(auth.getUserId());
        userUpdate.setAuthStatus(status == 1 ? 2 : 3);
        // 如果通过，同步学号、学院和学校信息
        if (status == 1) {
            userUpdate.setStudentId(auth.getStudentId());
            userUpdate.setCollege(auth.getCollege());
            userUpdate.setSchool(auth.getSchool());
        }
        userMapper.update(userUpdate);
        // 发送通知
        String title = status == 1 ? "认证通过" : "认证未通过";
        String content = status == 1 ? "您的校园认证已通过审核"
                : "您的校园认证未通过，原因：" + rejectReason;
        Notification notification = new Notification();
        notification.setUserId(auth.getUserId());
        notification.setTitle(title);
        notification.setContent(content);
        notification.setType(1);
        notificationMapper.insert(notification);
        // 认证通过给积分奖励（仅首次通过）
        if (status == 1 && auth.getReviewTime() == null) {
            userMapper.updatePoints(auth.getUserId(), 20);
            PointsRecord record = new PointsRecord();
            record.setUserId(auth.getUserId());
            record.setPoints(20);
            record.setType(3);
            record.setSource("校园认证");
            record.setDescription("完成校园认证奖励");
            pointsRecordMapper.insert(record);
        }
        return Result.success("审核完成");
    }

    /** 分页查询认证列表 */
    public PageInfo<CampusAuth> findList(int pageNum, int pageSize, Integer status, String college, String realName) {
        PageHelper.startPage(pageNum, pageSize);
        return new PageInfo<>(campusAuthMapper.findList(status, college, realName));
    }

    /** 根据ID获取 */
    public CampusAuth findById(Long id) {
        return campusAuthMapper.findById(id);
    }

    /** 根据用户ID获取最新认证 */
    public CampusAuth findByUserId(Long userId) {
        return campusAuthMapper.findByUserId(userId);
    }
}

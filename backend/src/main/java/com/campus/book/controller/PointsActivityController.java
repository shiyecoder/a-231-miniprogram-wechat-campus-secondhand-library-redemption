package com.campus.book.controller;

import com.campus.book.entity.PointsActivity;
import com.campus.book.entity.PointsRecord;
import com.campus.book.entity.SysUser;
import com.campus.book.mapper.PointsActivityMapper;
import com.campus.book.mapper.PointsRecordMapper;
import com.campus.book.mapper.UserMapper;
import com.campus.book.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

/** 积分活动控制器 */
@RestController
@RequestMapping("/api/pointsActivity")
public class PointsActivityController {
    @Autowired
    private PointsActivityMapper activityMapper;
    @Autowired
    private PointsRecordMapper pointsRecordMapper;
    @Autowired
    private UserMapper userMapper;

    @GetMapping("/list")
    public Result<List<PointsActivity>> list() { return Result.success(activityMapper.findAll()); }

    /** 报名参与积分活动（不立即发放积分，活动完成后由管理员发放） */
    @PostMapping("/join/{id}")
    public Result<?> join(@PathVariable Long id, @RequestAttribute("userId") Long userId) {
        PointsActivity activity = activityMapper.findById(id);
        if (activity == null || activity.getStatus() != 1) {
            return Result.error("活动不存在或已结束");
        }
        Date now = new Date();
        if (activity.getStartTime() != null && now.before(activity.getStartTime())) {
            return Result.error("活动尚未开始");
        }
        if (activity.getEndTime() != null && now.after(activity.getEndTime())) {
            return Result.error("活动已结束");
        }
        SysUser user = userMapper.findById(userId);
        if (user == null || user.getAuthStatus() != 2) {
            return Result.error("请先完成校园认证");
        }
        String source = "活动参与#" + id;
        int count = pointsRecordMapper.countByUserAndSource(userId, source);
        if (count > 0) {
            return Result.error("您已报名该活动");
        }
        // 仅记录报名，不立即发放积分
        int reward = activity.getRewardPoints() != null && activity.getRewardPoints() > 0
                ? activity.getRewardPoints()
                : (int) Math.round(10 * (activity.getMultiplier() != null ? activity.getMultiplier() : 1.0));
        PointsRecord record = new PointsRecord();
        record.setUserId(userId);
        record.setPoints(0);
        record.setType(2);
        record.setSource(source);
        record.setDescription("报名参与活动「" + activity.getTitle() + "」，完成后可获得" + reward + "积分");
        pointsRecordMapper.insert(record);
        return Result.success("报名成功，完成活动后将获得" + reward + "积分");
    }

    /** 检查用户是否已参与某些活动 */
    @GetMapping("/joinStatus")
    public Result<?> joinStatus(@RequestAttribute("userId") Long userId) {
        List<PointsActivity> all = activityMapper.findAll();
        java.util.Map<Long, Boolean> status = new java.util.HashMap<>();
        for (PointsActivity act : all) {
            String source = "活动参与#" + act.getId();
            status.put(act.getId(), pointsRecordMapper.countByUserAndSource(userId, source) > 0);
        }
        return Result.success(status);
    }

    @PostMapping("/add")
    public Result<?> add(@RequestBody PointsActivity activity) {
        activityMapper.insert(activity);
        return Result.success("添加成功");
    }

    @PutMapping("/update")
    public Result<?> update(@RequestBody PointsActivity activity) {
        activityMapper.update(activity);
        return Result.success("更新成功");
    }

    @DeleteMapping("/delete/{id}")
    public Result<?> delete(@PathVariable Long id) {
        activityMapper.deleteById(id);
        return Result.success("删除成功");
    }
}

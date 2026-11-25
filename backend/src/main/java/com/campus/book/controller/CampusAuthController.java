package com.campus.book.controller;

import com.campus.book.entity.CampusAuth;
import com.campus.book.service.CampusAuthService;
import com.campus.book.util.Result;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 校园认证控制器
 */
@RestController
@RequestMapping("/api/campusAuth")
public class CampusAuthController {

    @Autowired
    private CampusAuthService campusAuthService;

    /** 提交认证申请（小程序） */
    @PostMapping("/submit")
    public Result<?> submit(@RequestAttribute("userId") Long userId, @RequestBody CampusAuth auth) {
        auth.setUserId(userId);
        return campusAuthService.submit(auth);
    }

    /** 查询认证列表（后台） */
    @GetMapping("/list")
    public Result<PageInfo<CampusAuth>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String college,
            @RequestParam(required = false) String realName) {
        return Result.success(campusAuthService.findList(pageNum, pageSize, status, college, realName));
    }

    /** 审核认证 */
    @PostMapping("/review")
    public Result<?> review(@RequestAttribute("userId") Long reviewerId, @RequestBody Map<String, Object> params) {
        Long authId = Long.valueOf(params.get("id").toString());
        Integer status = Integer.valueOf(params.get("status").toString());
        String reason = params.get("rejectReason") != null ? params.get("rejectReason").toString() : null;
        return campusAuthService.review(authId, status, reason, reviewerId);
    }

    /** 审核认证（PUT别名） */
    @PutMapping("/review")
    public Result<?> reviewPut(@RequestAttribute("userId") Long reviewerId, @RequestBody Map<String, Object> params) {
        Long authId = Long.valueOf(params.get("id").toString());
        Integer status = Integer.valueOf(params.get("status").toString());
        String reason = params.get("rejectReason") != null ? params.get("rejectReason").toString() : null;
        return campusAuthService.review(authId, status, reason, reviewerId);
    }

    /** 获取认证详情 */
    @GetMapping("/{id}")
    public Result<CampusAuth> detail(@PathVariable Long id) {
        return Result.success(campusAuthService.findById(id));
    }

    /** 获取我的认证（小程序） */
    @GetMapping("/my")
    public Result<CampusAuth> myAuth(@RequestAttribute("userId") Long userId) {
        return Result.success(campusAuthService.findByUserId(userId));
    }
}

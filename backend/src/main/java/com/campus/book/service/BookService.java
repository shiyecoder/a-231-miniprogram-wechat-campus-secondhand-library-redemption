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
import java.util.List;

/**
 * 图书服务
 */
@Service
public class BookService {

    @Autowired
    private BookMapper bookMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private PointsRecordMapper pointsRecordMapper;
    @Autowired
    private PointsActivityMapper pointsActivityMapper;
    @Autowired
    private NotificationMapper notificationMapper;

    /** 分页查询图书 */
    public PageInfo<Book> findList(int pageNum, int pageSize, String title, String author,
                                   Long categoryId, Integer status, Long publisherId,
                                   String isbn, String college, String school) {
        PageHelper.startPage(pageNum, pageSize);
        return new PageInfo<>(bookMapper.findList(title, author, categoryId, status, publisherId, isbn, college, school));
    }

    /** 获取图书详情 */
    public Book findById(Long id) {
        return bookMapper.findById(id);
    }

    /** 发布图书（小程序用户） */
    @Transactional
    public Result<?> publish(Book book) {
        SysUser user = userMapper.findById(book.getPublisherId());
        if (user == null || user.getAuthStatus() != 2) {
            return Result.error("请先完成校园认证");
        }
        book.setStatus(0); // 待审核
        if (book.getPointsValue() == null) {
            book.setPointsValue(10);
        }
        bookMapper.insert(book);
        return Result.success("图书发布成功，等待审核");
    }

    /** 审核图书（管理端） */
    @Transactional
    public Result<?> review(Long bookId, Integer status, String rejectReason, Long reviewerId) {
        Book book = bookMapper.findById(bookId);
        if (book == null) {
            return Result.error("图书不存在");
        }
        Book update = new Book();
        update.setId(bookId);
        update.setStatus(status); // 1通过 4拒绝
        update.setReviewerId(reviewerId);
        update.setReviewTime(new Date());
        if (status == 4) {
            update.setRejectReason(rejectReason);
        }
        bookMapper.update(update);
        // 发送通知给发布者
        String title = status == 1 ? "图书审核通过" : "图书审核拒绝";
        String content = status == 1
                ? "您发布的《" + book.getTitle() + "》已通过审核"
                : "您发布的《" + book.getTitle() + "》审核未通过，原因：" + rejectReason;
        Notification notification = new Notification();
        notification.setUserId(book.getPublisherId());
        notification.setTitle(title);
        notification.setContent(content);
        notification.setType(1);
        notificationMapper.insert(notification);
        // 如果通过，给发布者加积分
        if (status == 1) {
            int basePoints = book.getPointsValue() != null ? book.getPointsValue() : 10;
            int points = applyActivityMultiplier(basePoints);
            userMapper.updatePoints(book.getPublisherId(), points);
            PointsRecord record = new PointsRecord();
            record.setUserId(book.getPublisherId());
            record.setPoints(points);
            record.setType(points > basePoints ? 2 : 0);
            record.setSource("捐赠图书");
            record.setDescription("捐赠《" + book.getTitle() + "》获得积分" + (points > basePoints ? "（活动加倍）" : ""));
            pointsRecordMapper.insert(record);
        }
        return Result.success("审核完成");
    }

    /** 下架图书 */
    public Result<?> takeDown(Long bookId) {
        Book update = new Book();
        update.setId(bookId);
        update.setStatus(2);
        bookMapper.update(update);
        return Result.success("已下架");
    }

    /** 重新上架 */
    public Result<?> putOnShelf(Long bookId) {
        Book update = new Book();
        update.setId(bookId);
        update.setStatus(1);
        bookMapper.update(update);
        return Result.success("已上架");
    }

    /** 更新图书信息 */
    public Result<?> update(Book book) {
        bookMapper.update(book);
        return Result.success("更新成功");
    }

    /** 检查当前是否有生效的积分活动，有则应用倍率 */
    private int applyActivityMultiplier(int basePoints) {
        List<PointsActivity> actives = pointsActivityMapper.findActive();
        if (actives != null && !actives.isEmpty()) {
            double maxMultiplier = 1.0;
            for (PointsActivity act : actives) {
                if (act.getMultiplier() != null && act.getMultiplier() > maxMultiplier) {
                    maxMultiplier = act.getMultiplier();
                }
            }
            return (int) Math.round(basePoints * maxMultiplier);
        }
        return basePoints;
    }
}

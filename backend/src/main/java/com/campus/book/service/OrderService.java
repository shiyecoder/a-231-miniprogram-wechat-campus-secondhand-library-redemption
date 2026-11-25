package com.campus.book.service;

import com.campus.book.entity.*;
import com.campus.book.mapper.*;
import com.campus.book.util.DateFormatUtil;
import com.campus.book.util.Result;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 订单服务 - 兑换订单管理、状态流转、漂流轨迹
 */
@Service
public class OrderService {

    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private OrderLogMapper orderLogMapper;
    @Autowired
    private BookMapper bookMapper;
    @Autowired
    private BookTrailMapper bookTrailMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private PointsRecordMapper pointsRecordMapper;
    @Autowired
    private PointsActivityMapper pointsActivityMapper;
    @Autowired
    private NotificationMapper notificationMapper;

    /**
     * 创建兑换订单（小程序用户发起）
     */
    @Transactional
    public Result<?> createOrder(Long requesterId, Long bookId) {
        Book book = bookMapper.findById(bookId);
        if (book == null || book.getStatus() != 1) {
            return Result.error("图书不可兑换");
        }
        SysUser requester = userMapper.findById(requesterId);
        if (requester.getAuthStatus() != 2) {
            return Result.error("请先完成校园认证");
        }
        if (requester.getPoints() < book.getPointsValue()) {
            return Result.error("积分不足");
        }
        if (book.getPublisherId().equals(requesterId)) {
            return Result.error("不能兑换自己发布的图书");
        }
        // 创建订单
        ExchangeOrder order = new ExchangeOrder();
        order.setOrderNo(DateFormatUtil.generateOrderNo());
        order.setBookId(bookId);
        order.setRequesterId(requesterId);
        order.setPublisherId(book.getPublisherId());
        order.setPointsCost(book.getPointsValue());
        order.setStatus(0); // 申请中
        orderMapper.insert(order);
        // 锁定图书，其他人不可再兑换
        Book lockBook = new Book();
        lockBook.setId(bookId);
        lockBook.setStatus(2); // 兑换中
        bookMapper.update(lockBook);
        // 扣减积分
        userMapper.updatePoints(requesterId, -book.getPointsValue());
        // 记录积分变动
        PointsRecord record = new PointsRecord();
        record.setUserId(requesterId);
        record.setPoints(-book.getPointsValue());
        record.setType(1); // 兑换消耗
        record.setSource("兑换图书");
        record.setDescription("兑换《" + book.getTitle() + "》消耗积分");
        pointsRecordMapper.insert(record);
        // 记录订单日志
        addOrderLog(order.getId(), requesterId, requester.getNickname(), "提交申请",
                requester.getNickname() + "申请兑换《" + book.getTitle() + "》");
        // 通知发布者
        sendNotification(book.getPublisherId(), "收到兑换申请",
                requester.getNickname() + "申请兑换您发布的《" + book.getTitle() + "》", 2);
        return Result.success("兑换申请已提交");
    }

    /**
     * 同意兑换申请（发布者操作）
     */
    @Transactional
    public Result<?> approve(Long orderId, Long operatorId) {
        ExchangeOrder order = orderMapper.findById(orderId);
        if (order == null || order.getStatus() != 0) {
            return Result.error("订单状态不允许操作");
        }
        SysUser operator = userMapper.findById(operatorId);
        order.setStatus(1); // 待自提
        orderMapper.update(order);
        addOrderLog(orderId, operatorId, operator.getNickname(), "同意申请", "发布者同意兑换申请");
        // 通知申请者
        sendNotification(order.getRequesterId(), "兑换申请已通过",
                "您的兑换申请已通过，请尽快联系对方完成自提", 2);
        return Result.success("已同意");
    }

    /**
     * 拒绝兑换申请
     */
    @Transactional
    public Result<?> reject(Long orderId, Long operatorId, String reason) {
        ExchangeOrder order = orderMapper.findById(orderId);
        if (order == null || order.getStatus() != 0) {
            return Result.error("订单状态不允许操作");
        }
        SysUser operator = userMapper.findById(operatorId);
        order.setStatus(4); // 已拒绝
        order.setRejectReason(reason);
        orderMapper.update(order);
        // 恢复图书为可兑换状态
        Book restoreBook = new Book();
        restoreBook.setId(order.getBookId());
        restoreBook.setStatus(1);
        bookMapper.update(restoreBook);
        // 退回积分
        userMapper.updatePoints(order.getRequesterId(), order.getPointsCost());
        PointsRecord record = new PointsRecord();
        record.setUserId(order.getRequesterId());
        record.setPoints(order.getPointsCost());
        record.setType(7); // 退回
        record.setSource("兑换退回");
        record.setDescription("兑换申请被拒绝，积分退回");
        pointsRecordMapper.insert(record);
        addOrderLog(orderId, operatorId, operator.getNickname(), "拒绝申请", "拒绝原因：" + reason);
        sendNotification(order.getRequesterId(), "兑换被拒绝", "您的兑换申请被拒绝，积分已退回。原因：" + reason, 2);
        return Result.success("已拒绝");
    }

    /**
     * 确认完成
     */
    @Transactional
    public Result<?> complete(Long orderId, Long operatorId) {
        ExchangeOrder order = orderMapper.findById(orderId);
        if (order == null || order.getStatus() != 1) {
            return Result.error("订单状态不允许操作");
        }
        // 只有兑换者才能确认完成
        if (!order.getRequesterId().equals(operatorId)) {
            return Result.error("只有兑换者才能确认完成");
        }
        SysUser operator = userMapper.findById(operatorId);
        order.setStatus(2); // 已完成
        order.setCompleteTime(new Date());
        orderMapper.update(order);
        // 更新图书状态为已兑换
        Book book = new Book();
        book.setId(order.getBookId());
        book.setStatus(3); // 已兑换
        bookMapper.update(book);
        // 增加兑换次数
        Book fullBook = bookMapper.findById(order.getBookId());
        Book countUpdate = new Book();
        countUpdate.setId(order.getBookId());
        countUpdate.setExchangeCount(fullBook.getExchangeCount() + 1);
        bookMapper.update(countUpdate);
        // 给发布者加积分（应用活动倍率）
        int basePoints = order.getPointsCost();
        int earnedPoints = applyActivityMultiplier(basePoints);
        userMapper.updatePoints(order.getPublisherId(), earnedPoints);
        PointsRecord pubRecord = new PointsRecord();
        pubRecord.setUserId(order.getPublisherId());
        pubRecord.setPoints(earnedPoints);
        pubRecord.setType(earnedPoints > basePoints ? 2 : 0);
        pubRecord.setSource("捐赠图书");
        pubRecord.setDescription("图书兑换完成获得积分" + (earnedPoints > basePoints ? "（活动加倍）" : ""));
        pointsRecordMapper.insert(pubRecord);
        // 记录漂流轨迹
        SysUser fromUser = userMapper.findById(order.getPublisherId());
        SysUser toUser = userMapper.findById(order.getRequesterId());
        BookTrail trail = new BookTrail();
        trail.setBookId(order.getBookId());
        trail.setFromUserId(order.getPublisherId());
        trail.setFromUsername(fromUser != null ? fromUser.getNickname() : "");
        trail.setToUserId(order.getRequesterId());
        trail.setToUsername(toUser != null ? toUser.getNickname() : "");
        trail.setOrderId(orderId);
        trail.setExchangeTime(new Date());
        bookTrailMapper.insert(trail);
        addOrderLog(orderId, operatorId, operator.getNickname(), "确认完成", "兑换完成，线下自提成功");
        return Result.success("已确认完成");
    }

    /**
     * 取消订单
     */
    @Transactional
    public Result<?> cancel(Long orderId, Long operatorId, String reason) {
        ExchangeOrder order = orderMapper.findById(orderId);
        if (order == null || (order.getStatus() != 0 && order.getStatus() != 1)) {
            return Result.error("订单状态不允许取消");
        }
        SysUser operator = userMapper.findById(operatorId);
        order.setStatus(3); // 已取消
        order.setCancelReason(reason);
        orderMapper.update(order);
        // 恢复图书为可兑换状态
        Book restoreBook = new Book();
        restoreBook.setId(order.getBookId());
        restoreBook.setStatus(1);
        bookMapper.update(restoreBook);
        // 退回积分
        userMapper.updatePoints(order.getRequesterId(), order.getPointsCost());
        PointsRecord record = new PointsRecord();
        record.setUserId(order.getRequesterId());
        record.setPoints(order.getPointsCost());
        record.setType(7);
        record.setSource("订单取消");
        record.setDescription("取消订单，积分退回");
        pointsRecordMapper.insert(record);
        addOrderLog(orderId, operatorId, operator.getNickname(), "取消订单", "取消原因：" + reason);
        return Result.success("已取消");
    }

    /** 分页查询订单列表（后台） */
    public PageInfo<ExchangeOrder> findList(int pageNum, int pageSize, String orderNo, Integer status,
                                            Long requesterId, Long publisherId) {
        PageHelper.startPage(pageNum, pageSize);
        return new PageInfo<>(orderMapper.findList(orderNo, status, requesterId, publisherId));
    }

    /** 查询用户相关订单（小程序） */
    public PageInfo<ExchangeOrder> findByUserId(int pageNum, int pageSize, Long userId, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        return new PageInfo<>(orderMapper.findByUserId(userId, status));
    }

    /** 获取订单详情 */
    public ExchangeOrder findById(Long id) {
        return orderMapper.findById(id);
    }

    /** 获取订单操作日志 */
    public List<OrderLog> getOrderLogs(Long orderId) {
        return orderLogMapper.findByOrderId(orderId);
    }

    /** 添加操作日志 */
    private void addOrderLog(Long orderId, Long operatorId, String operatorName, String operation, String detail) {
        OrderLog log = new OrderLog();
        log.setOrderId(orderId);
        log.setOperatorId(operatorId);
        log.setOperatorName(operatorName);
        log.setOperation(operation);
        log.setDetail(detail);
        orderLogMapper.insert(log);
    }

    /** 发送通知 */
    private void sendNotification(Long userId, String title, String content, int type) {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setType(type);
        notificationMapper.insert(notification);
    }

    /**
     * 自动取消超时的"申请中"订单（系统定时任务调用）
     */
    @Transactional
    public int autoCancelExpiredPending(int days) {
        List<ExchangeOrder> expiredOrders = orderMapper.findExpiredPending(days);
        for (ExchangeOrder order : expiredOrders) {
            order.setStatus(3); // 已取消
            order.setCancelReason("系统自动取消：申请超过" + days + "天未处理");
            orderMapper.update(order);
            // 恢复图书为可兑换状态
            Book restoreBook = new Book();
            restoreBook.setId(order.getBookId());
            restoreBook.setStatus(1);
            bookMapper.update(restoreBook);
            // 退回积分
            userMapper.updatePoints(order.getRequesterId(), order.getPointsCost());
            PointsRecord record = new PointsRecord();
            record.setUserId(order.getRequesterId());
            record.setPoints(order.getPointsCost());
            record.setType(7);
            record.setSource("超时取消");
            record.setDescription("订单超时未处理，系统自动取消，积分退回");
            pointsRecordMapper.insert(record);
            addOrderLog(order.getId(), 0L, "系统", "超时取消",
                    "申请超过" + days + "天未处理，系统自动取消");
            sendNotification(order.getRequesterId(), "订单已自动取消",
                    "您的兑换申请（" + order.getOrderNo() + "）超过" + days + "天未处理，已自动取消，积分已退回", 2);
            sendNotification(order.getPublisherId(), "订单已自动取消",
                    "兑换申请（" + order.getOrderNo() + "）超过" + days + "天未处理，已被系统自动取消", 2);
        }
        return expiredOrders.size();
    }

    /**
     * 提醒超时的"待自提"订单双方（系统定时任务调用）
     */
    public int remindExpiredPickup(int days) {
        List<ExchangeOrder> expiredOrders = orderMapper.findExpiredPickup(days);
        for (ExchangeOrder order : expiredOrders) {
            sendNotification(order.getRequesterId(), "自提提醒",
                    "您的兑换订单（" + order.getOrderNo() + "）已通过" + days + "天仍未完成自提，请尽快联系对方", 2);
            sendNotification(order.getPublisherId(), "自提提醒",
                    "兑换订单（" + order.getOrderNo() + "）已通过" + days + "天仍未完成自提，请尽快联系对方", 2);
        }
        return expiredOrders.size();
    }

    /**
     * 管理员强制取消订单
     */
    @Transactional
    public Result<?> forceCancel(Long orderId, String reason) {
        ExchangeOrder order = orderMapper.findById(orderId);
        if (order == null) return Result.error("订单不存在");
        if (order.getStatus() == 2 || order.getStatus() == 3 || order.getStatus() == 4) {
            return Result.error("该订单已结束，无法操作");
        }
        order.setStatus(3);
        order.setCancelReason("管理员强制取消：" + reason);
        orderMapper.update(order);
        // 恢复图书为可兑换状态
        Book restoreBook = new Book();
        restoreBook.setId(order.getBookId());
        restoreBook.setStatus(1);
        bookMapper.update(restoreBook);
        // 退回积分
        userMapper.updatePoints(order.getRequesterId(), order.getPointsCost());
        PointsRecord record = new PointsRecord();
        record.setUserId(order.getRequesterId());
        record.setPoints(order.getPointsCost());
        record.setType(7);
        record.setSource("管理员取消");
        record.setDescription("管理员强制取消订单，积分退回");
        pointsRecordMapper.insert(record);
        addOrderLog(orderId, 0L, "管理员", "强制取消", "管理员强制取消：" + reason);
        sendNotification(order.getRequesterId(), "订单被管理员取消",
                "您的兑换订单（" + order.getOrderNo() + "）已被管理员取消：" + reason + "，积分已退回", 2);
        sendNotification(order.getPublisherId(), "订单被管理员取消",
                "兑换订单（" + order.getOrderNo() + "）已被管理员取消：" + reason, 2);
        return Result.success("已强制取消");
    }

    /**
     * 管理员强制完成订单
     */
    @Transactional
    public Result<?> forceComplete(Long orderId) {
        ExchangeOrder order = orderMapper.findById(orderId);
        if (order == null) return Result.error("订单不存在");
        if (order.getStatus() != 1) {
            return Result.error("只有待自提状态的订单可以强制完成");
        }
        order.setStatus(2);
        order.setCompleteTime(new Date());
        orderMapper.update(order);
        // 图书状态改为已兑换
        Book book = new Book();
        book.setId(order.getBookId());
        book.setStatus(3);
        bookMapper.update(book);
        // 增加兑换次数
        Book fullBook = bookMapper.findById(order.getBookId());
        Book countUpdate = new Book();
        countUpdate.setId(order.getBookId());
        countUpdate.setExchangeCount(fullBook.getExchangeCount() + 1);
        bookMapper.update(countUpdate);
        // 给发布者加积分（应用活动倍率）
        int forceBasePoints = order.getPointsCost();
        int forceEarnedPoints = applyActivityMultiplier(forceBasePoints);
        userMapper.updatePoints(order.getPublisherId(), forceEarnedPoints);
        PointsRecord pubRecord = new PointsRecord();
        pubRecord.setUserId(order.getPublisherId());
        pubRecord.setPoints(forceEarnedPoints);
        pubRecord.setType(forceEarnedPoints > forceBasePoints ? 2 : 0);
        pubRecord.setSource("管理员完成");
        pubRecord.setDescription("管理员强制完成订单，获得积分" + (forceEarnedPoints > forceBasePoints ? "（活动加倍）" : ""));
        pointsRecordMapper.insert(pubRecord);
        // 漂流轨迹
        SysUser fromUser = userMapper.findById(order.getPublisherId());
        SysUser toUser = userMapper.findById(order.getRequesterId());
        BookTrail trail = new BookTrail();
        trail.setBookId(order.getBookId());
        trail.setFromUserId(order.getPublisherId());
        trail.setFromUsername(fromUser != null ? fromUser.getNickname() : "");
        trail.setToUserId(order.getRequesterId());
        trail.setToUsername(toUser != null ? toUser.getNickname() : "");
        trail.setOrderId(orderId);
        trail.setExchangeTime(new Date());
        bookTrailMapper.insert(trail);
        addOrderLog(orderId, 0L, "管理员", "强制完成", "管理员强制完成订单");
        sendNotification(order.getRequesterId(), "订单已由管理员完成",
                "您的兑换订单（" + order.getOrderNo() + "）已由管理员标记为完成", 2);
        sendNotification(order.getPublisherId(), "订单已由管理员完成",
                "兑换订单（" + order.getOrderNo() + "）已由管理员标记为完成", 2);
        return Result.success("已强制完成");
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

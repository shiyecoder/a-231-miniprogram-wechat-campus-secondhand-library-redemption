package com.campus.book.task;

import com.campus.book.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 订单定时任务 - 处理异常/超时订单
 */
@Component
public class OrderScheduleTask {

    private static final Logger log = LoggerFactory.getLogger(OrderScheduleTask.class);

    @Autowired
    private OrderService orderService;

    /**
     * 每天凌晨2点执行：自动取消超过7天未处理的"申请中"订单
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void autoCancelExpiredOrders() {
        log.info("开始执行超时订单自动取消任务...");
        int count = orderService.autoCancelExpiredPending(7);
        log.info("超时订单自动取消任务完成，处理{}条", count);
    }

    /**
     * 每天凌晨3点执行：提醒超过14天未完成自提的订单
     */
    @Scheduled(cron = "0 0 3 * * ?")
    public void remindExpiredPickupOrders() {
        log.info("开始执行超时自提提醒任务...");
        int count = orderService.remindExpiredPickup(14);
        log.info("超时自提提醒任务完成，提醒{}条", count);
    }
}

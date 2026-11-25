package com.campus.book.mapper;

import com.campus.book.entity.OrderLog;
import org.apache.ibatis.annotations.*;
import java.util.List;

/** 订单操作日志Mapper */
@Mapper
public interface OrderLogMapper {
    @Select("SELECT * FROM order_log WHERE order_id = #{orderId} ORDER BY create_time")
    List<OrderLog> findByOrderId(@Param("orderId") Long orderId);

    @Insert("INSERT INTO order_log(order_id, operator_id, operator_name, operation, detail) VALUES(#{orderId}, #{operatorId}, #{operatorName}, #{operation}, #{detail})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(OrderLog log);
}

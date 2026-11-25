package com.shizhuji.mapper;

import com.shizhuji.entity.OrderItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 订单项Mapper接口
 */
@Mapper
public interface OrderItemMapper {

    /** 根据订单ID查询订单项列表 */
    List<OrderItem> findByOrderId(@Param("orderId") Long orderId);

    /** 新增订单项 */
    int insert(OrderItem orderItem);

    /** 批量新增订单项 */
    int batchInsert(@Param("list") List<OrderItem> list);
}
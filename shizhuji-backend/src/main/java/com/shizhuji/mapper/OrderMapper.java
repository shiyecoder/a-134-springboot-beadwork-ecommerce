package com.shizhuji.mapper;

import com.shizhuji.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

/**
 * 订单Mapper接口
 */
@Mapper
public interface OrderMapper {

    /** 查询用户的订单列表（可按状态筛选） */
    List<Order> findByUserId(@Param("userId") Long userId, @Param("status") Integer status);

    /** 根据ID查询订单 */
    Order findById(@Param("id") Long id);

    /** 查询所有订单（管理端，支持订单号和状态筛选） */
    List<Order> findAll(@Param("orderNo") String orderNo, @Param("status") Integer status);

    /** 新增订单 */
    int insert(Order order);

    /** 更新订单 */
    int updateById(Order order);

    /** 统计订单总数 */
    int countAll();

    /** 按状态统计订单数 */
    int countByStatus(@Param("status") Integer status);

    /** 统计总销售额 */
    BigDecimal sumAmount();

    /** 按日期范围统计销售额 */
    BigDecimal sumAmountByDateRange(@Param("startDate") String startDate, @Param("endDate") String endDate);

    /** 按日期范围统计订单数 */
    int countByDateRange(@Param("startDate") String startDate, @Param("endDate") String endDate);

    /** 查询最近N条订单 */
    List<Order> findRecentOrders(@Param("limit") Integer limit);
}
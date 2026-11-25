package com.shizhuji.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 仪表盘数据统计Mapper接口
 */
@Mapper
public interface DashboardMapper {

    /** 获取总销售额 */
    BigDecimal getTotalSales();

    /** 获取总订单数 */
    Integer getTotalOrders();

    /** 获取总用户数 */
    Integer getTotalUsers();

    /** 获取总商品数 */
    Integer getTotalProducts();

    /** 获取每日销售额（最近N天） */
    List<Map<String, Object>> getDailySales(@Param("days") Integer days);

    /** 获取分类销售额 */
    List<Map<String, Object>> getSalesByCategory();

    /** 获取各状态订单数量 */
    List<Map<String, Object>> getOrderStatusCount();

    /** 获取每日新增用户数（最近N天） */
    List<Map<String, Object>> getDailyNewUsers(@Param("days") Integer days);

    /** 获取用户角色分布 */
    List<Map<String, Object>> getUserRoleStats();

    /** 获取商品库存分布 */
    List<Map<String, Object>> getProductStockStats();
}
package com.shizhuji.service;

import com.shizhuji.entity.Order;
import com.shizhuji.entity.Product;
import com.shizhuji.mapper.DashboardMapper;
import com.shizhuji.mapper.OrderMapper;
import com.shizhuji.mapper.ProductMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 仪表盘数据统计服务类
 */
@Service
public class DashboardService {

    @Autowired
    private DashboardMapper dashboardMapper;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private OrderMapper orderMapper;

    /**
     * 获取统计概览数据
     */
    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();
        BigDecimal totalSales = dashboardMapper.getTotalSales();
        stats.put("totalSales", totalSales != null ? totalSales : BigDecimal.ZERO);
        stats.put("totalOrders", dashboardMapper.getTotalOrders());
        stats.put("totalUsers", dashboardMapper.getTotalUsers());
        stats.put("totalProducts", dashboardMapper.getTotalProducts());
        return stats;
    }

    /**
     * 获取销售趋势（最近7天每日销售额）
     */
    public List<Map<String, Object>> getSalesTrend() {
        return dashboardMapper.getDailySales(7);
    }

    /**
     * 获取分类销售额
     */
    public List<Map<String, Object>> getCategorySales() {
        return dashboardMapper.getSalesByCategory();
    }

    /**
     * 获取各状态订单数量
     */
    public List<Map<String, Object>> getOrderStatus() {
        return dashboardMapper.getOrderStatusCount();
    }

    /**
     * 获取销量排行前10的商品
     */
    public List<Product> getTopProducts() {
        return productMapper.findTopSales(10);
    }

    /**
     * 获取用户增长趋势（最近7天每日新增用户）
     */
    public List<Map<String, Object>> getUserTrend() {
        return dashboardMapper.getDailyNewUsers(7);
    }

    /**
     * 获取用户角色分布
     */
    public List<Map<String, Object>> getUserRoleStats() {
        return dashboardMapper.getUserRoleStats();
    }

    /**
     * 获取商品库存分布
     */
    public List<Map<String, Object>> getProductStockStats() {
        return dashboardMapper.getProductStockStats();
    }

    /**
     * 获取最近10条订单
     */
    public List<Order> getRecentOrders() {
        return orderMapper.findRecentOrders(10);
    }
}
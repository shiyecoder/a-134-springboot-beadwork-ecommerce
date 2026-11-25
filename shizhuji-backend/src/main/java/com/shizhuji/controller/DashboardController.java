package com.shizhuji.controller;

import com.shizhuji.common.Result;
import com.shizhuji.entity.Order;
import com.shizhuji.entity.Product;
import com.shizhuji.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 仪表盘数据统计控制器
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    /**
     * 获取统计概览（总销售额、总订单数、总用户数、总商品数）
     */
    @GetMapping("/stats")
    public Result<?> stats() {
        Map<String, Object> stats = dashboardService.getStats();
        return Result.success(stats);
    }

    /**
     * 获取销售趋势（最近7天每日销售额）
     */
    @GetMapping("/salesTrend")
    public Result<?> salesTrend() {
        List<Map<String, Object>> data = dashboardService.getSalesTrend();
        return Result.success(data);
    }

    /**
     * 获取分类销售额
     */
    @GetMapping("/categorySales")
    public Result<?> categorySales() {
        List<Map<String, Object>> data = dashboardService.getCategorySales();
        return Result.success(data);
    }

    /**
     * 获取各状态订单数量
     */
    @GetMapping("/orderStatus")
    public Result<?> orderStatus() {
        List<Map<String, Object>> data = dashboardService.getOrderStatus();
        return Result.success(data);
    }

    /**
     * 获取销量排行前10的商品
     */
    @GetMapping("/topProducts")
    public Result<?> topProducts() {
        List<Product> data = dashboardService.getTopProducts();
        return Result.success(data);
    }

    /**
     * 获取用户增长趋势（最近7天每日新增用户）
     */
    @GetMapping("/userTrend")
    public Result<?> userTrend() {
        List<Map<String, Object>> data = dashboardService.getUserTrend();
        return Result.success(data);
    }

    /**
     * 获取用户角色分布
     */
    @GetMapping("/userRoleStats")
    public Result<?> userRoleStats() {
        List<Map<String, Object>> data = dashboardService.getUserRoleStats();
        return Result.success(data);
    }

    /**
     * 获取商品库存分布
     */
    @GetMapping("/productStockStats")
    public Result<?> productStockStats() {
        List<Map<String, Object>> data = dashboardService.getProductStockStats();
        return Result.success(data);
    }

    /**
     * 获取最近10条订单
     */
    @GetMapping("/recentOrders")
    public Result<?> recentOrders() {
        List<Order> data = dashboardService.getRecentOrders();
        return Result.success(data);
    }
}
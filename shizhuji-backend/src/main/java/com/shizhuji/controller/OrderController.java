package com.shizhuji.controller;

import com.shizhuji.common.PageResult;
import com.shizhuji.common.Result;
import com.shizhuji.dto.OrderCreateDTO;
import com.shizhuji.entity.Order;
import com.shizhuji.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;

/**
 * 订单控制器
 */
@RestController
@RequestMapping("/api/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    /**
     * 查询当前用户的订单列表
     */
    @GetMapping("/list")
    public Result<?> list(@RequestParam(defaultValue = "1") Integer pageNum,
                          @RequestParam(defaultValue = "10") Integer pageSize,
                          @RequestParam(required = false) Integer status,
                          HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        PageResult<Order> result = orderService.findByUserId(userId, status, pageNum, pageSize);
        return Result.success(result);
    }

    /**
     * 查询订单详情
     */
    @GetMapping("/detail/{id}")
    public Result<?> detail(@PathVariable Long id, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        Order order = orderService.getDetail(id);
        if (order == null || !order.getUserId().equals(userId)) {
            return Result.error("订单不存在");
        }
        return Result.success(order);
    }

    /**
     * 创建订单
     */
    @PostMapping("/create")
    public Result<?> create(@RequestBody OrderCreateDTO dto, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        try {
            Order order = orderService.createOrder(userId, dto.getAddressId(), dto.getCartItemIds(), dto.getRemark());
            return Result.success(order);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 支付订单
     */
    @PutMapping("/pay/{id}")
    public Result<?> pay(@PathVariable Long id, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        try {
            orderService.payOrder(id, userId);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 取消订单
     */
    @PutMapping("/cancel/{id}")
    public Result<?> cancel(@PathVariable Long id, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        try {
            orderService.cancelOrder(id, userId);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 确认收货
     */
    @PutMapping("/receive/{id}")
    public Result<?> receive(@PathVariable Long id, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        try {
            orderService.receiveOrder(id, userId);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 管理端 - 查询所有订单
     */
    @GetMapping("/admin/list")
    public Result<?> adminList(@RequestParam(defaultValue = "1") Integer pageNum,
                               @RequestParam(defaultValue = "10") Integer pageSize,
                               @RequestParam(required = false) String orderNo,
                               @RequestParam(required = false) Integer status,
                               HttpSession session) {
        String role = (String) session.getAttribute("userRole");
        if (!"ADMIN".equals(role)) {
            return Result.error("无权限操作");
        }
        PageResult<Order> result = orderService.findAll(orderNo, status, pageNum, pageSize);
        return Result.success(result);
    }

    /**
     * 管理端 - 查询订单详情
     */
    @GetMapping("/admin/detail/{id}")
    public Result<?> adminDetail(@PathVariable Long id, HttpSession session) {
        String role = (String) session.getAttribute("userRole");
        if (!"ADMIN".equals(role)) {
            return Result.error("无权限操作");
        }
        Order order = orderService.getDetail(id);
        if (order == null) {
            return Result.error("订单不存在");
        }
        return Result.success(order);
    }

    /**
     * 管理端 - 发货
     */
    @PutMapping("/admin/ship/{id}")
    public Result<?> ship(@PathVariable Long id, HttpSession session) {
        String role = (String) session.getAttribute("userRole");
        if (!"ADMIN".equals(role)) {
            return Result.error("无权限操作");
        }
        try {
            orderService.shipOrder(id);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 管理端 - 退款
     */
    @PutMapping("/admin/refund/{id}")
    public Result<?> refund(@PathVariable Long id, HttpSession session) {
        String role = (String) session.getAttribute("userRole");
        if (!"ADMIN".equals(role)) {
            return Result.error("无权限操作");
        }
        try {
            orderService.refundOrder(id);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
}
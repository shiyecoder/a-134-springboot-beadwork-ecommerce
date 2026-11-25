package com.shizhuji.controller;

import com.shizhuji.common.PageResult;
import com.shizhuji.common.Result;
import com.shizhuji.entity.ProductReview;
import com.shizhuji.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;

/**
 * 商品评价控制器
 */
@RestController
@RequestMapping("/api/review")
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    /**
     * 查询商品评价列表（公开接口）
     */
    @GetMapping("/list/{productId}")
    public Result<?> list(@PathVariable Long productId,
                          @RequestParam(defaultValue = "1") Integer pageNum,
                          @RequestParam(defaultValue = "10") Integer pageSize) {
        PageResult<ProductReview> result = reviewService.findByProductId(productId, pageNum, pageSize);
        return Result.success(result);
    }

    /**
     * 新增评价
     */
    @PostMapping("/add")
    public Result<?> add(@RequestBody ProductReview review, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        review.setUserId(userId);
        try {
            reviewService.add(review);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 查询当前用户的订单是否已评价
     */
    @GetMapping("/order/{orderId}/status")
    public Result<?> reviewStatus(@PathVariable Long orderId, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        boolean reviewed = reviewService.hasReviewedOrder(orderId, userId);
        return Result.success(reviewed);
    }

    /**
     * 管理端 - 查询所有评价
     */
    @GetMapping("/admin/list")
    public Result<?> adminList(@RequestParam(defaultValue = "1") Integer pageNum,
                               @RequestParam(defaultValue = "10") Integer pageSize,
                               @RequestParam(required = false) Long productId,
                               HttpSession session) {
        String role = (String) session.getAttribute("userRole");
        if (!"ADMIN".equals(role)) {
            return Result.error("无权限操作");
        }
        PageResult<ProductReview> result = reviewService.findAll(productId, pageNum, pageSize);
        return Result.success(result);
    }

    /**
     * 管理端 - 删除评价
     */
    @DeleteMapping("/admin/delete/{id}")
    public Result<?> adminDelete(@PathVariable Long id, HttpSession session) {
        String role = (String) session.getAttribute("userRole");
        if (!"ADMIN".equals(role)) {
            return Result.error("无权限操作");
        }
        reviewService.delete(id);
        return Result.success();
    }
}
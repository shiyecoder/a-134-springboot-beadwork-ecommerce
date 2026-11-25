package com.shizhuji.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shizhuji.common.PageResult;
import com.shizhuji.entity.Order;
import com.shizhuji.entity.OrderItem;
import com.shizhuji.entity.ProductReview;
import com.shizhuji.mapper.OrderItemMapper;
import com.shizhuji.mapper.OrderMapper;
import com.shizhuji.mapper.ReviewMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 商品评价服务类
 */
@Service
public class ReviewService {

    @Autowired
    private ReviewMapper reviewMapper;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private OrderItemMapper orderItemMapper;

    /**
     * 分页查询商品评价
     */
    public PageResult<ProductReview> findByProductId(Long productId, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<ProductReview> list = reviewMapper.findByProductId(productId);
        PageInfo<ProductReview> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getList(), pageInfo.getTotal(), pageInfo.getPageNum(), pageInfo.getPageSize());
    }

    /**
     * 新增评价
     */
    public void add(ProductReview review) {
        if (review.getOrderId() == null || review.getProductId() == null) {
            throw new RuntimeException("订单或商品信息缺失");
        }
        if (review.getRating() == null || review.getRating() < 1 || review.getRating() > 5) {
            throw new RuntimeException("评分需在1-5之间");
        }

        Order order = orderMapper.findById(review.getOrderId());
        if (order == null || !order.getUserId().equals(review.getUserId())) {
            throw new RuntimeException("订单不存在");
        }
        // 仅已完成订单可评价
        if (!Integer.valueOf(3).equals(order.getStatus())) {
            throw new RuntimeException("当前订单状态不可评价");
        }
        // 每个订单仅允许评价一次
        if (reviewMapper.countByOrderIdAndUserId(review.getOrderId(), review.getUserId()) > 0) {
            throw new RuntimeException("该订单已评价，不能重复评价");
        }

        // 评价商品必须属于该订单
        List<OrderItem> items = orderItemMapper.findByOrderId(review.getOrderId());
        boolean belongsToOrder = items.stream().anyMatch(item -> item.getProductId().equals(review.getProductId()));
        if (!belongsToOrder) {
            throw new RuntimeException("评价商品与订单不匹配");
        }

        reviewMapper.insert(review);
    }

    /**
     * 查询当前用户的订单是否已评价
     */
    public boolean hasReviewedOrder(Long orderId, Long userId) {
        return reviewMapper.countByOrderIdAndUserId(orderId, userId) > 0;
    }

    /**
     * 管理端分页查询所有评价
     */
    public PageResult<ProductReview> findAll(Long productId, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<ProductReview> list = reviewMapper.findAll(productId);
        PageInfo<ProductReview> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getList(), pageInfo.getTotal(), pageInfo.getPageNum(), pageInfo.getPageSize());
    }

    /**
     * 删除评价
     */
    public void delete(Long id) {
        reviewMapper.deleteById(id);
    }

    /**
     * 查询商品平均评分
     */
    public Double getAvgRating(Long productId) {
        return reviewMapper.avgRatingByProductId(productId);
    }
}
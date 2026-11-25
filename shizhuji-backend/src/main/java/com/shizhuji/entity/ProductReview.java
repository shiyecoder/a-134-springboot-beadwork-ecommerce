package com.shizhuji.entity;

import lombok.Data;
import java.util.Date;

/**
 * 商品评价实体类
 * 对应数据库表 product_review
 */
@Data
public class ProductReview {

    /** 评价ID */
    private Long id;
    /** 用户ID */
    private Long userId;
    /** 商品ID */
    private Long productId;
    /** 订单ID */
    private Long orderId;
    /** 评分(1-5) */
    private Integer rating;
    /** 评价内容 */
    private String content;
    /** 评价图片(逗号分隔的URL) */
    private String images;
    /** 创建时间 */
    private Date createTime;

    // ===== 非数据库字段 =====
    /** 用户昵称 */
    private String nickname;
    /** 用户头像 */
    private String avatar;
}
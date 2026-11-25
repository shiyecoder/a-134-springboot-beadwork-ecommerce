package com.shizhuji.entity;

import lombok.Data;

/**
 * 商品图片实体类
 * 对应数据库表 product_image
 */
@Data
public class ProductImage {

    /** 图片ID */
    private Long id;
    /** 商品ID */
    private Long productId;
    /** 图片URL */
    private String imageUrl;
    /** 排序 */
    private Integer sortOrder;
}
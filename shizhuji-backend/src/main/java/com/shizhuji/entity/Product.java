package com.shizhuji.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 商品实体类
 * 对应数据库表 product
 */
@Data
public class Product {

    /** 商品ID */
    private Long id;
    /** 分类ID */
    private Long categoryId;
    /** 商品名称 */
    private String name;
    /** 商品描述 */
    private String description;
    /** 销售价格 */
    private BigDecimal price;
    /** 原价 */
    private BigDecimal originalPrice;
    /** 库存 */
    private Integer stock;
    /** 销量 */
    private Integer sales;
    /** 状态: 1-上架, 0-下架 */
    private Integer status;
    /** 品牌 */
    private String brand;
    /** 产地 */
    private String origin;
    /** 材质 */
    private String material;
    /** 规格 */
    private String specification;
    /** 故事/文化背景 */
    private String story;
    /** 主图URL */
    private String mainImage;
    /** 创建时间 */
    private Date createTime;
    /** 更新时间 */
    private Date updateTime;

    // ===== 非数据库字段 =====
    /** 商品图片列表 */
    private List<ProductImage> images;
    /** 分类名称 */
    private String categoryName;
}
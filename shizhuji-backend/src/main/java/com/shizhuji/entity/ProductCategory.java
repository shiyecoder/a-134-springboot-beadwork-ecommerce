package com.shizhuji.entity;

import lombok.Data;
import java.util.Date;

/**
 * 商品分类实体类
 * 对应数据库表 product_category
 */
@Data
public class ProductCategory {

    /** 分类ID */
    private Long id;
    /** 分类名称 */
    private String name;
    /** 图标 */
    private String icon;
    /** 排序 */
    private Integer sortOrder;
    /** 状态: 1-启用, 0-禁用 */
    private Integer status;
    /** 创建时间 */
    private Date createTime;
}
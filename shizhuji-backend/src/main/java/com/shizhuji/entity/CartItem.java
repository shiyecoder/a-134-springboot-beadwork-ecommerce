package com.shizhuji.entity;

import lombok.Data;
import java.util.Date;

/**
 * 购物车项实体类
 * 对应数据库表 cart_item
 */
@Data
public class CartItem {

    /** 购物车项ID */
    private Long id;
    /** 用户ID */
    private Long userId;
    /** 商品ID */
    private Long productId;
    /** 数量 */
    private Integer quantity;
    /** 是否选中: 1-选中, 0-未选中 */
    private Integer selected;
    /** 创建时间 */
    private Date createTime;

    // ===== 非数据库字段 =====
    /** 关联商品信息 */
    private Product product;
}
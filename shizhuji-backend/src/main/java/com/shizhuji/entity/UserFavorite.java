package com.shizhuji.entity;

import lombok.Data;
import java.util.Date;

/**
 * 用户收藏实体类
 * 对应数据库表 user_favorite
 */
@Data
public class UserFavorite {

    /** 收藏ID */
    private Long id;
    /** 用户ID */
    private Long userId;
    /** 商品ID */
    private Long productId;
    /** 创建时间 */
    private Date createTime;

    // ===== 非数据库字段 =====
    /** 关联商品信息 */
    private Product product;
}
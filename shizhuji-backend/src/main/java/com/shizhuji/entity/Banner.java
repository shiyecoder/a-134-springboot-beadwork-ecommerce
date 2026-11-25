package com.shizhuji.entity;

import lombok.Data;
import java.util.Date;

/**
 * 轮播图实体类
 * 对应数据库表 banner
 */
@Data
public class Banner {

    /** 轮播图ID */
    private Long id;
    /** 标题 */
    private String title;
    /** 图片URL */
    private String imageUrl;
    /** 链接URL */
    private String linkUrl;
    /** 排序 */
    private Integer sortOrder;
    /** 状态: 1-启用, 0-禁用 */
    private Integer status;
    /** 创建时间 */
    private Date createTime;
}
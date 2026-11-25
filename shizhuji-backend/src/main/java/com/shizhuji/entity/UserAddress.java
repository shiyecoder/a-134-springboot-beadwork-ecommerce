package com.shizhuji.entity;

import lombok.Data;
import java.util.Date;

/**
 * 用户收货地址实体类
 * 对应数据库表 user_address
 */
@Data
public class UserAddress {

    /** 地址ID */
    private Long id;
    /** 用户ID */
    private Long userId;
    /** 收货人姓名 */
    private String receiverName;
    /** 联系电话 */
    private String phone;
    /** 省份 */
    private String province;
    /** 城市 */
    private String city;
    /** 区县 */
    private String district;
    /** 详细地址 */
    private String detailAddress;
    /** 是否默认: 1-是, 0-否 */
    private Integer isDefault;
    /** 创建时间 */
    private Date createTime;
}
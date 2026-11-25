package com.shizhuji.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 订单实体类
 * 对应数据库表 orders
 */
@Data
public class Order {

    /** 订单ID */
    private Long id;
    /** 订单编号 */
    private String orderNo;
    /** 用户ID */
    private Long userId;
    /** 订单总金额 */
    private BigDecimal totalAmount;
    /** 实付金额 */
    private BigDecimal payAmount;
    /** 运费 */
    private BigDecimal freightAmount;
    /** 优惠金额 */
    private BigDecimal discountAmount;
    /** 订单状态: 0-待付款, 1-待发货, 2-待收货, 3-已完成, 4-已取消, 5-已退款 */
    private Integer status;
    /** 支付时间 */
    private Date payTime;
    /** 发货时间 */
    private Date shipTime;
    /** 收货时间 */
    private Date receiveTime;
    /** 收货人姓名 */
    private String receiverName;
    /** 收货人电话 */
    private String receiverPhone;
    /** 收货地址 */
    private String receiverAddress;
    /** 备注 */
    private String remark;
    /** 创建时间 */
    private Date createTime;
    /** 更新时间 */
    private Date updateTime;

    // ===== 非数据库字段 =====
    /** 订单项列表 */
    private List<OrderItem> items;
}
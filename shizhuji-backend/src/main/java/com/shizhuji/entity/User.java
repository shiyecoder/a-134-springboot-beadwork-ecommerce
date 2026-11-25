package com.shizhuji.entity;

import lombok.Data;
import java.util.Date;

/**
 * 用户实体类
 * 对应数据库表 sys_user
 */
@Data
public class User {

    /** 用户ID */
    private Long id;
    /** 用户名 */
    private String username;
    /** 密码 */
    private String password;
    /** 昵称 */
    private String nickname;
    /** 头像 */
    private String avatar;
    /** 角色: USER-普通用户, ADMIN-管理员 */
    private String role;
    /** 手机号 */
    private String phone;
    /** 邮箱 */
    private String email;
    /** 状态: 1-正常, 0-禁用 */
    private Integer status;
    /** 积分 */
    private Integer points;
    /** 创建时间 */
    private Date createTime;
    /** 更新时间 */
    private Date updateTime;
}
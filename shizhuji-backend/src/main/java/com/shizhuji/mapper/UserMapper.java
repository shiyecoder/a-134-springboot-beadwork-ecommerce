package com.shizhuji.mapper;

import com.shizhuji.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 用户Mapper接口
 */
@Mapper
public interface UserMapper {

    /** 根据用户名查询用户 */
    User findByUsername(@Param("username") String username);

    /** 新增用户 */
    int insert(User user);

    /** 更新用户信息 */
    int updateById(User user);

    /** 根据ID查询用户 */
    User findById(@Param("id") Long id);

    /** 查询用户列表（支持关键词和状态筛选） */
    List<User> findAll(@Param("keyword") String keyword, @Param("status") Integer status);

    /** 统计用户总数 */
    int countAll();

    /** 按日期范围统计用户数 */
    int countByDateRange(@Param("startDate") String startDate, @Param("endDate") String endDate);
}
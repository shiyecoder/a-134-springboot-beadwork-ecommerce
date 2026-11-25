package com.shizhuji.mapper;

import com.shizhuji.entity.UserAddress;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 用户地址Mapper接口
 */
@Mapper
public interface AddressMapper {

    /** 查询用户的地址列表 */
    List<UserAddress> findByUserId(@Param("userId") Long userId);

    /** 根据ID查询地址 */
    UserAddress findById(@Param("id") Long id);

    /** 新增地址 */
    int insert(UserAddress address);

    /** 更新地址 */
    int updateById(UserAddress address);

    /** 删除地址 */
    int deleteById(@Param("id") Long id);

    /** 清除用户所有默认地址 */
    int clearDefault(@Param("userId") Long userId);
}
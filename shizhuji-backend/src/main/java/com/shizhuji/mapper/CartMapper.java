package com.shizhuji.mapper;

import com.shizhuji.entity.CartItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 购物车Mapper接口
 */
@Mapper
public interface CartMapper {

    /** 查询用户的购物车列表 */
    List<CartItem> findByUserId(@Param("userId") Long userId);

    /** 根据ID查询购物车项 */
    CartItem findById(@Param("id") Long id);

    /** 新增购物车项 */
    int insert(CartItem cartItem);

    /** 更新购物车项 */
    int updateById(CartItem cartItem);

    /** 删除购物车项 */
    int deleteById(@Param("id") Long id);

    /** 根据用户ID和商品ID删除购物车项 */
    int deleteByUserIdAndProductId(@Param("userId") Long userId, @Param("productId") Long productId);

    /** 根据用户ID和商品ID查询购物车项 */
    CartItem findByUserIdAndProductId(@Param("userId") Long userId, @Param("productId") Long productId);

    /** 批量更新用户购物车选中状态 */
    int updateSelectedByUserId(@Param("userId") Long userId, @Param("selected") Integer selected);
}
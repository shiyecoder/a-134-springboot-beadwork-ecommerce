package com.shizhuji.mapper;

import com.shizhuji.entity.UserFavorite;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 用户收藏Mapper接口
 */
@Mapper
public interface FavoriteMapper {

    /** 查询用户的收藏列表 */
    List<UserFavorite> findByUserId(@Param("userId") Long userId);

    /** 新增收藏 */
    int insert(UserFavorite favorite);

    /** 删除收藏 */
    int deleteById(@Param("id") Long id);

    /** 根据用户ID和商品ID删除收藏 */
    int deleteByUserIdAndProductId(@Param("userId") Long userId, @Param("productId") Long productId);

    /** 根据用户ID和商品ID查询收藏 */
    UserFavorite findByUserIdAndProductId(@Param("userId") Long userId, @Param("productId") Long productId);

    /** 统计商品被收藏数 */
    int countByProductId(@Param("productId") Long productId);
}
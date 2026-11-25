package com.shizhuji.mapper;

import com.shizhuji.entity.ProductReview;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 商品评价Mapper接口
 */
@Mapper
public interface ReviewMapper {

    /** 根据商品ID查询评价列表 */
    List<ProductReview> findByProductId(@Param("productId") Long productId);

    /** 查询所有评价（管理端，可按商品ID筛选） */
    List<ProductReview> findAll(@Param("productId") Long productId);

    /** 根据ID查询评价 */
    ProductReview findById(@Param("id") Long id);

    /** 新增评价 */
    int insert(ProductReview review);

    /** 删除评价 */
    int deleteById(@Param("id") Long id);

    /** 统计评价总数 */
    int countAll();

    /** 查询商品平均评分 */
    Double avgRatingByProductId(@Param("productId") Long productId);

    /** 统计用户在指定订单下的评价数 */
    int countByOrderIdAndUserId(@Param("orderId") Long orderId, @Param("userId") Long userId);
}
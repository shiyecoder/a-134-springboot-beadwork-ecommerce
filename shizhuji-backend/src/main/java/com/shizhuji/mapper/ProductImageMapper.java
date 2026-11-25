package com.shizhuji.mapper;

import com.shizhuji.entity.ProductImage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 商品图片Mapper接口
 */
@Mapper
public interface ProductImageMapper {

    /** 根据商品ID查询图片列表 */
    List<ProductImage> findByProductId(@Param("productId") Long productId);

    /** 新增商品图片 */
    int insert(ProductImage image);

    /** 根据商品ID删除所有图片 */
    int deleteByProductId(@Param("productId") Long productId);
}
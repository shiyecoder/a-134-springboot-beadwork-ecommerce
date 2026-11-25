package com.shizhuji.mapper;

import com.shizhuji.entity.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 商品Mapper接口
 */
@Mapper
public interface ProductMapper {

    /** 查询商品列表（支持多条件筛选和排序） */
    List<Product> findAll(@Param("keyword") String keyword,
                          @Param("categoryId") Long categoryId,
                          @Param("status") Integer status,
                          @Param("orderBy") String orderBy);

    /** 根据ID查询商品 */
    Product findById(@Param("id") Long id);

    /** 新增商品 */
    int insert(Product product);

    /** 更新商品 */
    int updateById(Product product);

    /** 删除商品 */
    int deleteById(@Param("id") Long id);

    /** 统计商品总数 */
    int countAll();

    /** 按分类统计商品数 */
    int countByCategoryId(@Param("categoryId") Long categoryId);

    /** 查询销量排行前N的商品 */
    List<Product> findTopSales(@Param("limit") Integer limit);
}
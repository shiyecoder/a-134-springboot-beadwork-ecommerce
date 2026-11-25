package com.shizhuji.mapper;

import com.shizhuji.entity.ProductCategory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 商品分类Mapper接口
 */
@Mapper
public interface CategoryMapper {

    /** 查询所有分类 */
    List<ProductCategory> findAll();

    /** 根据ID查询分类 */
    ProductCategory findById(@Param("id") Long id);

    /** 新增分类 */
    int insert(ProductCategory category);

    /** 更新分类 */
    int updateById(ProductCategory category);

    /** 删除分类 */
    int deleteById(@Param("id") Long id);
}
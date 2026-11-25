package com.shizhuji.service;

import com.shizhuji.entity.ProductCategory;
import com.shizhuji.mapper.CategoryMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 商品分类服务类
 */
@Service
public class CategoryService {

    @Autowired
    private CategoryMapper categoryMapper;

    /**
     * 查询所有分类
     */
    public List<ProductCategory> findAll() {
        return categoryMapper.findAll();
    }

    /**
     * 根据ID查询分类
     */
    public ProductCategory findById(Long id) {
        return categoryMapper.findById(id);
    }

    /**
     * 新增分类
     */
    public void add(ProductCategory category) {
        if (category.getStatus() == null) {
            category.setStatus(1);
        }
        if (category.getSortOrder() == null) {
            category.setSortOrder(0);
        }
        categoryMapper.insert(category);
    }

    /**
     * 更新分类
     */
    public void update(ProductCategory category) {
        categoryMapper.updateById(category);
    }

    /**
     * 删除分类
     */
    public void delete(Long id) {
        categoryMapper.deleteById(id);
    }
}
package com.shizhuji.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shizhuji.common.PageResult;
import com.shizhuji.entity.Product;
import com.shizhuji.entity.ProductImage;
import com.shizhuji.mapper.ProductImageMapper;
import com.shizhuji.mapper.ProductMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 商品服务类
 */
@Service
public class ProductService {

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private ProductImageMapper productImageMapper;

    /**
     * 分页查询商品列表
     */
    public PageResult<Product> findAll(Integer pageNum, Integer pageSize, String keyword,
                                       Long categoryId, Integer status, String orderBy) {
        PageHelper.startPage(pageNum, pageSize);
        List<Product> list = productMapper.findAll(keyword, categoryId, status, orderBy);
        PageInfo<Product> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getList(), pageInfo.getTotal(), pageInfo.getPageNum(), pageInfo.getPageSize());
    }

    /**
     * 查询商品详情（包含图片）
     */
    public Product getDetail(Long id) {
        Product product = productMapper.findById(id);
        if (product != null) {
            List<ProductImage> images = productImageMapper.findByProductId(id);
            product.setImages(images);
        }
        return product;
    }

    /**
     * 新增商品
     */
    @Transactional
    public void add(Product product) {
        if (product.getSales() == null) {
            product.setSales(0);
        }
        if (product.getStatus() == null) {
            product.setStatus(1);
        }
        productMapper.insert(product);
        // 保存商品图片
        if (product.getImages() != null && !product.getImages().isEmpty()) {
            for (ProductImage image : product.getImages()) {
                image.setProductId(product.getId());
                productImageMapper.insert(image);
            }
        }
    }

    /**
     * 更新商品
     */
    @Transactional
    public void update(Product product) {
        productMapper.updateById(product);
        // 更新图片：先删再插
        if (product.getImages() != null) {
            productImageMapper.deleteByProductId(product.getId());
            for (ProductImage image : product.getImages()) {
                image.setProductId(product.getId());
                productImageMapper.insert(image);
            }
        }
    }

    /**
     * 删除商品
     */
    @Transactional
    public void delete(Long id) {
        productMapper.deleteById(id);
        productImageMapper.deleteByProductId(id);
    }

    /**
     * 查询销量前N的商品
     */
    public List<Product> findTopSales(Integer limit) {
        return productMapper.findTopSales(limit);
    }
}
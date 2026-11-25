package com.shizhuji.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shizhuji.common.PageResult;
import com.shizhuji.entity.Product;
import com.shizhuji.entity.UserFavorite;
import com.shizhuji.mapper.FavoriteMapper;
import com.shizhuji.mapper.ProductMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 用户收藏服务类
 */
@Service
public class FavoriteService {

    @Autowired
    private FavoriteMapper favoriteMapper;

    @Autowired
    private ProductMapper productMapper;

    /**
     * 分页查询用户收藏列表（包含商品信息）
     */
    public PageResult<UserFavorite> findByUserId(Long userId, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<UserFavorite> list = favoriteMapper.findByUserId(userId);
        for (UserFavorite fav : list) {
            Product product = productMapper.findById(fav.getProductId());
            fav.setProduct(product);
        }
        PageInfo<UserFavorite> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getList(), pageInfo.getTotal(), pageInfo.getPageNum(), pageInfo.getPageSize());
    }

    /**
     * 添加收藏
     */
    public void add(Long userId, Long productId) {
        // 检查是否已收藏
        UserFavorite existing = favoriteMapper.findByUserIdAndProductId(userId, productId);
        if (existing != null) {
            throw new RuntimeException("该商品已收藏");
        }
        UserFavorite favorite = new UserFavorite();
        favorite.setUserId(userId);
        favorite.setProductId(productId);
        favoriteMapper.insert(favorite);
    }

    /**
     * 取消收藏
     */
    public void delete(Long id) {
        favoriteMapper.deleteById(id);
    }

    /**
     * 检查是否已收藏
     */
    public boolean check(Long userId, Long productId) {
        return favoriteMapper.findByUserIdAndProductId(userId, productId) != null;
    }
}
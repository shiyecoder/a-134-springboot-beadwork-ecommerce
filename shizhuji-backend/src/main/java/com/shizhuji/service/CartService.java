package com.shizhuji.service;

import com.shizhuji.entity.CartItem;
import com.shizhuji.entity.Product;
import com.shizhuji.mapper.CartMapper;
import com.shizhuji.mapper.ProductMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 购物车服务类
 */
@Service
public class CartService {

    @Autowired
    private CartMapper cartMapper;

    @Autowired
    private ProductMapper productMapper;

    /**
     * 查询用户购物车（包含商品信息）
     */
    public List<CartItem> findByUserId(Long userId) {
        List<CartItem> items = cartMapper.findByUserId(userId);
        for (CartItem item : items) {
            Product product = productMapper.findById(item.getProductId());
            item.setProduct(product);
        }
        return items;
    }

    /**
     * 添加商品到购物车
     * 如果已存在则增加数量
     */
    public void add(Long userId, Long productId, Integer quantity) {
        if (quantity == null || quantity <= 0) {
            quantity = 1;
        }
        // 检查是否已在购物车中
        CartItem existing = cartMapper.findByUserIdAndProductId(userId, productId);
        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + quantity);
            cartMapper.updateById(existing);
        } else {
            CartItem cartItem = new CartItem();
            cartItem.setUserId(userId);
            cartItem.setProductId(productId);
            cartItem.setQuantity(quantity);
            cartItem.setSelected(1);
            cartMapper.insert(cartItem);
        }
    }

    /**
     * 更新购物车项（数量/选中状态）
     */
    public void update(CartItem cartItem) {
        cartMapper.updateById(cartItem);
    }

    /**
     * 删除购物车项
     */
    public void delete(Long id) {
        cartMapper.deleteById(id);
    }

    /**
     * 全选
     */
    public void selectAll(Long userId) {
        cartMapper.updateSelectedByUserId(userId, 1);
    }

    /**
     * 全不选
     */
    public void unselectAll(Long userId) {
        cartMapper.updateSelectedByUserId(userId, 0);
    }
}
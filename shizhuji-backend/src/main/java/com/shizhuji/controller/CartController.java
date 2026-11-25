package com.shizhuji.controller;

import com.shizhuji.common.Result;
import com.shizhuji.entity.CartItem;
import com.shizhuji.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.util.List;

/**
 * 购物车控制器
 */
@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    /**
     * 查询当前用户的购物车
     */
    @GetMapping("/list")
    public Result<?> list(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        List<CartItem> items = cartService.findByUserId(userId);
        return Result.success(items);
    }

    /**
     * 添加商品到购物车
     */
    @PostMapping("/add")
    public Result<?> add(@RequestBody CartItem cartItem, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        cartService.add(userId, cartItem.getProductId(), cartItem.getQuantity());
        return Result.success();
    }

    /**
     * 更新购物车项（数量/选中状态）
     */
    @PutMapping("/update")
    public Result<?> update(@RequestBody CartItem cartItem) {
        cartService.update(cartItem);
        return Result.success();
    }

    /**
     * 删除购物车项
     */
    @DeleteMapping("/delete/{id}")
    public Result<?> delete(@PathVariable Long id) {
        cartService.delete(id);
        return Result.success();
    }

    /**
     * 全选
     */
    @PutMapping("/selectAll")
    public Result<?> selectAll(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        cartService.selectAll(userId);
        return Result.success();
    }

    /**
     * 全不选
     */
    @PutMapping("/unselectAll")
    public Result<?> unselectAll(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        cartService.unselectAll(userId);
        return Result.success();
    }
}
package com.shizhuji.controller;

import com.shizhuji.common.PageResult;
import com.shizhuji.common.Result;
import com.shizhuji.entity.UserFavorite;
import com.shizhuji.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;

/**
 * 用户收藏控制器
 */
@RestController
@RequestMapping("/api/favorite")
public class FavoriteController {

    @Autowired
    private FavoriteService favoriteService;

    /**
     * 查询当前用户的收藏列表
     */
    @GetMapping("/list")
    public Result<?> list(@RequestParam(defaultValue = "1") Integer pageNum,
                          @RequestParam(defaultValue = "10") Integer pageSize,
                          HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        PageResult<UserFavorite> result = favoriteService.findByUserId(userId, pageNum, pageSize);
        return Result.success(result);
    }

    /**
     * 添加收藏
     */
    @PostMapping("/add")
    public Result<?> add(@RequestBody UserFavorite favorite, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        try {
            favoriteService.add(userId, favorite.getProductId());
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 取消收藏
     */
    @DeleteMapping("/delete/{id}")
    public Result<?> delete(@PathVariable Long id) {
        favoriteService.delete(id);
        return Result.success();
    }

    /**
     * 检查是否已收藏
     */
    @GetMapping("/check/{productId}")
    public Result<?> check(@PathVariable Long productId, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        boolean isFavorite = favoriteService.check(userId, productId);
        return Result.success(isFavorite);
    }
}
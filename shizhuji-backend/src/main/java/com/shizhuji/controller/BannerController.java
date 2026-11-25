package com.shizhuji.controller;

import com.shizhuji.common.Result;
import com.shizhuji.entity.Banner;
import com.shizhuji.service.BannerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 轮播图控制器
 */
@RestController
@RequestMapping("/api/banner")
public class BannerController {

    @Autowired
    private BannerService bannerService;

    /**
     * 查询轮播图列表（前台展示启用的）
     */
    @GetMapping("/list")
    public Result<?> list() {
        List<Banner> banners = bannerService.findActive();
        return Result.success(banners);
    }

    /**
     * 新增轮播图
     */
    @PostMapping("/add")
    public Result<?> add(@RequestBody Banner banner) {
        bannerService.add(banner);
        return Result.success();
    }

    /**
     * 更新轮播图
     */
    @PutMapping("/update")
    public Result<?> update(@RequestBody Banner banner) {
        bannerService.update(banner);
        return Result.success();
    }

    /**
     * 删除轮播图
     */
    @DeleteMapping("/delete/{id}")
    public Result<?> delete(@PathVariable Long id) {
        bannerService.delete(id);
        return Result.success();
    }
}
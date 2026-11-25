package com.shizhuji.service;

import com.shizhuji.entity.Banner;
import com.shizhuji.mapper.BannerMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 轮播图服务类
 */
@Service
public class BannerService {

    @Autowired
    private BannerMapper bannerMapper;

    /**
     * 查询所有轮播图
     */
    public List<Banner> findAll() {
        return bannerMapper.findAll();
    }

    /**
     * 查询启用的轮播图（前台展示）
     */
    public List<Banner> findActive() {
        return bannerMapper.findActive();
    }

    /**
     * 根据ID查询
     */
    public Banner findById(Long id) {
        return bannerMapper.findById(id);
    }

    /**
     * 新增轮播图
     */
    public void add(Banner banner) {
        if (banner.getStatus() == null) {
            banner.setStatus(1);
        }
        if (banner.getSortOrder() == null) {
            banner.setSortOrder(0);
        }
        bannerMapper.insert(banner);
    }

    /**
     * 更新轮播图
     */
    public void update(Banner banner) {
        bannerMapper.updateById(banner);
    }

    /**
     * 删除轮播图
     */
    public void delete(Long id) {
        bannerMapper.deleteById(id);
    }
}
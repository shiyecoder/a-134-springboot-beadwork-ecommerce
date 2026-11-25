package com.shizhuji.mapper;

import com.shizhuji.entity.Banner;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 轮播图Mapper接口
 */
@Mapper
public interface BannerMapper {

    /** 查询所有轮播图 */
    List<Banner> findAll();

    /** 根据ID查询轮播图 */
    Banner findById(@Param("id") Long id);

    /** 新增轮播图 */
    int insert(Banner banner);

    /** 更新轮播图 */
    int updateById(Banner banner);

    /** 删除轮播图 */
    int deleteById(@Param("id") Long id);

    /** 查询启用的轮播图 */
    List<Banner> findActive();
}
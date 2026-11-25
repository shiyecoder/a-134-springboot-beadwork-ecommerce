package com.shizhuji.service;

import com.shizhuji.entity.UserAddress;
import com.shizhuji.mapper.AddressMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 用户地址服务类
 */
@Service
public class AddressService {

    @Autowired
    private AddressMapper addressMapper;

    /**
     * 查询用户地址列表
     */
    public List<UserAddress> findByUserId(Long userId) {
        return addressMapper.findByUserId(userId);
    }

    /**
     * 根据ID查询地址
     */
    public UserAddress findById(Long id) {
        return addressMapper.findById(id);
    }

    /**
     * 新增地址
     */
    @Transactional
    public void add(UserAddress address) {
        // 如果设置为默认地址，先清除其他默认
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            addressMapper.clearDefault(address.getUserId());
        }
        addressMapper.insert(address);
    }

    /**
     * 更新地址
     */
    @Transactional
    public void update(UserAddress address) {
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            addressMapper.clearDefault(address.getUserId());
        }
        addressMapper.updateById(address);
    }

    /**
     * 删除地址
     */
    public void delete(Long id) {
        addressMapper.deleteById(id);
    }

    /**
     * 设置默认地址
     */
    @Transactional
    public void setDefault(Long userId, Long addressId) {
        // 先清除所有默认
        addressMapper.clearDefault(userId);
        // 设置新默认
        UserAddress address = new UserAddress();
        address.setId(addressId);
        address.setIsDefault(1);
        addressMapper.updateById(address);
    }
}
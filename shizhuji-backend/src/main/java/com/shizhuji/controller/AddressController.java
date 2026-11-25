package com.shizhuji.controller;

import com.shizhuji.common.Result;
import com.shizhuji.entity.UserAddress;
import com.shizhuji.service.AddressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.util.List;

/**
 * 用户地址控制器
 */
@RestController
@RequestMapping("/api/address")
public class AddressController {

    @Autowired
    private AddressService addressService;

    /**
     * 查询当前用户的地址列表
     */
    @GetMapping("/list")
    public Result<?> list(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        List<UserAddress> addresses = addressService.findByUserId(userId);
        return Result.success(addresses);
    }

    /**
     * 新增地址
     */
    @PostMapping("/add")
    public Result<?> add(@RequestBody UserAddress address, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        address.setUserId(userId);
        addressService.add(address);
        return Result.success();
    }

    /**
     * 更新地址
     */
    @PutMapping("/update")
    public Result<?> update(@RequestBody UserAddress address, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        address.setUserId(userId);
        addressService.update(address);
        return Result.success();
    }

    /**
     * 删除地址
     */
    @DeleteMapping("/delete/{id}")
    public Result<?> delete(@PathVariable Long id) {
        addressService.delete(id);
        return Result.success();
    }

    /**
     * 设置默认地址
     */
    @PutMapping("/setDefault/{id}")
    public Result<?> setDefault(@PathVariable Long id, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        addressService.setDefault(userId, id);
        return Result.success();
    }
}
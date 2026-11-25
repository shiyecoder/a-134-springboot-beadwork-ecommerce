package com.shizhuji.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shizhuji.common.PageResult;
import com.shizhuji.entity.User;
import com.shizhuji.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 用户服务类
 */
@Service
public class UserService {

    @Autowired
    private UserMapper userMapper;

    /**
     * 用户登录
     * @param username 用户名
     * @param password 密码
     * @return 用户信息，失败返回null
     */
    public User login(String username, String password) {
        User user = userMapper.findByUsername(username);
        if (user == null) {
            return null;
        }
        // 明文密码比较（演示项目）
        if (!password.equals(user.getPassword())) {
            return null;
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            return null;
        }
        return user;
    }

    /**
     * 用户注册
     */
    public User register(User user) {
        // 检查用户名是否已存在
        User existing = userMapper.findByUsername(user.getUsername());
        if (existing != null) {
            throw new RuntimeException("用户名已存在");
        }
        // 设置默认值
        if (user.getRole() == null) {
            user.setRole("USER");
        }
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        if (user.getPoints() == null) {
            user.setPoints(0);
        }
        if (user.getNickname() == null || user.getNickname().isEmpty()) {
            user.setNickname(user.getUsername());
        }
        userMapper.insert(user);
        return user;
    }

    /**
     * 根据ID查询用户
     */
    public User findById(Long id) {
        return userMapper.findById(id);
    }

    /**
     * 更新用户信息
     */
    public void update(User user) {
        userMapper.updateById(user);
    }

    /**
     * 修改密码
     */
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (!oldPassword.equals(user.getPassword())) {
            throw new RuntimeException("原密码错误");
        }
        User updateUser = new User();
        updateUser.setId(userId);
        updateUser.setPassword(newPassword);
        userMapper.updateById(updateUser);
    }

    /**
     * 分页查询用户列表（管理端）
     */
    public PageResult<User> findAll(Integer pageNum, Integer pageSize, String keyword, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<User> list = userMapper.findAll(keyword, status);
        PageInfo<User> pageInfo = new PageInfo<>(list);
        // 隐藏密码
        for (User u : pageInfo.getList()) {
            u.setPassword(null);
        }
        return new PageResult<>(pageInfo.getList(), pageInfo.getTotal(), pageInfo.getPageNum(), pageInfo.getPageSize());
    }
}
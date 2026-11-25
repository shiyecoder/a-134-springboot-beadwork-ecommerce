package com.shizhuji.controller;

import com.shizhuji.common.PageResult;
import com.shizhuji.common.Result;
import com.shizhuji.entity.User;
import com.shizhuji.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.util.Map;

/**
 * 用户管理控制器（管理端）
 * 处理用户列表查询、状态更新等管理操作
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 查询用户列表（分页）
     * @param pageNum  当前页码，默认1
     * @param pageSize 每页条数，默认10
     * @param keyword  搜索关键词（用户名/昵称）
     * @param status   用户状态筛选
     */
    @GetMapping("/list")
    public Result<?> list(@RequestParam(defaultValue = "1") Integer pageNum,
                          @RequestParam(defaultValue = "10") Integer pageSize,
                          @RequestParam(required = false) String keyword,
                          @RequestParam(required = false) Integer status,
                          HttpSession session) {
        // 检查管理员权限
        String role = (String) session.getAttribute("userRole");
        if (!"ADMIN".equals(role)) {
            return Result.error("无权限操作");
        }
        PageResult<User> result = userService.findAll(pageNum, pageSize, keyword, status);
        return Result.success(result);
    }

    /**
     * 更新用户状态（启用/禁用）
     * @param params 包含 id 和 status 字段
     */
    @PutMapping("/status")
    public Result<?> updateStatus(@RequestBody Map<String, Object> params,
                                  HttpSession session) {
        // 检查管理员权限
        String role = (String) session.getAttribute("userRole");
        if (!"ADMIN".equals(role)) {
            return Result.error("无权限操作");
        }

        Object idObj = params.get("id");
        Object statusObj = params.get("status");
        if (idObj == null || statusObj == null) {
            return Result.error("参数不完整");
        }

        Long id = Long.valueOf(idObj.toString());
        Integer status = Integer.valueOf(statusObj.toString());

        // 不允许禁用管理员账户
        User user = userService.findById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        if ("ADMIN".equals(user.getRole())) {
            return Result.error("不能修改管理员状态");
        }

        User updateUser = new User();
        updateUser.setId(id);
        updateUser.setStatus(status);
        userService.update(updateUser);
        return Result.success("状态更新成功");
    }
}

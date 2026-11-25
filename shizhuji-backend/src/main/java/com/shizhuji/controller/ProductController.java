package com.shizhuji.controller;

import com.shizhuji.common.PageResult;
import com.shizhuji.common.Result;
import com.shizhuji.entity.Product;
import com.shizhuji.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;

/**
 * 商品控制器
 * 处理商品的增删改查
 */
@RestController
@RequestMapping("/api/product")
public class ProductController {

    @Autowired
    private ProductService productService;

    /**
     * 查询商品列表（分页）
     */
    @GetMapping("/list")
    public Result<?> list(@RequestParam(defaultValue = "1") Integer pageNum,
                          @RequestParam(defaultValue = "10") Integer pageSize,
                          @RequestParam(required = false) String keyword,
                          @RequestParam(required = false) Long categoryId,
                          @RequestParam(required = false) Integer status,
                          @RequestParam(required = false) String orderBy) {
        PageResult<Product> result = productService.findAll(pageNum, pageSize, keyword, categoryId, status, orderBy);
        return Result.success(result);
    }

    /**
     * 查询商品详情
     */
    @GetMapping("/detail/{id}")
    public Result<?> detail(@PathVariable Long id) {
        Product product = productService.getDetail(id);
        if (product == null) {
            return Result.error("商品不存在");
        }
        return Result.success(product);
    }

    /**
     * 新增商品（管理员）
     */
    @PostMapping("/add")
    public Result<?> add(@RequestBody Product product, HttpSession session) {
        String role = (String) session.getAttribute("userRole");
        if (!"ADMIN".equals(role)) {
            return Result.error("无权限操作");
        }
        productService.add(product);
        return Result.success();
    }

    /**
     * 更新商品（管理员）
     */
    @PutMapping("/update")
    public Result<?> update(@RequestBody Product product, HttpSession session) {
        String role = (String) session.getAttribute("userRole");
        if (!"ADMIN".equals(role)) {
            return Result.error("无权限操作");
        }
        productService.update(product);
        return Result.success();
    }

    /**
     * 删除商品（管理员）
     */
    @DeleteMapping("/delete/{id}")
    public Result<?> delete(@PathVariable Long id, HttpSession session) {
        String role = (String) session.getAttribute("userRole");
        if (!"ADMIN".equals(role)) {
            return Result.error("无权限操作");
        }
        productService.delete(id);
        return Result.success();
    }
}
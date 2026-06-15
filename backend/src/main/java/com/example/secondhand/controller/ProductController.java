package com.example.secondhand.controller;

import com.example.secondhand.dto.Result;
import com.example.secondhand.entity.Product;
import com.example.secondhand.service.ProductService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/product")
public class ProductController {

    @Autowired
    private ProductService productService;

    /**
     * 发布商品
     */
    @PostMapping("/publish")
    public Result<Product> publish(@RequestBody Product product, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        product.setUserId(userId);
        try {
            Product saved = productService.publish(product);
            return Result.success("发布成功", saved);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 商品详情
     */
    @GetMapping("/detail/{id}")
    public Result<Product> detail(@PathVariable Long id) {
        Product product = productService.getById(id);
        if (product == null) {
            return Result.error("商品不存在");
        }
        return Result.success(product);
    }

    /**
     * 商品列表（分页+搜索+分类筛选）
     */
    @GetMapping("/list")
    public Result<Map<String, Object>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "12") int size) {
        Map<String, Object> result = productService.getList(keyword, category, 1, page, size);
        return Result.success(result);
    }

    /**
     * 我的发布
     */
    @GetMapping("/my")
    public Result<List<Product>> myProducts(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        List<Product> list = productService.getMyProducts(userId);
        return Result.success(list);
    }

    /**
     * 删除商品
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        try {
            productService.delete(id, userId);
            return Result.success("删除成功", null);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
}

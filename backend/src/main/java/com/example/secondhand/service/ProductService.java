package com.example.secondhand.service;

import com.example.secondhand.entity.Product;
import com.example.secondhand.mapper.ProductMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ProductService {

    @Autowired
    private ProductMapper productMapper;

    /**
     * 发布商品
     */
    public Product publish(Product product) {
        productMapper.insert(product);
        return product;
    }

    /**
     * 获取商品详情
     */
    public Product getById(Long id) {
        return productMapper.findById(id);
    }

    /**
     * 商品列表（分页+搜索+分类筛选）
     */
    public Map<String, Object> getList(String keyword, String category, Integer status,
                                        int page, int size) {
        int offset = (page - 1) * size;
        List<Product> list = productMapper.findList(keyword, category, status, offset, size);
        int total = productMapper.count(keyword, category, status);

        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", total);
        result.put("page", page);
        result.put("size", size);
        result.put("totalPages", (int) Math.ceil((double) total / size));
        return result;
    }

    /**
     * 获取我的发布
     */
    public List<Product> getMyProducts(Long userId) {
        return productMapper.findByUserId(userId);
    }

    /**
     * 删除商品
     */
    public void delete(Long id, Long userId) {
        Product product = productMapper.findById(id);
        if (product == null) {
            throw new RuntimeException("商品不存在");
        }
        if (!product.getUserId().equals(userId)) {
            throw new RuntimeException("只能删除自己的商品");
        }
        productMapper.delete(id);
    }

    /**
     * 更新商品状态（售出/在售）
     */
    public void updateStatus(Long id, Integer status) {
        productMapper.updateStatus(id, status);
    }
}

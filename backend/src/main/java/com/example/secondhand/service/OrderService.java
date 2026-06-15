package com.example.secondhand.service;

import com.example.secondhand.entity.Order;
import com.example.secondhand.entity.Product;
import com.example.secondhand.mapper.OrderMapper;
import com.example.secondhand.mapper.ProductMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class OrderService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private ProductMapper productMapper;

    /**
     * 购买商品/创建订单
     * 事务操作：创建订单 + 更新商品状态为已售
     */
    @Transactional
    public Order createOrder(Long productId, Long buyerId) {
        Product product = productMapper.findById(productId);
        if (product == null) {
            throw new RuntimeException("商品不存在");
        }
        if (product.getStatus() == 0) {
            throw new RuntimeException("该商品已售出");
        }
        if (product.getUserId().equals(buyerId)) {
            throw new RuntimeException("不能购买自己的商品");
        }

        // 检查是否已有订单
        Order existing = orderMapper.findByProductId(productId);
        if (existing != null) {
            throw new RuntimeException("该商品已有订单");
        }

        Order order = new Order();
        order.setProductId(productId);
        order.setBuyerId(buyerId);
        order.setSellerId(product.getUserId());
        order.setStatus(1); // 待发货
        orderMapper.insert(order);

        // 更新商品状态为已售
        productMapper.updateStatus(productId, 0);

        return order;
    }

    /**
     * 获取我买到的订单
     */
    public List<Order> getMyBuyOrders(Long buyerId) {
        return orderMapper.findByBuyerId(buyerId);
    }

    /**
     * 获取我卖出的订单
     */
    public List<Order> getMySellOrders(Long sellerId) {
        return orderMapper.findBySellerId(sellerId);
    }

    /**
     * 更新订单状态（发货/完成/取消）
     */
    public void updateStatus(Long orderId, Integer status, Long userId) {
        Order order = orderMapper.findById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        // 权限检查：只有买家可以取消，只有卖家可以发货
        if (status == 0) { 
            if (!order.getBuyerId().equals(userId)) {
                throw new RuntimeException("只有买家可以取消订单");
            }
            // 恢复商品状态
            productMapper.updateStatus(order.getProductId(), 1);
        } else if (status == 2) { 
            if (!order.getSellerId().equals(userId)) {
                throw new RuntimeException("只有卖家可以发货");
            }
        } else if (status == 3) { 
            if (!order.getBuyerId().equals(userId)) {
                throw new RuntimeException("只有买家可以确认收货");
            }
        }

        orderMapper.updateStatus(orderId, status);
    }
}

package com.example.secondhand.controller;

import com.example.secondhand.dto.Result;
import com.example.secondhand.entity.Order;
import com.example.secondhand.service.OrderService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    /**
     * 购买商品/下单
     */
    @PostMapping("/create")
    public Result<Order> create(@RequestParam Long productId, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        try {
            Order order = orderService.createOrder(productId, userId);
            return Result.success("下单成功", order);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 我买到的订单
     */
    @GetMapping("/buy")
    public Result<List<Order>> myBuyOrders(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        List<Order> list = orderService.getMyBuyOrders(userId);
        return Result.success(list);
    }

    /**
     * 我卖出的订单
     */
    @GetMapping("/sell")
    public Result<List<Order>> mySellOrders(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        List<Order> list = orderService.getMySellOrders(userId);
        return Result.success(list);
    }

    /**
     * 更新订单状态
     * status: 0=取消, 2=发货, 3=确认完成
     */
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id,
                                      @RequestParam Integer status,
                                      HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        try {
            orderService.updateStatus(id, status, userId);
            String msg = switch (status) {
                case 0 -> "订单已取消";
                case 2 -> "已发货";
                case 3 -> "已确认收货";
                default -> "操作成功";
            };
            return Result.success(msg, null);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
}

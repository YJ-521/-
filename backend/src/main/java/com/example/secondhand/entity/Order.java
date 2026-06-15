package com.example.secondhand.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Order {
    private Long id;
    private Long productId;
    private Long buyerId;
    private Long sellerId;
    private Integer status;      
    private LocalDateTime createTime;
}

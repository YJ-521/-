package com.example.secondhand.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Product {
    private Long id;
    private String title;
    private String description;
    private BigDecimal price;
    private String category;
    private String images;       // 多张图片用逗号分隔
    private Integer status;      // 1=在售, 0=已售
    private Long userId;         // 卖家ID
    private LocalDateTime createTime;
}

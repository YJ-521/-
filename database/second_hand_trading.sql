-- 校园二手交易平台 - 数据库设计
-- 创建数据库
CREATE DATABASE IF NOT EXISTS second_hand_trading
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE second_hand_trading;
-- 1. 用户表 (user)
DROP TABLE IF EXISTS `order`;
DROP TABLE IF EXISTS `product`;
DROP TABLE IF EXISTS `user`;

CREATE TABLE `user` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT  COMMENT '用户ID',
  `username`    VARCHAR(50)  NOT NULL                 COMMENT '用户名',
  `password`    VARCHAR(200) NOT NULL                 COMMENT '密码（BCrypt加密）',
  `phone`       VARCHAR(20)  DEFAULT NULL             COMMENT '手机号',
  `avatar`      VARCHAR(500) DEFAULT NULL             COMMENT '头像URL',
  `role`        TINYINT      NOT NULL DEFAULT 0       COMMENT '角色: 0=普通用户, 1=管理员',
  `create_time` DATETIME     NOT NULL DEFAULT NOW()   COMMENT '注册时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';
-- 2. 商品表 (product)
CREATE TABLE `product` (
  `id`          BIGINT         NOT NULL AUTO_INCREMENT  COMMENT '商品ID',
  `title`       VARCHAR(100)   NOT NULL                 COMMENT '商品标题',
  `description` TEXT           DEFAULT NULL             COMMENT '商品描述',
  `price`       DECIMAL(10,2)  NOT NULL                 COMMENT '价格',
  `category`    VARCHAR(50)    DEFAULT NULL             COMMENT '分类（电子产品/书籍教材/生活用品/服饰鞋包/运动器材/其他）',
  `images`      VARCHAR(2000)  DEFAULT NULL             COMMENT '图片URL，多张用逗号分隔',
  `status`      TINYINT        NOT NULL DEFAULT 1       COMMENT '状态: 1=在售, 0=已售',
  `user_id`     BIGINT         NOT NULL                 COMMENT '卖家ID',
  `create_time` DATETIME       NOT NULL DEFAULT NOW()   COMMENT '发布时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_category` (`category`),
  KEY `idx_status` (`status`),
  KEY `idx_title` (`title`),
  CONSTRAINT `fk_product_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';
-- 3. 订单表 (order)
CREATE TABLE `order` (
  `id`          BIGINT    NOT NULL AUTO_INCREMENT  COMMENT '订单ID',
  `product_id`  BIGINT    NOT NULL                 COMMENT '商品ID',
  `buyer_id`    BIGINT    NOT NULL                 COMMENT '买家ID',
  `seller_id`   BIGINT    NOT NULL                 COMMENT '卖家ID',
  `status`      TINYINT   NOT NULL DEFAULT 1       COMMENT '状态: 0=已取消, 1=待发货, 2=已发货, 3=已完成',
  `create_time` DATETIME  NOT NULL DEFAULT NOW()   COMMENT '下单时间',
  PRIMARY KEY (`id`),
  KEY `idx_product_id` (`product_id`),
  KEY `idx_buyer_id` (`buyer_id`),
  KEY `idx_seller_id` (`seller_id`),
  CONSTRAINT `fk_order_product` FOREIGN KEY (`product_id`) REFERENCES `product` (`id`),
  CONSTRAINT `fk_order_buyer`   FOREIGN KEY (`buyer_id`)   REFERENCES `user` (`id`),
  CONSTRAINT `fk_order_seller`  FOREIGN KEY (`seller_id`)  REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';
-- 4. 插入测试数据
-- 测试用户（密码都是 123456，明文存储）
INSERT INTO `user` (`username`, `password`, `phone`) VALUES
('小橘子',       '123456', '13800000001'),
('图书馆常客',   '123456', '13800000002'),
('运动达人',     '123456', '13800000003'),
('数码控',       '123456', '13800000004'),
('test',         '123456', '13800000000');

INSERT INTO `product` (`title`, `description`, `price`, `category`, `images`, `status`, `user_id`) VALUES
('二手iPhone 14 256G 黑色',
 '用了一年左右，外观9成新，无拆无修，配件齐全，原装充电器数据线都在。因为换了新手机所以出掉。',
 3899.00, '电子产品',
 'https://img.alicdn.com/imgextra/i3/2201404230327/O1CN01rG0mFe1l1r8viRjk6_!!2201404230327.jpg',
 1, 1),

('高等数学第七版（上下册）',
 '大一用的高数教材，基本全新，只有几页做过笔记。同济大学出版，考研必备。',
 25.00, '书籍教材',
 'https://img.alicdn.com/imgextra/i1/1641325869/O1CN01jPfqFx1K1dhYr4K3S_!!1641325869.jpg',
 1, 2),

('八成新吉他 雅马哈F310',
 '学了一年就不学了，吉他保存很好，琴弦刚换过，送吉他包和调音器。适合初学者。',
 450.00, '生活用品',
 'https://img.alicdn.com/imgextra/i4/2617461827/O1CN01ZfH6fO1Hu7FqdBprK_!!2617461827.jpg',
 1, 3),

('机械键盘 Cherry MX红轴',
 '用了半年，手感很好，红轴声音不大室友不会投诉。RGB背光，87键紧凑布局，桌面空间友好。',
 180.00, '电子产品',
 'https://img.alicdn.com/imgextra/i3/2200723385177/O1CN01PlMNtA1rye3sz4WIG_!!2200723385177.jpg',
 1, 4),

('女生宿舍用小电风扇',
 '去年夏天买的，风力很大，静音效果好。因为要毕业了处理掉。',
 30.00, '生活用品',
 'https://img.alicdn.com/imgextra/i2/2200723385177/O1CN01TqFMiI1rye3d5Fb8s_!!2200723385177.jpg',
 1, 1),

('考研英语词汇红宝书',
 '全新未使用，买多了。正版书籍，附赠记忆规划表。',
 15.00, '书籍教材',
 'https://img.alicdn.com/imgextra/i3/1641325869/O1CN01nxQPiz1K1dhTQrWZ9_!!1641325869.jpg',
 1, 2),

('九成新篮球 斯伯丁',
 '买来就打过两次，基本全新。标准7号球，室内外通用。',
 80.00, '运动器材',
 'https://img.alicdn.com/imgextra/i1/2201404230327/O1CN01aBcDeF1l1r8tqRnTp_!!2201404230327.jpg',
 1, 3),

('冬季羽绒服 男款L码',
 '只穿了一个冬天，很保暖，因为长胖了穿不下。波司登正品。',
 120.00, '服饰鞋包',
 'https://img.alicdn.com/imgextra/i2/2617461827/O1CN01QnEoLb1Hu7Fl2VOFc_!!2617461827.jpg',
 1, 4);

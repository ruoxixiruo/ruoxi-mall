-- ============================================
-- 电商系统数据库初始化
-- ============================================
CREATE DATABASE IF NOT EXISTS shop_db DEFAULT CHARACTER SET utf8mb4;
USE shop_db;

-- ============================================
-- 用户表
-- ============================================
CREATE TABLE IF NOT EXISTS t_user (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY    COMMENT '用户ID',
  username    VARCHAR(50)  NOT NULL UNIQUE          COMMENT '用户名',
  password    VARCHAR(255) NOT NULL                 COMMENT '密码(BCrypt加密)',
  email       VARCHAR(100)                         COMMENT '邮箱',
  phone       VARCHAR(20)                          COMMENT '手机号',
  avatar      VARCHAR(255)                         COMMENT '头像URL',
  status      TINYINT DEFAULT 1                    COMMENT '状态: 1=正常, 0=禁用',
  role        TINYINT DEFAULT 0                     COMMENT '角色: 0=用户, 1=管理员',
  created_at  DATETIME DEFAULT CURRENT_TIMESTAMP   COMMENT '创建时间',
  updated_at  DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT='用户表';

-- ============================================
-- 收货地址表
-- ============================================
CREATE TABLE IF NOT EXISTS t_address (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY    COMMENT '地址ID',
  user_id     BIGINT NOT NULL                      COMMENT '用户ID',
  receiver    VARCHAR(50)  NOT NULL                COMMENT '收件人姓名',
  phone       VARCHAR(20)  NOT NULL                COMMENT '收件人电话',
  province    VARCHAR(50)                          COMMENT '省份',
  city        VARCHAR(50)                          COMMENT '城市',
  district    VARCHAR(50)                          COMMENT '区/县',
  detail      VARCHAR(255)                         COMMENT '详细地址',
  is_default  TINYINT DEFAULT 0                    COMMENT '是否默认: 1=是, 0=否',
  created_at  DATETIME DEFAULT CURRENT_TIMESTAMP   COMMENT '创建时间',
  updated_at  DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT='收货地址表';

-- ============================================
-- 商品分类表
-- ============================================
CREATE TABLE IF NOT EXISTS t_category (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY    COMMENT '分类ID',
  parent_id   BIGINT DEFAULT 0                     COMMENT '父分类ID, 0=一级分类',
  name        VARCHAR(50) NOT NULL                 COMMENT '分类名称',
  sort_order  INT DEFAULT 0                        COMMENT '排序序号',
  created_at  DATETIME DEFAULT CURRENT_TIMESTAMP   COMMENT '创建时间',
  updated_at  DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT='商品分类表';

-- ============================================
-- 商品表
-- ============================================
CREATE TABLE IF NOT EXISTS t_product (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY    COMMENT '商品ID',
  category_id BIGINT NOT NULL                      COMMENT '所属分类ID',
  name        VARCHAR(200) NOT NULL                COMMENT '商品标题',
  description TEXT                                  COMMENT '商品简述',
  detail_html MEDIUMTEXT                            COMMENT '详情页富文本HTML',
  spec_names  VARCHAR(200)                         COMMENT '规格属性名称(逗号分隔,如: 尺寸,颜色)',
  price       DECIMAL(10,2) NOT NULL DEFAULT 0     COMMENT '默认价格',
  stock       INT DEFAULT 0                        COMMENT '默认库存',
  image_url   VARCHAR(500)                         COMMENT '封面图URL',
  status      TINYINT DEFAULT 1                    COMMENT '状态: 1=上架, 0=下架',
  created_at  DATETIME DEFAULT CURRENT_TIMESTAMP   COMMENT '创建时间',
  updated_at  DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT='商品表';

-- ============================================
-- 商品图片表
-- ============================================
CREATE TABLE IF NOT EXISTS t_product_image (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY    COMMENT '图片ID',
  product_id  BIGINT NOT NULL                      COMMENT '商品ID',
  image_url   VARCHAR(500) NOT NULL                COMMENT '图片URL',
  is_main     TINYINT DEFAULT 0                    COMMENT '是否主图: 1=是, 0=否',
  sort_order  INT DEFAULT 0                        COMMENT '排序序号',
  created_at  DATETIME DEFAULT CURRENT_TIMESTAMP   COMMENT '创建时间',
  updated_at  DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT='商品图片表';

-- ============================================
-- 商品规格 SKU 表
-- ============================================
CREATE TABLE IF NOT EXISTS t_product_sku (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY    COMMENT 'SKU ID',
  product_id  BIGINT NOT NULL                      COMMENT '商品ID',
  name        VARCHAR(100) NOT NULL                COMMENT '规格名称(如:红色/L)',
  price       DECIMAL(10,2) NOT NULL               COMMENT 'SKU价格',
  stock       INT DEFAULT 0                        COMMENT 'SKU库存',
  sku_code    VARCHAR(100)                         COMMENT 'SKU编码',
  image_url   VARCHAR(500)                         COMMENT 'SKU图片URL',
  status      TINYINT DEFAULT 1                    COMMENT '状态: 1=上架, 0=下架',
  created_at  DATETIME DEFAULT CURRENT_TIMESTAMP   COMMENT '创建时间',
  updated_at  DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT='商品规格SKU表';

-- ============================================
-- 购物车表
-- ============================================
CREATE TABLE IF NOT EXISTS t_cart_item (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY    COMMENT '购物车项ID',
  user_id     BIGINT NOT NULL                      COMMENT '用户ID',
  product_id  BIGINT NOT NULL                      COMMENT '商品ID',
  sku_id      BIGINT                               COMMENT 'SKU ID',
  quantity    INT NOT NULL DEFAULT 1               COMMENT '数量',
  selected    TINYINT DEFAULT 1                    COMMENT '是否选中: 1=是, 0=否',
  created_at  DATETIME DEFAULT CURRENT_TIMESTAMP   COMMENT '创建时间',
  updated_at  DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  UNIQUE KEY uk_user_product_sku (user_id, product_id, sku_id)
) COMMENT='购物车表';

-- ============================================
-- 订单表
-- ============================================
CREATE TABLE IF NOT EXISTS t_order (
  id              BIGINT AUTO_INCREMENT PRIMARY KEY    COMMENT '订单ID',
  order_no        VARCHAR(32) NOT NULL UNIQUE          COMMENT '订单编号',
  user_id         BIGINT NOT NULL                      COMMENT '用户ID',
  total_price     DECIMAL(10,2) NOT NULL               COMMENT '订单总金额',
  discount_amount DECIMAL(10,2) DEFAULT 0              COMMENT '优惠金额',
  pay_amount      DECIMAL(10,2) NOT NULL               COMMENT '实付金额',
  user_coupon_id  BIGINT                               COMMENT '使用的用户优惠券ID',
  status          TINYINT DEFAULT 0                    COMMENT '状态: 0=待支付,1=已支付,2=已发货,3=已完成,4=已取消',
  receiver        VARCHAR(50)                          COMMENT '收件人姓名',
  phone           VARCHAR(20)                          COMMENT '收件人电话',
  address         VARCHAR(255)                         COMMENT '收件地址',
  created_at      DATETIME DEFAULT CURRENT_TIMESTAMP   COMMENT '创建时间',
  updated_at      DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT='订单表';

-- ============================================
-- 订单明细表
-- ============================================
CREATE TABLE IF NOT EXISTS t_order_item (
  id           BIGINT AUTO_INCREMENT PRIMARY KEY   COMMENT '明细ID',
  order_id     BIGINT NOT NULL                     COMMENT '订单ID',
  product_id   BIGINT NOT NULL                     COMMENT '商品ID',
  sku_id       BIGINT                               COMMENT 'SKU ID',
  product_name VARCHAR(200)                        COMMENT '商品名称(快照)',
  price        DECIMAL(10,2)                       COMMENT '购买单价',
  quantity     INT                                 COMMENT '购买数量',
  created_at   DATETIME DEFAULT CURRENT_TIMESTAMP   COMMENT '创建时间',
  updated_at   DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT='订单明细表';

-- ============================================
-- 支付记录表
-- ============================================
CREATE TABLE IF NOT EXISTS t_payment (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY    COMMENT '支付记录ID',
  order_id    BIGINT NOT NULL UNIQUE               COMMENT '订单ID',
  amount      DECIMAL(10,2) NOT NULL               COMMENT '支付金额',
  pay_method  VARCHAR(20) DEFAULT 'ONLINE'         COMMENT '支付方式',
  pay_time    DATETIME                             COMMENT '支付时间',
  created_at  DATETIME DEFAULT CURRENT_TIMESTAMP   COMMENT '创建时间',
  updated_at  DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT='支付记录表';

-- ============================================
-- 优惠券表
-- ============================================
CREATE TABLE IF NOT EXISTS t_coupon (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY    COMMENT '优惠券ID',
  name        VARCHAR(100) NOT NULL                COMMENT '优惠券名称',
  type        TINYINT NOT NULL                     COMMENT '类型: 1=满减, 2=折扣',
  value       DECIMAL(10,2) NOT NULL               COMMENT '优惠值(满减金额或折扣率)',
  min_amount  DECIMAL(10,2) DEFAULT 0              COMMENT '最低消费金额',
  start_time  DATETIME NOT NULL                    COMMENT '开始时间',
  end_time    DATETIME NOT NULL                    COMMENT '结束时间',
  total_qty   INT DEFAULT 0                        COMMENT '发放总量',
  used_qty    INT DEFAULT 0                        COMMENT '已领取数量',
  status      TINYINT DEFAULT 1                    COMMENT '状态: 1=启用, 0=禁用',
  created_at  DATETIME DEFAULT CURRENT_TIMESTAMP   COMMENT '创建时间',
  updated_at  DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT='优惠券表';

-- ============================================
-- 用户优惠券表
-- ============================================
CREATE TABLE IF NOT EXISTS t_user_coupon (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY    COMMENT 'ID',
  user_id     BIGINT NOT NULL                      COMMENT '用户ID',
  coupon_id   BIGINT NOT NULL                      COMMENT '优惠券ID',
  status      TINYINT DEFAULT 0                    COMMENT '状态: 0=未使用, 1=已使用, 2=已过期',
  order_id    BIGINT                               COMMENT '使用的订单ID',
  used_time   DATETIME                             COMMENT '使用时间',
  created_at  DATETIME DEFAULT CURRENT_TIMESTAMP   COMMENT '领取时间',
  updated_at  DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT='用户优惠券表';

-- ============================================
-- 商品评价表
-- ============================================
CREATE TABLE IF NOT EXISTS t_product_review (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY    COMMENT '评价ID',
  product_id  BIGINT NOT NULL                      COMMENT '商品ID',
  user_id     BIGINT NOT NULL                      COMMENT '用户ID',
  parent_id   BIGINT DEFAULT NULL                  COMMENT '父评价ID(null=主评价)',
  content     VARCHAR(500) NOT NULL                COMMENT '评价内容',
  rating      TINYINT DEFAULT 5                    COMMENT '评分(1-5)',
  likes_count INT DEFAULT 0                        COMMENT '点赞数',
  created_at  DATETIME DEFAULT CURRENT_TIMESTAMP   COMMENT '创建时间',
  updated_at  DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT='商品评价表';

-- ============================================
-- 评价点赞表
-- ============================================
CREATE TABLE IF NOT EXISTS t_review_like (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY    COMMENT 'ID',
  review_id   BIGINT NOT NULL                      COMMENT '评价ID',
  user_id     BIGINT NOT NULL                      COMMENT '用户ID',
  created_at  DATETIME DEFAULT CURRENT_TIMESTAMP   COMMENT '创建时间',
  UNIQUE KEY uk_review_user (review_id, user_id)
) COMMENT='评价点赞表';

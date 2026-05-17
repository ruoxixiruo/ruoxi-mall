# Ruoxi API — B2C 电商后端系统

基于 **Java 17 + Spring Boot 3 + MyBatis-Plus** 的电商后端 API 系统。

## 技术栈

| 层级 | 技术 | 版本 |
|------|------|------|
| 框架 | Spring Boot | 3.2.0 |
| ORM | MyBatis-Plus | 3.5.5 |
| 对象转换 | MapStruct | 1.5.5 |
| 数据库 | MySQL | 8.0 |
| 认证 | JWT + Spring Security | jjwt 0.12 |
| API 文档 | SpringDoc (Swagger) | 2.3.0 |
| 注册/配置 | Nacos | 2.3+ |
| 对象存储 | MinIO | 8.5.7 |
| 构建 | Maven | 3.x |

## 项目结构

```
ruoxi-api/
├── pom.xml
├── README.md
├── CLAUDE.md                              # 编码规范
└── src/
    ├── main/
    │   ├── java/com/ruoximall/
    │   │   ├── ShopApplication.java        # 启动类
    │   │   ├── common/                     # 公共模块
    │   │   │   ├── Result.java            # 统一响应体
    │   │   │   ├── PageResult.java        # 分页响应
    │   │   │   ├── BaseEntity.java        # 基础实体
    │   │   │   ├── DataInitializer.java   # 初始化数据
    │   │   │   ├── controller/
    │   │   │   │   ├── FileController.java       # 文件上传（管理员）
    │   │   │   │   └── FileViewController.java   # 图片查看代理
    │   │   │   ├── service/
    │   │   │   │   ├── FileService.java
    │   │   │   │   └── impl/FileServiceImpl.java # MinIO 上传/删除
    │   │   │   ├── exception/
    │   │   │   │   ├── BusinessException.java
    │   │   │   │   └── GlobalExceptionHandler.java
    │   │   │   └── config/
    │   │   │       ├── MybatisPlusConfig.java
    │   │   │       ├── MinioConfig.java          # MinIO 客户端
    │   │   │       ├── SecurityConfig.java
    │   │   │       ├── SwaggerConfig.java
    │   │   │       └── WebMvcConfig.java
    │   │   ├── security/                  # 安全模块
    │   │   │   ├── JwtUtil.java
    │   │   │   ├── JwtAuthFilter.java
    │   │   │   └── UserContext.java
    │   │   └── module/                    # 业务模块
    │   │       ├── user/                  # 用户（注册/登录/信息）+ admin（用户管理）
    │   │       │   ├── admin/AdminUserController.java
    │   │       │   ├── converter/UserConverter.java
    │   │       ├── product/               # 商品 + admin（商品管理）+ 推荐
    │   │       │   ├── admin/AdminProductController.java
    │   │       │   ├── admin/AdminCategoryController.java
    │   │       │   ├── converter/ProductConverter.java
    │   │       │   ├── recommend/RecommendService.java
    │   │       ├── cart/                  # 购物车（SKU规格价格）
    │   │       │   ├── converter/CartConverter.java
    │   │       ├── order/                 # 订单（创建/查询/取消/状态筛选）
    │   │       │   ├── converter/OrderConverter.java
    │   │       ├── coupon/               # 优惠券（领取/查询）+ admin（优惠券管理）
    │   │       │   ├── admin/AdminCouponController.java
    │   │       └── payment/              # 支付（模拟）
    │   └── resources/
    │       ├── application.yml
    │       ├── application-dev.yml
    │       ├── bootstrap.yml               # Nacos 引导配置
    │       └── init.sql                   # 数据库初始化
    └── test/java/com/ruoximall/
```

## API 接口

| 模块 | 方法 | 路径 | 认证 |
|------|------|------|:--:|
| 用户 | POST | `/api/user/register` | 否 |
| 用户 | POST | `/api/user/login` | 否 |
| 用户 | GET | `/api/user/profile` | 是 |
| 地址 | GET | `/api/address` | 是 |
| 地址 | POST | `/api/address` | 是 |
| 地址 | PUT | `/api/address/{id}` | 是 |
| 地址 | DELETE | `/api/address/{id}` | 是 |
| 地址 | PUT | `/api/address/{id}/default` | 是 |
| 商品 | GET | `/api/product` | 否 |
| 商品 | GET | `/api/product/{id}` | 否 |
| 商品 | GET | `/api/product/recommend` | 是 |
| 商品 | GET | `/api/product/recommend/hot` | 否 |
| 商品 | GET | `/api/product/{id}/recommend` | 否 |
| 购物车 | POST | `/api/cart?productId=&skuId=&quantity=` | 是 |
| 购物车 | GET | `/api/cart` | 是 |
| 购物车 | PUT | `/api/cart/{id}?quantity=` | 是 |
| 购物车 | DELETE | `/api/cart/{id}` | 是 |
| 订单 | POST | `/api/order?userCouponId=` | 是 |
| 订单 | GET | `/api/order?status=0` | 是 |
| 订单 | GET | `/api/order/{id}` | 是 |
| 订单 | PUT | `/api/order/{id}/cancel` | 是 |
| 支付 | POST | `/api/payment/pay/{orderId}` | 是 |
| 优惠券 | POST | `/api/coupon/{id}/receive` | 是 |
| 优惠券 | GET | `/api/coupon` | 是 |
| 优惠券 | GET | `/api/coupon/available?amount=` | 是 |
| 文件 | POST | `/api/admin/file/upload/image` | 管理员 |
| 文件 | POST | `/api/admin/file/upload/images` | 管理员 |
| 文件 | GET | `/api/file/{subDir}/{fileName}` | 否 |
| 收藏 | POST | `/api/favorite/{productId}` | 是 |
| 收藏 | GET | `/api/favorite` | 是 |
| 收藏 | DELETE | `/api/favorite/{productId}` | 是 |
| 评价 | GET | `/api/review/product/{productId}` | 否 |
| 评价 | POST | `/api/review` | 是 |
| 评价 | POST | `/api/review/product/{id}/append` | 是 |
| 评价 | POST | `/api/review/{id}/like` | 是 |
| 评价 | POST | `/api/review/{id}/reply` | 管理员 |
| 订单 | PUT | `/api/order/{id}/pay` | 是 |
| 订单 | PUT | `/api/order/{id}/ship` | 管理员 |
| 订单 | PUT | `/api/order/{id}/complete` | 是 |
| 订单 | DELETE | `/api/order/{id}` | 是 |
| 管理 | POST | `/api/admin/product` | 管理员 |
| 管理 | PUT | `/api/admin/product/{id}` | 管理员 |
| 管理 | DELETE | `/api/admin/product/{id}` | 管理员 |
| 管理 | GET | `/api/admin/coupon` | 管理员 |
| 管理 | POST | `/api/admin/coupon` | 管理员 |
| 管理 | PUT | `/api/admin/coupon/{id}` | 管理员 |
| 管理 | GET | `/api/admin/user` | 管理员 |
| 管理 | POST | `/api/admin/user` | 管理员 |
| 管理 | PUT | `/api/admin/user/{id}/status` | 管理员 |
| 管理 | PUT | `/api/admin/user/{id}/password` | 管理员 |

> 默认管理员: `admin / 123456`，启动后自动创建
> Swagger UI: `http://localhost:8080/api/swagger-ui.html`

## 快速开始

### 1. 环境要求

- JDK 17+
- MySQL 8.0+
- Maven 3.x
- Nacos 2.3+（服务注册与配置中心）
- MinIO（对象存储，也可不启动，使用环境变量指向已有实例）

### 2. 初始化数据库

```bash
mysql -u root -p < src/main/resources/init.sql
```

### 3. 修改配置

编辑 `src/main/resources/application-dev.yml`，修改数据库连接：

```yaml
spring:
  datasource:
    url: jdbc:mysql://<你的数据库IP>:3306/shop_db?...
    username: root
    password: 你的密码
  cloud:
    nacos:
      discovery:
        server-addr: <Nacos地址>:8848
      config:
        server-addr: <Nacos地址>:8848

minio:
  endpoint: http://<MinIO地址>:9000
  access-key: <你的MinIO accessKey>
  secret-key: <你的MinIO secretKey>
  bucket: ruoxi-api
```

### 4. 启动

```bash
# 指定环境变量
export NACOS_SERVER=127.0.0.1:8848
export JWT_SECRET=生产环境密钥
mvn spring-boot:run
```

### 5. 测试

```bash
# 注册
curl -X POST http://localhost:8080/api/user/register \
  -H "Content-Type: application/json" \
  -d '{"username":"test","password":"123456","email":"test@example.com"}'

# 登录（获取 token）
curl -X POST http://localhost:8080/api/user/login \
  -H "Content-Type: application/json" \
  -d '{"username":"test","password":"123456"}'

# 带 token 访问需要认证的接口
curl http://localhost:8080/api/user/profile \
  -H "Authorization: Bearer <token>"
```

## 配置管理

项目使用 **Nacos** 作为配置中心，配置优先级：

```
环境变量 > Nacos配置中心 > application-{profile}.yml > application.yml > bootstrap.yml
```

- `bootstrap.yml` — Nacos 连接信息，应用启动时最先加载
- `application.yml` — `spring.application.name: ruoxi-api`，profile 激活
- `application-dev.yml` — 本地开发默认值，每个敏感参数均使用 `${ENV_VAR:默认值}` 格式
- Nacos 配置中心 — Data ID 格式为 `ruoxi-api-dev.yaml`（`服务名-profile.后缀`）

## 统一响应格式

```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

## 数据库表

| 表名 | 说明 |
|------|------|
| `t_user` | 用户表 |
| `t_address` | 收货地址 |
| `t_category` | 商品分类 |
| `t_product` | 商品 |
| `t_product_image` | 商品图片 |
| `t_product_sku` | 商品规格 SKU |
| `t_cart_item` | 购物车 |
| `t_order` | 订单 |
| `t_order_item` | 订单明细 |
| `t_payment` | 支付记录 |
| `t_coupon` | 优惠券模板 |
| `t_user_coupon` | 用户优惠券 |
| `t_product_review` | 商品评价 |
| `t_review_like` | 评价点赞 |
| `t_user_favorite` | 用户收藏 |

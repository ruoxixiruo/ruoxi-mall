# Ruoxi Mall

B2C 电商系统，包含后端 API 与前端 Web 应用。

## 项目结构

```
ruoxi-mall/
├── ruoxi-api/          # 后端 — Spring Boot 3 + MyBatis-Plus
├── ruoxi-web/          # 前端 — Vue 3 + TypeScript + Vite
└── README.md
```

## 技术栈

| 端 | 技术 |
|----|------|
| 后端 | Java 17 · Spring Boot 3.2 · MyBatis-Plus 3.5 · MySQL 8.0 · Spring Security · JWT · Nacos · MinIO · MapStruct · SpringDoc |
| 前端 | Vue 3 · TypeScript · Vite 5 · Pinia · Vue Router 4 · Axios · CSS Variables |

## 功能模块

- **用户** — 注册、登录、个人信息管理
- **商品** — 商品列表、详情、分类、SKU 规格、推荐（协同过滤）
- **购物车** — 添加、修改、删除、全选结算
- **订单** — 创建订单、状态流转（待付款→待发货→待收货→已完成）、取消
- **支付** — 模拟支付
- **优惠券** — 领取、使用、管理
- **收藏** — 商品收藏
- **评价** — 商品评价、追加评价、点赞、商家回复
- **文件** — MinIO 图片上传/查看
- **后台管理** — 商品管理、分类管理、用户管理、优惠券管理、订单管理

## 快速开始

### 环境要求

- JDK 17+ · MySQL 8.0+ · Maven 3.x · Nacos 2.3+ · MinIO · Node.js 18+

### 1. 启动后端

```bash
cd ruoxi-api

# 初始化数据库
mysql -u root -p < src/main/resources/init.sql

# 修改 application-dev.yml 中的数据库、Nacos、MinIO 连接信息

# 启动
export NACOS_SERVER=127.0.0.1:8848
mvn spring-boot:run
```

后端默认运行在 `http://localhost:8080`，Swagger UI 在 `http://localhost:8080/api/swagger-ui.html`。

> 默认管理员账号: `admin / 123456`

### 2. 启动前端

```bash
cd ruoxi-web
npm install
npm run dev
```

前端开发服务器运行在 `http://localhost:5173`，API 请求自动代理到后端。

## 配置管理

后端使用 Nacos 作为配置中心与注册中心，配置优先级：

```
环境变量 > Nacos 配置中心 > application-{profile}.yml > application.yml > bootstrap.yml
```

每个敏感参数均使用 `${ENV_VAR:默认值}` 格式，支持通过环境变量覆盖。

## 统一响应格式

```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

## 各模块详情

- [ruoxi-api 后端文档](ruoxi-api/README.md)
- [ruoxi-web 前端文档](ruoxi-web/README.md)

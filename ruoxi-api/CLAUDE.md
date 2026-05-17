# CLAUDE.md — ruoxi-api 开发规范

## 项目信息

- **技术栈**: Java 17 + Spring Boot 3.2 + MyBatis-Plus 3.5 + MySQL 8.0 + MapStruct 1.5
- **构建**: Maven
- **包名**: `com.ruoximall`

---

## 命名规范

| 类别 | 规范 | 示例 |
|------|------|------|
| 类名 | PascalCase | `UserServiceImpl` |
| 方法/变量 | camelCase | `getUserById` |
| 常量 | UPPER_SNAKE | `DEFAULT_PASSWORD` |
| 包名 | 全小写 | `com.ruoximall.module.user.controller` |
| 表名 | `t_` 前缀 + snake_case | `t_user`, `t_cart_item` |
| 表字段 | snake_case（自动映射 camelCase） | `created_at` → `createdAt` |

---

## 分层职责

```
Controller  → 接收请求、参数校验、调用 Service、返回 Result
Service     → 业务逻辑、事务管理、跨模块调用
Mapper      → 数据访问，继承 BaseMapper<T>
Converter   → Entity ↔ VO 转换，MapStruct 接口
```

**核心约束**:
- Controller 不写业务逻辑，不直接调 Mapper
- Service 必须有接口 + 实现类
- 写操作必须加 `@Transactional(rollbackFor = Exception.class)`
- 依赖注入统一用 `@RequiredArgsConstructor` + `private final`

---

## 实体规范

- 放在 `entity/` 包，继承 `BaseEntity`（自动填充 `createdAt` / `updatedAt`）
- `@TableName` 指定表名，`@TableId(type = IdType.AUTO)` 主键自增
- 密码字段不在实体层隐藏（VO 层排除即可，登录需要校验）

---

## DTO / VO 规范

- **DTO** 放 `dto/` 包，以 `Request` 结尾，加 `@Valid` 校验
- **VO** 放 `dto/` 包，以 `VO` 结尾，不暴露敏感字段
- 请求参数校验用 `jakarta.validation.constraints`

---

## 字段注释规范（必须遵守）

### Java 代码（Entity / DTO / VO）

所有类及字段**必须**使用 `@Schema` 注解说明：

```java
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "商品")
public class Product extends BaseEntity {

    @Schema(description = "商品ID")
    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "商品名称")
    private String name;

    @Schema(description = "状态: 1=上架, 0=下架")
    private Integer status;
}
```

- Entity、DTO、VO 类加 `@Schema(description = "...")`
- 每个字段加 `@Schema(description = "...")`
- 枚举值字段要标注含义（如 `1=上架, 0=下架`）

### SQL 表结构

所有表和字段**必须**加 `COMMENT`：

```sql
CREATE TABLE t_product (
  id     BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '商品ID',
  name   VARCHAR(200) NOT NULL                COMMENT '商品名称',
  status TINYINT DEFAULT 1                    COMMENT '状态: 1=上架, 0=下架'
) COMMENT='商品表';
```

### Controller 接口

每个接口和方法参数加 `@Tag`、`@Operation`、`@Parameter` 注解。

---

## MapStruct Converter 规范

```java
@Mapper
public interface UserConverter {
    UserConverter INSTANCE = Mappers.getMapper(UserConverter.class);
    UserVO toVO(User user);
}
```

- 放在 `converter/` 包，`Mappers.getMapper()` 单例
- 非直接映射字段（关联名称、计算值）在 Service 中手动 set
- 多源映射用 `@Mapping(target, source)`

---

## 统一响应与异常

```java
Result<T> { int code; String message; T data; }
// 成功: Result.success(data)
// 失败: Result.error(code, message)

// 业务异常
throw new BusinessException(400, "用户名已存在");

// 全局异常处理自动拦截 BusinessException、MethodArgumentNotValidException
```

---

## 安全规范

- JWT 认证，`/api/user/register` 和 `/api/user/login` 免认证，商品查询免认证
- 认证接口通过 `UserContext.getCurrentUserId()` 获取当前用户
- 用户只能操作自己的购物车、订单
- 密码 BCrypt 加密，密钥/密码用环境变量，禁止硬编码
- CORS 白名单仅开放 `/api/**`

---

## 禁止事项

- ❌ Controller 写业务逻辑
- ❌ 硬编码密码、密钥、token
- ❌ 拼 SQL 字符串
- ❌ 直接返回 Entity（必须转 VO）
- ❌ 跨模块直接调 Mapper
- ❌ 写操作不加 `@Transactional`
- ❌ 方法参数用 `Map<String, Object>`
- ❌ 字段不加 `@Schema` 或 `COMMENT`

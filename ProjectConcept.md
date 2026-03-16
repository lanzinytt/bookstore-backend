# 网店管理系统 - 系统设计

## 1. 系统架构

```
┌─────────────────┐
│   Web前端       │ (React/Vue)
└────────┬────────┘
         │ HTTP/REST
┌────────▼────────────────────┐
│   Spring Boot后端服务       │
│  ├─ Controller层           │
│  ├─ Service业务层           │
│  ├─ Repository数据访问层    │
│  └─ Mapper数据映射层        │
└────────┬────────────────────┘
         │ JDBC
┌────────▼────────────────────┐
│   MySQL/SQL Server          │
└─────────────────────────────┘
```

## 2. 核心模块划分

### 2.1 商品管理模块 (Product)
- **图书表** (Book)
  - book_id, title, author, category_id, publisher_id, price, stock, description, create_time
  
- **图书分类表** (Category)
  - category_id, name, description
  
- **出版商表** (Publisher)
  - publisher_id, name, address, phone, email

### 2.2 客户管理模块 (Customer)
- **客户表** (Customer)
  - customer_id, name, email, phone, address, register_time
  
- **客户账户表** (Account)
  - account_id, customer_id, username, password_hash, status

### 2.3 订单管理模块 (Order)
- **订单表** (Order)
  - order_id, customer_id, order_date, total_amount, status
  
- **订单详情表** (OrderDetail)
  - order_detail_id, order_id, book_id, quantity, unit_price
  
- **物流表** (Shipment)
  - shipment_id, order_id, shipping_address, ship_date, estimated_delivery, actual_delivery, status, tracking_number

## 3. API接口设计

### 3.1 图书相关
```
GET    /api/books              - 获取图书列表（支持分页、搜索、分类过滤）
GET    /api/books/{id}         - 获取图书详情
POST   /api/books              - 添加图书 (Admin)
PUT    /api/books/{id}         - 更新图书 (Admin)
DELETE /api/books/{id}         - 删除图书 (Admin)
GET    /api/categories         - 获取分类列表
GET    /api/publishers         - 获取出版商列表
```

### 3.2 客户相关
```
POST   /api/auth/register      - 用户注册
POST   /api/auth/login         - 用户登录
GET    /api/customers/{id}     - 获取客户信息
PUT    /api/customers/{id}     - 更新客户信息
GET    /api/customers          - 获取客户列表 (Admin)
```

### 3.3 订单相关
```
POST   /api/orders             - 创建订单
GET    /api/orders/{id}        - 获取订单详情
GET    /api/orders             - 获取用户订单列表
PUT    /api/orders/{id}        - 更新订单状态 (Admin)
POST   /api/orders/{id}/ship   - 发货
GET    /api/shipments/{id}     - 查看物流信息
```

## 4. 数据库实体关系

```
┌─────────────┐
│  Category   │
└──────┬──────┘
       │ 1:N
┌──────▼────────────┐
│     Book           │
└──────┬─────────────┘
       │ 1:N
┌──────▼──────────────────┐
│   OrderDetail            │
└──────┬───────────────────┘
       │ N:1
┌──────▼──────────────────┐
│     Order                │
└──────┬───────────────────┘
       │ 1:1
┌──────▼──────────────────┐
│   Shipment               │
└──────────────────────────┘

┌──────────────┐
│  Publisher   │
└──────┬───────┘
       │ 1:N
┌──────▼──────────────────┐
│     Book                 │
└──────────────────────────┘

┌──────────────┐
│   Customer   │
└──────┬───────┘
       │ 1:N
┌──────▼──────────────────┐
│     Order                │
└──────────────────────────┘
```

## 5. 核心业务流程

### 5.1 下单流程
1. 用户浏览图书 → GET /api/books
2. 创建订单 → POST /api/orders
3. 系统扣减库存 → 更新Book.stock
4. 生成订单记录 → Order + OrderDetail

### 5.2 发货流程
1. 管理员查看待发订单
2. 确认发货 → POST /api/orders/{id}/ship
3. 系统生成物流单 → Shipment表
4. 更新订单状态 → status=shipped

### 5.3 库存管理
- 图书加入购物车：预留库存
- 订单确认：扣减实际库存
- 订单取消：释放库存

## 6. 技术栈选型

| 层级 | 候选技术 |
|------|---------|
| 前端 | React/Vue.js + Axios |
| 后端 | Spring Boot + Spring Data JPA/MyBatis |
| 数据库 | MySQL 5.7+ / SQL Server 2019+ |
| 认证 | JWT Token |
| 缓存 | Redis (可选，用于库存、热门图书) |

## 7. 核心设计考虑

- **并发安全**：订单创建、库存扣减使用事务控制
- **幂等性**：发货接口支持重复调用
- **分页查询**：图书列表、订单列表使用分页查询
- **软删除**：订单、客户记录标记删除而非物理删除
- **审计日志**：记录库存变动、订单状态变更
- **图片存储**：图书封面存储方案（本地/云存储）

## 8. 开发顺序建议

1. **第一阶段**：数据库设计 → Entity类 → Repository
2. **第二阶段**：Service业务逻辑 → 订单、库存管理
3. **第三阶段**：Controller API → 集成认证
4. **第四阶段**：前端界面 → 对接API
5. **第五阶段**：功能完善 → 性能优化 → 测试

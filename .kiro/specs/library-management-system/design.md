# 设计文档

## 概述

图书馆管理系统采用前后端分离架构，前端使用Vue.js构建单页应用，后端使用Spring Boot提供RESTful API，数据持久化使用MySQL数据库。系统通过JWT令牌实现用户认证和授权，确保安全性。

### 技术栈

- **前端**：Vue 3 + Vue Router + Axios + Element Plus
- **后端**：Spring Boot 2.7+ + Spring Security + JWT + MyBatis Plus
- **数据库**：MySQL 8.0+
- **构建工具**：Maven (后端) + npm (前端)

## 架构

### 系统架构图

```
┌─────────────────────────────────────────────────────────────┐
│                         浏览器客户端                          │
│                    (Vue.js + Element Plus)                   │
└────────────────────────┬────────────────────────────────────┘
                         │ HTTP/HTTPS
                         │ (RESTful API + JWT)
┌────────────────────────▼────────────────────────────────────┐
│                      Spring Boot 后端                        │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐     │
│  │ Controller层 │  │  Service层   │  │   Mapper层   │     │
│  │  (REST API)  │─▶│ (业务逻辑)   │─▶│ (数据访问)   │     │
│  └──────────────┘  └──────────────┘  └──────┬───────┘     │
│         ▲                                     │              │
│         │                                     │              │
│  ┌──────┴──────────┐                        │              │
│  │  Security Filter │                        │              │
│  │  (JWT验证)      │                        │              │
│  └─────────────────┘                        │              │
└──────────────────────────────────────────────┼──────────────┘
                                               │ JDBC
                                    ┌──────────▼──────────┐
                                    │    MySQL 数据库     │
                                    │  (持久化存储)       │
                                    └─────────────────────┘
```

### 分层架构

1. **表示层 (Presentation Layer)**：Vue.js前端应用，负责用户界面和交互
2. **API层 (API Layer)**：Spring Boot Controller，提供RESTful接口
3. **业务逻辑层 (Business Logic Layer)**：Service层，实现核心业务逻辑
4. **数据访问层 (Data Access Layer)**：MyBatis Plus Mapper，处理数据库操作
5. **数据层 (Data Layer)**：MySQL数据库，存储持久化数据

## 组件和接口

### 后端组件

#### 1. 用户认证模块 (Authentication Module)

**组件**：
- `AuthController`：处理登录、注册请求
- `AuthService`：实现认证业务逻辑
- `JwtTokenProvider`：生成和验证JWT令牌
- `JwtAuthenticationFilter`：拦截请求并验证JWT

**接口**：
```java
POST /api/auth/register
Request: { username, password, email, phone }
Response: { message, userId }

POST /api/auth/login
Request: { username, password }
Response: { token, userInfo }
```

#### 2. 用户管理模块 (User Module)

**组件**：
- `UserController`：用户相关API
- `UserService`：用户业务逻辑
- `UserMapper`：用户数据访问

**接口**：
```java
GET /api/users/profile
Response: { userId, username, email, phone, role }

GET /api/admin/users (管理员)
Response: { users: [...], total, page, size }

PUT /api/admin/users/{id}/status (管理员)
Request: { enabled: true/false }
Response: { message }

GET /api/admin/users/{id}/borrowings (管理员)
Response: { borrowings: [...] }
```

#### 3. 图书管理模块 (Book Module)

**组件**：
- `BookController`：图书相关API
- `BookService`：图书业务逻辑
- `BookMapper`：图书数据访问

**接口**：
```java
GET /api/books
Query: { keyword, category, page, size }
Response: { books: [...], total, page, size }

GET /api/books/{id}
Response: { bookId, title, author, description, category, isbn, stock }

POST /api/admin/books (管理员)
Request: { title, author, description, category, isbn, stock }
Response: { message, bookId }

PUT /api/admin/books/{id} (管理员)
Request: { title, author, description, category, isbn, stock }
Response: { message }

DELETE /api/admin/books/{id} (管理员)
Response: { message }
```

#### 4. 借阅管理模块 (Borrowing Module)

**组件**：
- `BorrowingController`：借阅相关API
- `BorrowingService`：借阅业务逻辑
- `BorrowingMapper`：借阅数据访问

**接口**：
```java
POST /api/borrowings
Request: { bookId }
Response: { message, borrowingId }

PUT /api/borrowings/{id}/return
Response: { message }

GET /api/borrowings/my
Query: { status, page, size }
Response: { borrowings: [...], total }

GET /api/admin/borrowings (管理员)
Query: { username, bookTitle, status, page, size }
Response: { borrowings: [...], total }

PUT /api/admin/borrowings/{id}/status (管理员)
Request: { status }
Response: { message }

GET /api/admin/borrowings/export (管理员)
Response: CSV文件
```

#### 5. 统计分析模块 (Statistics Module)

**组件**：
- `StatisticsController`：统计相关API
- `StatisticsService`：统计业务逻辑

**接口**：
```java
GET /api/admin/statistics/overview (管理员)
Query: { days: 7/30/all }
Response: { 
  currentBorrowings, 
  returnRate, 
  totalBooks, 
  totalUsers 
}

GET /api/admin/statistics/popular-books (管理员)
Query: { days, limit }
Response: { books: [{ bookId, title, borrowCount }] }

GET /api/admin/statistics/top-users (管理员)
Query: { days, limit }
Response: { users: [{ userId, username, borrowCount }] }
```

### 前端组件

#### 1. 路由结构

```
/                          # 首页（图书列表）
/login                     # 登录页
/register                  # 注册页
/books/:id                 # 图书详情页
/profile                   # 个人中心
  /profile/borrowings      # 我的借阅记录
/admin                     # 管理员后台（需要权限）
  /admin/books             # 图书管理
  /admin/users             # 用户管理
  /admin/borrowings        # 借阅管理
  /admin/statistics        # 统计分析
```

#### 2. 核心组件

- `App.vue`：根组件
- `Layout.vue`：布局组件（导航栏、侧边栏）
- `BookList.vue`：图书列表组件
- `BookDetail.vue`：图书详情组件
- `Login.vue`：登录组件
- `Register.vue`：注册组件
- `UserProfile.vue`：用户个人中心
- `BorrowingHistory.vue`：借阅记录组件
- `AdminLayout.vue`：管理员布局
- `BookManagement.vue`：图书管理组件
- `UserManagement.vue`：用户管理组件
- `BorrowingManagement.vue`：借阅管理组件
- `Statistics.vue`：统计分析组件

#### 3. 状态管理

使用Pinia进行状态管理：

```javascript
// stores/user.js
- state: { user, token, isAuthenticated }
- actions: { login, logout, register, fetchProfile }

// stores/book.js
- state: { books, currentBook, categories }
- actions: { fetchBooks, fetchBookDetail, searchBooks }

// stores/borrowing.js
- state: { borrowings }
- actions: { borrowBook, returnBook, fetchMyBorrowings }
```

## 数据模型

### 数据库表设计

#### 1. 用户表 (users)

```sql
CREATE TABLE users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(50) UNIQUE NOT NULL,
  password VARCHAR(255) NOT NULL,
  email VARCHAR(100) UNIQUE NOT NULL,
  phone VARCHAR(20),
  role ENUM('USER', 'ADMIN') DEFAULT 'USER',
  enabled BOOLEAN DEFAULT TRUE,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_username (username),
  INDEX idx_email (email)
);
```

#### 2. 图书表 (books)

```sql
CREATE TABLE books (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  title VARCHAR(200) NOT NULL,
  author VARCHAR(100) NOT NULL,
  description TEXT,
  category VARCHAR(50) NOT NULL,
  isbn VARCHAR(20) UNIQUE,
  stock INT DEFAULT 0,
  total_stock INT DEFAULT 0,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_title (title),
  INDEX idx_category (category),
  INDEX idx_isbn (isbn)
);
```

#### 3. 借阅记录表 (borrowings)

```sql
CREATE TABLE borrowings (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  book_id BIGINT NOT NULL,
  borrow_date DATE NOT NULL,
  return_date DATE,
  status ENUM('BORROWED', 'RETURNED', 'OVERDUE') DEFAULT 'BORROWED',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(id),
  FOREIGN KEY (book_id) REFERENCES books(id),
  INDEX idx_user_id (user_id),
  INDEX idx_book_id (book_id),
  INDEX idx_status (status),
  INDEX idx_borrow_date (borrow_date)
);
```

### 实体类关系

```
User (1) ──────< (N) Borrowing (N) >────── (1) Book
```

- 一个用户可以有多条借阅记录
- 一本图书可以被多次借阅
- 借阅记录关联用户和图书

## 错误处理

### 统一异常处理

使用Spring Boot的`@ControllerAdvice`实现全局异常处理：

```java
@ControllerAdvice
public class GlobalExceptionHandler {
  
  @ExceptionHandler(ResourceNotFoundException.class)
  public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex) {
    return ResponseEntity.status(404).body(new ErrorResponse(ex.getMessage()));
  }
  
  @ExceptionHandler(BusinessException.class)
  public ResponseEntity<ErrorResponse> handleBusiness(BusinessException ex) {
    return ResponseEntity.status(400).body(new ErrorResponse(ex.getMessage()));
  }
  
  @ExceptionHandler(UnauthorizedException.class)
  public ResponseEntity<ErrorResponse> handleUnauthorized(UnauthorizedException ex) {
    return ResponseEntity.status(401).body(new ErrorResponse(ex.getMessage()));
  }
  
  @ExceptionHandler(ForbiddenException.class)
  public ResponseEntity<ErrorResponse> handleForbidden(ForbiddenException ex) {
    return ResponseEntity.status(403).body(new ErrorResponse(ex.getMessage()));
  }
}
```

### 错误响应格式

```json
{
  "timestamp": "2025-10-16T10:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "图书库存不足",
  "path": "/api/borrowings"
}
```

### 前端错误处理

使用Axios拦截器统一处理HTTP错误：

```javascript
axios.interceptors.response.use(
  response => response,
  error => {
    if (error.response.status === 401) {
      // 跳转到登录页
      router.push('/login');
    } else if (error.response.status === 403) {
      // 显示权限不足提示
      ElMessage.error('权限不足');
    } else {
      // 显示错误消息
      ElMessage.error(error.response.data.message);
    }
    return Promise.reject(error);
  }
);
```

## 测试策略

### 后端测试

#### 1. 单元测试
- 使用JUnit 5和Mockito
- 测试Service层业务逻辑
- 测试覆盖率目标：70%以上

```java
@SpringBootTest
class BorrowingServiceTest {
  
  @Mock
  private BorrowingMapper borrowingMapper;
  
  @Mock
  private BookMapper bookMapper;
  
  @InjectMocks
  private BorrowingService borrowingService;
  
  @Test
  void testBorrowBook_Success() {
    // 测试借阅成功场景
  }
  
  @Test
  void testBorrowBook_NoStock() {
    // 测试库存不足场景
  }
}
```

#### 2. 集成测试
- 使用Spring Boot Test
- 测试Controller层API
- 使用H2内存数据库

```java
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class BorrowingControllerTest {
  
  @Autowired
  private MockMvc mockMvc;
  
  @Test
  void testBorrowBook() throws Exception {
    mockMvc.perform(post("/api/borrowings")
        .contentType(MediaType.APPLICATION_JSON)
        .content("{\"bookId\": 1}")
        .header("Authorization", "Bearer " + token))
      .andExpect(status().isOk());
  }
}
```

### 前端测试

#### 1. 组件测试
- 使用Vitest + Vue Test Utils
- 测试组件渲染和交互

```javascript
import { mount } from '@vue/test-utils'
import BookList from '@/components/BookList.vue'

describe('BookList', () => {
  it('renders book list', () => {
    const wrapper = mount(BookList, {
      props: { books: mockBooks }
    })
    expect(wrapper.findAll('.book-item')).toHaveLength(3)
  })
})
```

#### 2. E2E测试
- 使用Cypress
- 测试关键用户流程（注册、登录、借阅、归还）

### 测试数据

创建测试数据脚本：
- 初始化管理员账户
- 创建测试用户
- 添加测试图书数据
- 生成测试借阅记录

## 安全考虑

### 1. 认证与授权
- JWT令牌有效期：24小时
- 密码使用BCrypt加密
- 基于角色的访问控制（RBAC）

### 2. 输入验证
- 后端使用Hibernate Validator验证请求参数
- 前端使用Element Plus表单验证
- 防止SQL注入（使用MyBatis参数化查询）
- 防止XSS攻击（前端转义用户输入）

### 3. CORS配置
```java
@Configuration
public class CorsConfig {
  @Bean
  public CorsFilter corsFilter() {
    CorsConfiguration config = new CorsConfiguration();
    config.addAllowedOrigin("http://localhost:8080");
    config.addAllowedMethod("*");
    config.addAllowedHeader("*");
    config.setAllowCredentials(true);
    // ...
  }
}
```

## 部署架构

### 开发环境
- 前端：npm run dev (http://localhost:8080)
- 后端：Spring Boot (http://localhost:8081)
- 数据库：MySQL (localhost:3306)

### 生产环境建议
- 前端：Nginx静态文件服务
- 后端：Spring Boot JAR + Tomcat
- 数据库：MySQL主从复制
- 反向代理：Nginx
- HTTPS证书配置

## 性能优化

### 后端优化
- 数据库索引优化
- 分页查询减少数据传输
- Redis缓存热门数据（可选）
- 数据库连接池配置（HikariCP）

### 前端优化
- 路由懒加载
- 图片懒加载
- 组件按需引入（Element Plus）
- 生产环境代码压缩和混淆

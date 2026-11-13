# 网上书店系统（BookShop）

Java EE 课程实验项目：一个具备完整业务闭环的网上书店后端系统。读者注册即获赠 1000 元购书款，在售书前台浏览、加购、结算；管理员在后台维护图书并查询。

- **技术栈**：Java 17 · Spring Boot 3.2.5 · MyBatis-Plus 3.5.5 · SQLite 3 · Thymeleaf · Maven
- **数据库**：SQLite 单文件 `data/bookshop.db`，零安装，首次启动自动建表并写入样例图书
- **登录态**：HttpSession + 拦截器（作业要求）

## 当前进度

| 阶段 | 内容 | 状态 |
| --- | --- | --- |
| 一 | 工程骨架、SQLite 初始化、Git 仓库 | ✅ 已完成 |
| 二 | 注册/登录、Session 拦截器 | ✅ 已完成 |
| 三 | 后台图书管理、前台图书浏览 | ✅ 已完成 |
| 四 | 购物车、结算支付、订单 | ✅ 已完成 |
| 五 | 单元/集成测试、并发验证、界面清理 | ✅ 已完成（报告待写） |
| 六 | 课程实验报告与交付 | ⬜ 待开始 |

**阶段一**：Maven 工程、6 张表的 SQLite 脚本、统一返回/异常/错误码骨架、BCrypt 配置、MyBatis-Plus 分页配置、SQLite TypeHandler 与时间填充器。

**阶段二**：读者注册（赠 ¥1000）、管理员注册、读者/管理员双入口登录、退出、两个 HandlerInterceptor、个人中心与后台首页、完整设计系统（teal/orange 令牌、可见焦点、错误摘要、密码可见切换）。

**阶段三**：后台图书增删改查、上下架切换、关键字搜索与分页、库存预警；前台在售图书卡片列表、关键字搜索、缺货禁用、空状态；统一的分页组件与 Flash 提示。

**阶段四**：购物车（加入/累加/改量/移除/清空、归属校验、下架与库存提示）、结算支付（事务内校验库存与余额、条件扣减、写订单与快照明细、清空购物车）、我的订单与订单详情、后台订单查询、导航购物车角标。

**阶段五**：28 个自动化测试（单元 + MockMvc 集成 + 并发验证）全部通过；清理页面中的开发过程文案，首页重写为正式落地页；删除死代码；`mvn test` 全绿。

## 测试

```powershell
$env:JAVA_HOME = 'D:\Java'
& 'F:\SystemTools\IntelliJ IDEA 2025.1.1.1\plugins\maven\lib\maven3\bin\mvn.cmd' test
```

当前结果：**Tests run: 28, Failures: 0, Errors: 0, Skipped: 0 — BUILD SUCCESS**

| 测试类 | 数量 | 覆盖内容 |
| --- | --- | --- |
| `AuthServiceTest` | 4 | UT-01~03：注册赠款、BCrypt 存储、用户名重复、密码错误与账号不存在的统一提示、两次密码不一致 |
| `CartServiceTest` | 5 | UT-04~07：首次加购、重复加购累加、超库存拒绝、跨用户操作被拒、下架图书拒绝 |
| `OrderServiceTest` | 5 | UT-08~10：余额不足回滚、库存不足整单回滚、正常结算（扣款扣库存+快照明细+清空购物车）、空购物车、他人订单不可读 |
| `SecurityIntegrationTest` | 7 | IT-01~04：未登录拦截与回跳参数、读者越权后台、管理员可访问、公开页可匿名访问、登录失败不建会话 |
| `CheckoutFlowTest` | 4 | IT-05~06：加购→结算完整链路、余额不足回跳、他人订单详情被拒、下架图书前台不可见 |
| `ConcurrencyTest` | 3 | 8 读者抢 3 件库存不超卖、库存条件扣减不为负、余额条件扣减不为负 |

测试使用内存 SQLite（`jdbc:sqlite:file:bookshop-test?mode=memory&cache=shared`），不依赖本地 `data/bookshop.db`，任意机器可复现。

## 默认账号

| 角色 | 账号 | 密码 | 说明 |
| --- | --- | --- | --- |
| 管理员 | `admin` | `admin123` | 首次启动自动创建（`AdminInitializer`），密码为 BCrypt 动态生成 |
| 读者 | — | — | 通过 `/register` 自助注册，注册即到账 ¥1000.00 |

## 页面入口

| 路径 | 说明 | 权限 |
| --- | --- | --- |
| `/` | 首页（最新上架） | 公开 |
| `/register` | 读者注册 | 公开 |
| `/login` | 读者登录 | 公开 |
| `/profile` | 个人中心（余额、账号信息） | 读者 |
| `/books` | 全部在售图书（搜索、分页） | 读者 |
| `/cart` | 购物车 | 读者 |
| `/orders` | 我的订单 | 读者 |
| `/orders/{orderNo}` | 订单详情 | 读者（仅本人） |
| `/admin/register` | 管理员注册 | 公开 |
| `/admin/login` | 管理员登录 | 公开 |
| `/admin` | 后台首页 | 管理员 |
| `/admin/books` | 图书管理（搜索、筛选、分页） | 管理员 |
| `/admin/books/new` | 新增图书 | 管理员 |
| `/admin/books/{id}/edit` | 编辑图书 | 管理员 |
| `/admin/orders` | 订单管理 | 管理员 |

## 环境要求

| 项 | 要求 | 本机示例 |
| --- | --- | --- |
| JDK | **17**（Spring Boot 3 最低要求） | `D:\Java`（Temurin 17.0.4.1） |
| Maven | 3.9.x | IDEA 内置：`F:\SystemTools\IntelliJ IDEA 2025.1.1.1\plugins\maven\lib\maven3` |
| 数据库 | 无需安装 | SQLite 驱动随 Maven 引入 |

> 注意：本机 PATH 默认 `java` 为 11，运行前请把 `JAVA_HOME` 指向 JDK 17。

## 快速开始

```powershell
# 1. 指定 JDK 17
$env:JAVA_HOME = 'D:\Java'

# 2. 构建（首次需联网下载依赖）
& 'F:\SystemTools\IntelliJ IDEA 2025.1.1.1\plugins\maven\lib\maven3\bin\mvn.cmd' clean package

# 3. 运行
& 'F:\SystemTools\IntelliJ IDEA 2025.1.1.1\plugins\maven\lib\maven3\bin\mvn.cmd' spring-boot:run
# 或
& 'D:\Java\bin\java.exe' -jar target\bookshop-0.0.1-SNAPSHOT.jar
```

浏览器打开 <http://localhost:8080>，能看到「数据库连接正常 · 6 张表 · 10 本样例图书」即表示环境正常。

> IDEA 中打开项目后：`Project Structure → SDK = 17`、`Maven → Maven home = Bundled (3.9.9)`、`Runner JRE = 17`，然后运行 `BookshopApplication`。

## 安全设计要点

| 项 | 做法 |
| --- | --- |
| 密码存储 | BCrypt（cost=10），数据库中只存哈希，日志与页面均不输出 |
| 会话固定 | 登录成功后 `invalidate()` 旧 Session，再新建 Session 写入登录态 |
| SessionId 传递 | `server.servlet.session.tracking-modes: cookie`，禁止 `;jsessionid` 出现在 URL |
| 登录拦截 | `ReaderLoginInterceptor` / `AdminLoginInterceptor`；页面 302 跳登录页，API 返回 401 JSON |
| 角色隔离 | 读者只认 `SESSION_READER`，后台只认 `SESSION_ADMIN`，互不串用 |
| 账号枚举 | 用户不存在与密码错误返回同一提示「用户名或密码错误」 |
| 开放重定向 | 登录后的 `redirect` 参数只接受站内相对路径，其余回退到默认页 |
| CSRF | `SameSite=Lax` + 全部写操作走 POST |

## 数据库

- 文件位置：`./data/bookshop.db`（启动时自动创建，已被 `.gitignore` 排除）
- 初始化：`src/main/resources/schema.sql`、`data.sql`，由 `spring.sql.init` 在每次启动时执行（脚本幂等）
- `db/` 下保留同一份脚本，便于提交与查看
- **重置**：停止应用后删除 `data/bookshop.db*`，重启即重建

表结构：`reader`、`admin`、`book`、`cart_item`、`orders`、`order_item`。

## 目录结构

```text
bookshop/
├─ docs/                     # 设计文档、开发计划书、作业要求
├─ db/                       # SQLite 脚本（与 resources 下一致）
├─ data/                     # 运行时生成的数据库文件（不提交）
├─ src/main/java/com/example/bookshop/
│  ├─ BookshopApplication.java
│  ├─ common/                # Result / ResultCode / BusinessException / SessionKeys
│  ├─ common/handler/        # SQLite 时间类型处理器、自动填充器
│  ├─ config/                # BCrypt、MyBatis-Plus 分页、拦截器注册、默认管理员
│  ├─ controller/            # 首页、注册登录、个人中心、后台首页、图书、购物车、订单
│  ├─ dto/                   # RegisterDTO / AdminRegisterDTO / LoginDTO / BookFormDTO / AddCartDTO
│  ├─ entity/                # Reader / Admin / Book / CartItem / Orders / OrderItem
│  ├─ interceptor/           # 读者与管理员登录拦截器
│  ├─ mapper/                # MyBatis-Plus Mapper（含条件扣减库存/余额 SQL）
│  ├─ service/ + impl/       # AuthService / BookService / CartService / OrderService
│  └─ vo/                    # CartItemVO / CartSummaryVO / OrderVO
├─ src/main/resources/
│  ├─ application.yml
│  ├─ schema.sql / data.sql
│  ├─ static/css/app.css          # 设计令牌与基础组件
│  ├─ static/css/components.css   # 表格、工具条、分页、表单卡片、空状态
│  ├─ static/css/books.css        # 图书卡片网格
│  ├─ static/css/cart.css         # 购物车、订单卡片、订单详情小票
│  ├─ static/js/app.js            # 错误摘要聚焦、密码切换、删除确认、Flash 自动消失
│  └─ templates/
│     ├─ fragments/layout.html    # 导航、Flash、分页三个片段
│     ├─ auth/                    # login / register / admin-login / admin-register
│     ├─ book/list.html           # 前台图书浏览
│     ├─ cart/list.html           # 购物车与结算栏
│     ├─ order/                   # list / detail
│     ├─ reader/profile.html
│     ├─ admin/                   # index / book-list / book-form / order-list
│     └─ index.html
└─ pom.xml
```

## 结算事务的关键设计

1. 购物车为空 → 抛 `CART_EMPTY`，不产生任何数据变更
2. 逐本校验上架与库存，给出带书名的中文提示
3. 金额全部按数据库价格重算，**不接收前端传入的金额**
4. 余额不足 → 抛 `BALANCE_NOT_ENOUGH` 并提示还差多少
5. 逐本执行 `UPDATE book SET stock = stock - ? WHERE id = ? AND stock >= ? AND status = 1`，影响行数为 0 即抛异常
6. 执行 `UPDATE reader SET balance = balance - ? WHERE id = ? AND balance >= ?`，同样判断影响行数
7. 写 `orders` 与 `order_item`（书名、单价、小计快照）
8. 清空购物车
9. 以上 1–8 全部在同一个 `@Transactional(rollbackFor = Exception.class)` 方法内，任一步失败整体回滚

## 开发中踩到的坑

| 问题 | 原因 | 解决 |
| --- | --- | --- |
| 入库中文乱码 | `spring.sql.init` 按平台默认 GBK 读取 UTF-8 脚本 | 显式配置 `spring.sql.init.encoding: UTF-8` |
| 登录后 500，路径出现 `;jsessionid=` | Tomcat 在 Cookie 未确认时做 URL 重写；该路径绕过 Controller 直接命中欢迎页模板，model 为空 | 配置 `tracking-modes: cookie`；同时模板对 null 做防御 |
| 错误摘要块报 `Could not bind form errors` | `#fields.hasAnyErrors()` 在 `<form th:object>` 之外求值 | 把摘要块移入 form 内部 |
| 模板 `EL1001E: cannot convert null to boolean` | 三元表达式遇到 null | 改为 `${dbOk != null and dbOk ? ... }` |
| `mvn clean` 报 `Failed to delete target/...` | 工作区根目录残留一条 “Everyone 拒绝删除子项” 的继承权限规则，`target/` 子目录受影响 | 用 `mvn spring-boot:run` 直接运行（不需要 repackage）；如需打 jar，先手动删除 `target/` 或更换构建目录 |
| 分页链接变成 `?page=2`，丢了路径 | Thymeleaf 的 `@{${base}(...)}` 不能把动态路径与参数组合，路径部分被解析为空 | 改为在控制器用 `QueryStrings.pagerBase(...)` 拼好带筛选参数的 URL，模板只追加 `page=N` |

## 文档

- [设计文档](docs/网上书店系统-设计文档.md)
- [开发计划书](docs/网上书店系统-开发计划书.md)

## 仓库

<git@github.com:Yinmt-JL/bookshop.git>

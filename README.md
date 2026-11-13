# 网上书店系统（BookShop）

Java EE 课程实验项目：一个具备完整业务闭环的网上书店后端系统。读者注册即获赠 1000 元购书款，在售书前台浏览、加购、结算；管理员在后台维护图书并查询。

- **技术栈**：Java 17 · Spring Boot 3.2.5 · MyBatis-Plus 3.5.5 · SQLite 3 · Thymeleaf · Bootstrap 5 · Maven
- **数据库**：SQLite 单文件 `data/bookshop.db`，零安装，首次启动自动建表并写入样例图书
- **登录态**：HttpSession + 拦截器（作业要求）

## 当前进度

| 阶段 | 内容 | 状态 |
| --- | --- | --- |
| 一 | 工程骨架、SQLite 初始化、Git 仓库 | ✅ 已完成 |
| 二 | 注册/登录、Session 拦截器 | ⬜ 待开始 |
| 三 | 后台图书管理、前台图书浏览 | ⬜ |
| 四 | 购物车、结算支付、订单 | ⬜ |
| 五 | 测试、界面打磨、实验报告 | ⬜ |

阶段一交付内容：Maven 工程、6 张表的 SQLite 脚本、统一返回/异常/错误码骨架、BCrypt 配置、MyBatis-Plus 分页配置、SQLite TypeHandler 与时间填充器、系统自检首页。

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

浏览器打开 <http://localhost:8080>，能看到「工程骨架已就绪」且状态为「数据库连接正常 · 6 张表 · 10 本样例图书」即表示环境正常。

> IDEA 中打开项目后：`Project Structure → SDK = 17`、`Maven → Maven home = Bundled (3.9.9)`、`Runner JRE = 17`，然后运行 `BookshopApplication`。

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
│  ├─ config/                # BCrypt、MyBatis-Plus 分页
│  └─ controller/            # HomeController（系统自检页）
├─ src/main/resources/
│  ├─ application.yml
│  ├─ schema.sql / data.sql
│  └─ templates/index.html
└─ pom.xml
```

## 文档

- [设计文档](docs/网上书店系统-设计文档.md)
- [开发计划书](docs/网上书店系统-开发计划书.md)

## 仓库

<git@github.com:Yinmt-JL/bookshop.git>

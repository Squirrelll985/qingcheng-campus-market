# 青橙校园二手物品交易平台

Java Web 课设参考。系统支持注册登录、发布闲置、按分类和关键词搜索、下单和确认交易。后端用 Spring Boot 2.7.18、MyBatis 和 MySQL 8，前端用 Vue 3、Vite 和 Element Plus。完整的上手步骤、代码讲解、改造练习和验收清单见 [TEACHING.md](TEACHING.md)。

## 系统截图

### 浏览、筛选与商品详情

**校园闲置集市**

从搜索、热门关键词或商品分类进入商品列表。

![校园闲置集市](docs/screenshots/redesigned-home.webp)

**闲置商品筛选**

按预算、成色和发布时间筛选，列表保留价格与面交地点。

![闲置商品筛选](docs/screenshots/redesigned-search.webp)

**商品详情与面交信息**

查看实物展示区域、商品描述、价格和交付地点，再发起交易。

![商品详情与面交信息](docs/screenshots/redesigned-detail.webp)

### 登录、发布与交易管理

**登录青橙**

使用校园集市账号继续发布、收藏和管理订单。

![登录青橙](docs/screenshots/redesigned-login.webp)

**发布闲置与卡片预览**

录入成色、售价、交付位置与图片，在右侧核对发布前的效果。

![发布闲置与卡片预览](docs/screenshots/redesigned-publish.webp)

**账号与交易管理**

登录后查看发布内容、收藏和交易记录。

![账号与交易管理](docs/screenshots/redesigned-user.webp)

### 手机浏览

**手机端闲置集市**

搜索、分类和商品列表在窄屏下纵向排布。

![手机端闲置集市](docs/screenshots/redesigned-mobile-home.webp)

页面中的菜品或商品配图是为演示数据生成的示例图。

## 在 Windows 上启动

准备 JDK 17、Maven 3.9、Node.js 22 或更新版本、MySQL 8。以下命令从仓库根目录开始。

### 1. 初始化数据库

进入 MySQL 客户端。初始化所用的 MySQL 用户需要有创建教学数据库和建表的权限。

```powershell
mysql --default-character-set=utf8mb4 -u root -p
```

在 MySQL 提示符内执行：

```sql
SOURCE backend/src/main/resources/db/schema.sql;
SOURCE backend/src/main/resources/db/data.sql;
-- 可选：2 个演示账号和 6 件在售商品
SOURCE backend/src/main/resources/db/demo-data.sql;
SELECT COUNT(*) FROM qingcheng_market_demo.category;
```

结果应为 8。初始化脚本面向全新数据库，写入商品分类和系统设置。载入 `demo-data.sql` 后可以用 `demo_seller` / `Demo123!` 和 `demo_buyer` / `Demo123!` 直接体验买卖双方流程；不载入则需要自己注册和发布商品。

### 2. 启动后端

在新的 PowerShell 窗口中执行。数据库密码只在当前窗口输入，JWT 签名密钥为这次运行临时生成。

```powershell
cd backend
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = Read-Host "MySQL 用户密码" -MaskInput
$env:JWT_SECRET = [Guid]::NewGuid().ToString("N") + [Guid]::NewGuid().ToString("N")
mvn spring-boot:run
```

数据库默认地址为 `127.0.0.1:3306/qingcheng_market_demo`，可以通过 `DB_HOST`、`DB_PORT` 和 `DB_NAME` 配置。终端出现 `Started CampusMarketApplication` 表示应用已启动。

### 3. 启动前端

在另一个 PowerShell 窗口回到仓库根目录。

```powershell
cd frontend
npm ci
npm run dev
```

打开 Vite 打印的本地地址。注册后发布一件测试商品，用标题搜索它，再用第二个测试账号尝试下单。搜索“高数”可能因为 ngram 分词匹配不到“高等数学”，可以改用“数学”“同济”或拼音首字母 `gdsx`。

## 常见问题

- MySQL 报 `Access denied` 时，检查当前后端窗口里的 `DB_USERNAME` 是否能登录 MySQL，并能访问教学数据库。
- 前端能打开但接口请求失败时，确认后端运行在 8080 端口。开发代理配置在 `frontend/vite.config.js`。
- 后端重启后旧的登录状态失效时，重新登录。重新生成 JWT 密钥会使旧令牌失效。

## 代码入口

- `backend/src/main/java/com/qingcheng/campusmarket` 存放后端接口和业务代码。
- `backend/src/main/resources/db` 存放建表和初始化脚本。
- `frontend/src/views` 存放前端页面。`frontend/src/api` 存放请求封装。

后端测试在 `backend` 下运行 `mvn test`。前端生产构建在 `frontend` 下运行 `npm run build`。

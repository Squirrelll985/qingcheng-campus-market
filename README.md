# 青橙校园二手物品交易平台

Java Web 课设参考。系统支持注册登录、发布闲置、按分类和关键词搜索、下单和确认交易。后端用 Spring Boot 2.7.18、MyBatis 和 MySQL 8，前端用 Vue 3、Vite 和 Element Plus。完整的上手步骤、代码讲解、改造练习和验收清单见 [TEACHING.md](TEACHING.md)。

## 系统截图

**青橙校园首页**

![青橙校园首页](docs/screenshots/orange-secondhand-home.jpg)

**校园闲置商品检索**

![校园闲置商品检索](docs/screenshots/orange-secondhand-search.jpg)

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

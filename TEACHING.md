# 教学案例：青橙校园二手物品交易平台（进阶）

这是一个前后端分离的完整课设案例，适合做完第一个 Java Web 项目、想补“登录鉴权、发布、搜索、下单、状态流转”这条完整链路的同学。建议投入 10–14 小时：先跑通基线，再完成第 5 节的状态筛选改造，最后按第 7 节验收。

- 技术栈：Spring Boot 2.7.18、MyBatis 2.3.2、MySQL 8、Vue 3.5、Vite 5、Element Plus 2.8
- 已验证环境：Windows 11、JDK 21 运行（源码目标 Java 8）、Maven 3.9.11、Node 24.14、npm 11.9、MySQL 8.0.43
- 目录：`backend/`（8080）、`frontend/`（5173）
- 演示数据只使用虚构账号和商品，不要导入真实学生信息或交易数据。

## 1. 先看验收基线

按第 2 节启动并载入演示数据后，应该能完成下面这条完整链路：

| 步骤 | 操作 | 预期 |
| --- | --- | --- |
| 1 | 打开 <http://127.0.0.1:5173/> | 首页显示 6 件在售商品，分类为 8 个 |
| 2 | 搜索“数学” | 命中《高等数学 同济第七版 上下册》 |
| 3 | 用 `demo_buyer` / `Demo123!` 登录 | 右上角显示“陈一鸣” |
| 4 | 打开商品详情，点“立即购买” | 生成订单，状态“待卖家确认”，商品变为“交易中” |
| 5 | 换 `demo_seller` / `Demo123!` 登录 | 在“我卖出的”里看到订单，点“确认接单” |
| 6 | 买卖双方各点一次“确认交易” | 订单变为“已完成”，商品变为“已售出” |
| 7 | 用 `demo_buyer` 再买同一件 | 提示“商品已下架或正在交易中” |

这七步覆盖：JWT 登录、商品发布、中文/拼音搜索、下单锁库存、双方确认、防重复购买。任何一步对不上，先停下来查第 6 节，不要继续做改造。

## 2. 第一次运行

### 2.1 准备软件

| 软件 | 版本 | 检查命令 |
| --- | --- | --- |
| JDK | 17 或 21 | `java -version` |
| Maven | 3.9.x | `mvn -version` |
| Node.js | 22 或更新 | `node -v` |
| npm | 10 或更新 | `npm -v` |
| MySQL | 8.0.x | `mysql --version` |

`mvn -version` 显示的 Java 版本必须是 17 或 21。后端 `pom.xml` 的 `source/target` 是 8，但 Spring Boot 2.7 需要至少 JDK 8；本案例统一用 17 跑，避免旧 JDK 的 TLS 和字符集问题。

### 2.2 初始化数据库

在项目根目录打开 MySQL 客户端：

```powershell
mysql --default-character-set=utf8mb4 -u root -p
```

在 `mysql>` 中执行：

```sql
SOURCE backend/src/main/resources/db/schema.sql;
SOURCE backend/src/main/resources/db/data.sql;
-- 可选：载入 2 个演示账号和 6 件商品
SOURCE backend/src/main/resources/db/demo-data.sql;
SELECT COUNT(*) FROM qingcheng_market_demo.category;       -- 8
SELECT COUNT(*) FROM qingcheng_market_demo.product;        -- 6（载入演示数据后）
```

不载入 `demo-data.sql` 也能运行，只是首页为空，需要自己注册账号、上传图片、发布商品。第一次跑建议载入，先看清完整效果，再做“从零发布”的练习。

演示账号：

| 账号 | 密码 | 昵称 | 用途 |
| --- | --- | --- | --- |
| `demo_seller` | `Demo123!` | 林小满 | 发布者，卖高数教材、自行车、英语书 |
| `demo_buyer` | `Demo123!` | 陈一鸣 | 买家，也可以卖 Java 教材、台灯、计算器 |

两个账号互为买卖双方，方便一台电脑上开两个浏览器窗口完成下单和确认。

### 2.3 启动后端

```powershell
cd backend
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = Read-Host "MySQL 用户密码" -MaskInput
$env:JWT_SECRET = [Guid]::NewGuid().ToString("N") + [Guid]::NewGuid().ToString("N")
mvn spring-boot:run
```

看到 `Started CampusMarketApplication` 表示成功。检查接口：

```powershell
Invoke-RestMethod "http://127.0.0.1:8080/api/products?page=1&pageSize=12"
```

应返回 `code: 0` 和 6 条 `records`。`JWT_SECRET` 至少 32 个字符；每次重启换新密钥会让旧 Token 失效，这是正常的。

数据库不在本机时用 `DB_HOST`、`DB_PORT`、`DB_NAME` 覆盖。后端端口在 `application.yml` 中固定为 8080；如果 8080 被占用，改 `server.port`，同时改 `frontend/vite.config.js` 的代理目标。

### 2.4 启动前端

另开一个 PowerShell：

```powershell
cd frontend
npm ci
npm run dev
```

打开 Vite 打印的地址（默认 <http://127.0.0.1:5173/>）。开发代理会把 `/api` 和 `/uploads` 转发到 8080。**不要直接双击 `index.html`**，Vue 路由和代理都需要 Vite。

生产构建：

```powershell
npm run build
```

产物在 `frontend/dist/`。构建通过不代表能直接部署，部署时还要把 `/api` 和 `/uploads` 反向代理到后端，并配置 `history` 路由回退到 `index.html`。

### 2.5 重新来一遍

```sql
DROP DATABASE IF EXISTS qingcheng_market_demo;
SOURCE backend/src/main/resources/db/schema.sql;
SOURCE backend/src/main/resources/db/data.sql;
SOURCE backend/src/main/resources/db/demo-data.sql;
```

后端不用重启，刷新页面即可。注意 `demo-data.sql` 使用固定主键，重复执行会报主键冲突；重置时先删库。

## 3. 代码地图

| 想看什么 | 从哪里开始 |
| --- | --- |
| 注册、登录、JWT | `AuthController`、`AuthService`、`config/AuthInterceptor` |
| 商品发布与图片 | `ProductService.create`、`UploadController`、`UploadService` |
| 搜索与拼音 | `ProductService.list`、`util/PinyinUtil`、`util/SearchUtil`、`mapper/ProductMapper.xml` |
| 下单与锁库存 | `OrderService.create`、`ProductMapper.lockProduct` |
| 订单状态流转 | `OrderService.sellerConfirm`、`confirmTrade`、`cancel` |
| 前端搜索页 | `frontend/src/views/Search.vue`、`frontend/src/api/index.js` |
| 前端请求封装 | `frontend/src/api/request.js`（自动带 Bearer Token） |
| 建表与演示数据 | `backend/src/main/resources/db/` |

## 4. 跟一条真实链路：从发布到成交

### 4.1 发布商品

`Publish.vue` 先调用 `POST /api/upload/image` 上传图片，拿到 `/uploads/yyyy/MM/xxx.png`，再调用 `POST /api/products`。后端 `ProductService.create` 会：

1. 校验分类、成色、原价不低于售价、图片地址以 `/uploads/` 开头；
2. 用 `PinyinUtil.buildSearchText` 生成“全拼 + 首字母”检索串；
3. 插入 `product`，再插入 `product_image`；
4. 返回详情。

可以打断点的位置：`ProductService.create` 的 `validateRequest` 和 `imageMapper.batchInsert`。发布后查：

```sql
SELECT id, title, status, search_text FROM qingcheng_market_demo.product ORDER BY id DESC LIMIT 1;
```

`search_text` 里应该同时有全拼和首字母，例如“高等数学”会生成 `gaodengshuxue ... gdsx`。

### 4.2 搜索

`Search.vue` 把筛选条件拼成 URL 查询参数，`productApi.list` 请求 `GET /api/products`。`ProductMapper.xml` 的搜索条件同时使用：

- `MATCH(title, description, search_text) AGAINST(...)` 全文检索；
- `title LIKE`、`search_text LIKE` 兜底。

**重要现象**：MySQL 的 ngram 分词按连续二字切分，“高等数学”里没有连续的“高数”两个字，所以搜“高数”可能搜不到；搜“数学”“同济”或拼音首字母 `gdsx` 才能命中。这是分词问题，不是登录或数据库坏了。改造搜索时可以把它当成一个真实的边界案例。

### 4.3 下单与状态机

`OrderService.create` 的顺序很关键：

1. 商品必须 `ON_SALE`；
2. 不能买自己发布的商品；
3. `RateLimitService` 限制同一买家 60 秒内重复下单；
4. `lockProduct` 执行 `UPDATE product SET status='LOCKED' WHERE id=? AND status='ON_SALE'`，影响 0 行说明被别人抢先；
5. 插入订单，状态 `PENDING_CONFIRM`。

后续状态：

```
PENDING_CONFIRM --卖家确认--> PENDING_TRADE --买卖双方都确认--> COMPLETED
        |                              |
        +---------- 任一方取消 --------+--> CANCELLED（商品回到 ON_SALE）
```

`confirmTrade` 先判断当前用户是买家还是卖家，分别写 `buyer_confirmed` / `seller_confirmed`，两边都为 1 才 `complete` 并把商品标记 `SOLD`。思考：为什么不能只用一个“确认”按钮？为什么取消要单独写 `releaseProduct`？

## 5. 改造练习：给搜索加“交易状态”筛选

### 5.1 需求

现在搜索页只能看默认的在售商品，已售出和交易中的商品没有入口。请增加一个“交易状态”筛选项：

- 不选：保持现在的行为，只显示 `ON_SALE`；
- 在售：`ON_SALE`；
- 交易中：`LOCKED`；
- 已售出：`SOLD`。

要求筛选条件写入 URL，刷新、直接粘贴链接、从商品详情返回时都能保留；点“清空”恢复默认。

### 5.2 先确认后端已经支持

`ProductQuery` 已有 `status` 字段，`ProductMapper.xml` 的 `queryWhere` 已按 `status` 过滤，`ProductService.list` 只在 `status` 为空时补 `ON_SALE`。所以这个练习**不需要改后端**，重点是把前端状态接上。可以先直接用接口验证：

```powershell
Invoke-RestMethod "http://127.0.0.1:8080/api/products?status=SOLD"
Invoke-RestMethod "http://127.0.0.1:8080/api/products?status=LOCKED"
```

如果返回 `code: 0` 但 `records` 为空，说明筛选生效，只是还没有对应状态的商品；先完成一笔订单再试。

### 5.3 前端最小改动清单

1. **表单状态**：`Search.vue` 的 `form` 增加 `status: ''`。
2. **筛选 UI**：在“分类”下面加一组按钮：

   ```vue
   <div class="filter-group">
     <h4>交易状态</h4>
     <div class="filter-options">
       <button :class="{ active: !form.status }" @click="form.status = ''; submitFilters()">在售</button>
       <button :class="{ active: form.status === 'LOCKED' }" @click="form.status = 'LOCKED'; submitFilters()">交易中</button>
       <button :class="{ active: form.status === 'SOLD' }" @click="form.status = 'SOLD'; submitFilters()">已售出</button>
     </div>
   </div>
   ```

3. **URL 同步**：`syncFromRoute` 读取 `route.query.status`；`buildQuery` 在 `status` 非空时写入 `status`；`resetFilters` 清空。
4. **空状态文案**：已售出筛选没有结果时，提示“还没有已售出的商品”，不要复用“换个关键词”。
5. **详情返回**：确认从商品详情点浏览器返回后，`route.query` 仍带着 `status`，列表不闪回默认。

可选进阶：给“全部”选项传 `status=ALL`，后端会返回除 `DELETED` 外的所有状态；此时卡片上的“交易中/已售出”角标才有意义。

### 5.4 验收标准

| 编号 | 操作 | 预期 | 证据 |
| --- | --- | --- | --- |
| S1 | 不选状态，搜索“数学” | 只出现 `ON_SALE` 商品，已售出商品不出现 | 截图 + Network 请求 URL |
| S2 | 完成一笔订单后选“已售出” | 只出现 `SOLD` 商品，卡片有“已售出”角标 | 截图 |
| S3 | 直接打开 `http://127.0.0.1:5173/search?status=SOLD` | 页面选中“已售出”，结果与 S2 一致 | 截图 |
| S4 | 从结果点进详情，再点浏览器返回 | 仍选中“已售出”，结果不丢 | 录屏或前后截图 |
| S5 | 点“清空” | 回到默认在售列表，URL 不再带 `status` | 截图 + URL |
| S6 | 选“交易中” | 只出现 `LOCKED` 商品 | 截图 + `SELECT status FROM product` |

建议保留的 SQL 证据：

```sql
SELECT status, COUNT(*) AS total
FROM qingcheng_market_demo.product
GROUP BY status;
```

### 5.5 常见坑

- 只在按钮上改 `form.status`，没有调用 `submitFilters()`：页面选中了但列表不刷新。
- `buildQuery` 把空字符串也写进 URL，出现 `?status=`；后端会当作空值并回退到 `ON_SALE`，看起来“没生效”。空值要省略。
- 从详情返回时用 `router.push` 重新构造查询，把原来的 `status` 丢了；应保留 `route.query` 或使用浏览器返回。
- 把 `SOLD` 当成“已下架”：`SOLD` 是成交完成，`OFF_SHELF` 是卖家主动下架，`DELETED` 是删除，三者不要混。
- 直接改数据库把商品改成 `SOLD` 但不建订单：列表能筛出来，但详情页的订单入口会对不上；验收请走完整下单流程。

## 6. 常见报错

| 现象 | 原因 | 处理 |
| --- | --- | --- |
| 后端启动报 `Could not resolve placeholder 'JWT_SECRET'` | 没设置环境变量 | 按 2.3 设置 32 位以上随机串 |
| `Could not resolve placeholder 'DB_PASSWORD'` | 没设置数据库密码 | 设置 `DB_PASSWORD` 后重启 |
| 前端能打开，接口全 404/连接失败 | 后端没起，或 Vite 代理目标不是 8080 | 先访问 `http://127.0.0.1:8080/api/products`，再查 `vite.config.js` |
| 登录后刷新就退出 | 后端重启换了 `JWT_SECRET`，旧 Token 失效 | 重新登录；开发时固定一个本地密钥 |
| 上传图片提示“文件内容不是有效图片” | 请求没有以 `multipart/form-data` 发送，或文件不是 jpg/png/webp | 用页面上的上传控件；用 curl 时加 `;type=image/png` |
| 上传成功但图片 404 | `uploads` 目录未创建或静态映射不对 | 本项目已改为启动时创建目录；确认后端重启，且 `app.upload-dir` 指向同一目录 |
| 首页三张插图 404 | 旧版指向不存在的 `/uploads/demo/*.jpg` | 当前版本已改用 `frontend/public/demo/*.svg`，拉最新代码并重启 Vite |
| 下单提示“商品已下架或正在交易中” | 商品已 `LOCKED`/`SOLD`，或买家就是卖家 | 换一件在售商品；演示时先重置数据库 |
| 下单提示“不能购买自己发布的商品” | 用了卖家账号买自己的商品 | 换 `demo_buyer` 登录 |
| `demo-data.sql` 报主键冲突 | 重复执行了演示数据 | 先 `DROP DATABASE`，再按 2.2 重来 |
| 搜“高数”没有结果 | ngram 分词不匹配非连续词 | 搜“数学”“同济”或 `gdsx`；这是可讲解的搜索边界 |
| `npm ci` 报 Node 版本不符 | Node 太旧 | 升级到 Node 22+，或按 `package.json` 的 engines 调整 |

## 7. 提交与答辩

提交时至少包含：

1. 改造后的 `frontend/src/views/Search.vue`（以及必要的样式）；
2. 一份 `改造说明.md`：需求、改了哪些状态、URL 参数怎么设计、踩过的坑；
3. 第 5.4 节的验收表，每行附截图或 Network 请求 URL；
4. 一段 200 字以内的复盘：为什么后端不用改，前端却要处理 URL 和返回状态。

答辩时老师可能追问：

- JWT 放在请求头里，和 Session 相比各有什么优缺点？
- `lockProduct` 的条件更新如何防止两个人同时买同一件商品？
- 订单从 `PENDING_CONFIRM` 到 `COMPLETED` 经过哪些状态？哪个状态可以取消？
- 为什么图片地址必须以 `/uploads/` 开头？这个校验防住了什么？
- 你的状态筛选在 URL、刷新、返回三个场景下分别怎么保证一致？
- 如果要把“已售出”商品的详情页做成只读并保留历史价格，你会改哪些地方？

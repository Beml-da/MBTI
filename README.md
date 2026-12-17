# 人格星球 · 注册、登录与人格建档

## 启动项目

在项目根目录打开两个 PowerShell 终端。后端使用 Java 21 或更高版本，本次联调用的是 JDK 23、Node.js 20.19 和 MySQL 8.0。

当前后端使用本机 MySQL 服务 `127.0.0.1:3306/mbti`。确保该服务已启动，在第一个终端启动后端。

```powershell
Set-Location .\backend
.\mvnw.cmd spring-boot:run
```

第二个终端启动前端。已有依赖时可以跳过安装。

```powershell
Set-Location .\fronted
npm.cmd ci
npm.cmd run dev
```

访问 [注册页](http://localhost:5173/#/register)。如果 5173 端口被占用，请使用 Vite 输出的地址加上 `#/register`。前端将 `/api` 转发给 `127.0.0.1:8080`。本地页面使用 HTTP，请用测试资料。

## 数据库与旧表升级

- 全新数据库先执行 [账号表脚本](backend/src/main/resources/schema.sql)，再在 `mbti` 库执行 [首次引导建表脚本](backend/src/main/resources/onboarding.sql)。
- 已有 `app_user` 的库只需先选中 `mbti`，再执行 [首次引导建表脚本](backend/src/main/resources/onboarding.sql)。它只创建缺失的 `user_profile`、`assessment_record` 和 `assessment_answer` 表，不会重置账号。应用连接用户需要这三张表的查询、新增和更新权限。
- 旧版 `app_user` 只有 `id`、`username`、`email`、`password_hash` 四列时，请在同一连接中执行 [补充角色字段脚本](backend/scripts/repair-app-user.sql)。它只在缺列时新增 `user_role`，现有用户的角色默认为 `USER`。重复执行建表语句不会更新旧表。
- 先前的独立测试实例使用 `33306`。其中的 `planet_test` 和本机 `3306` 上的账号相互独立。脚本 `local-mysql.ps1` 和 `upgrade-registration.sql` 仅用于该独立实例，后者还会授权给测试实例专用的 `planet_app` 用户。
- 登录时请填写当前库中注册的应用账号或邮箱。不要提交带数据库口令的配置文件。

## 前端目录

| 位置 | 职责 |
| --- | --- |
| `fronted/src/router`、`stores` | Vue Router 路由守卫和 Pinia 用户状态 |
| `fronted/src/layouts`、`views` | 公共布局、注册页、登录页、登录成功页 |
| `fronted/src/components/auth`、`common`、`planet` | 表单和卡片、公共图标、星球场景与动画 |
| `fronted/src/api`、`types` | 请求封装、认证接口和类型 |
| `fronted/src/styles`、`composables` | 全局样式和主题切换 |

注册成功后进入 `#/login`，只回填新账号。登录后按账号档案决定去向，右上角头像菜单可以退出登录。退出后再次访问首页会回到登录页。

## 首次登录与人格档案

普通用户通过 `GET /api/users/me` 读取档案。已有账号没有服务端档案时也会看到一次引导，本机曾手选的类型需要本人确认沿用。编辑和管理员沿用原入口。

| 档案状态 | 登录后页面 |
| --- | --- |
| NEW | `#/onboarding` 可答题、手选或稍后再说 |
| DRAFT | `#/assessment` 从首个未答题继续 |
| PENDING | `#/assessment/result/:id` 确认、调整或暂不采用 |
| SKIPPED、ACTIVE | `#/home` 可从首页标签或「我的星球」重新进入 |

明确暂停和已建档用户复测时，首页优先，未完成的记录仍可继续。读档失败时可重试或临时进入首页。档案只向当前登录用户提供，接口不接收用户编号。

| 接口 | 用途 |
| --- | --- |
| `POST /api/users/me/onboarding` | 传入 revision，跳过或暂停 |
| `POST /api/users/me/personality` | 传入 revision、type，确认手选 |
| `POST /api/users/me/personality/clear` | 传入 revision，清除当前标签，保留问卷记录 |
| `POST /api/assessments` | 新建或恢复问卷 |
| `GET /api/assessments/{id}` | 读取本人的进度和结果 |
| `POST /api/assessments/{id}/answers` | 传入 questionNo、optionNo，保存或修改一道题 |
| `POST /api/assessments/{id}/submit` | 交卷，由后端计算四维结果 |
| `POST /api/assessments/{id}/decision` | 传入 revision、adopt，采用时另传完整 type |

revision 为档案响应中的当前版本号。冲突时返回 409，请读取最新档案后再决定。首版使用[固定版本的 32 道情境题](backend/src/main/resources/pilot-1.0.json)，每个维度 8 题。按题目方向计分，绝对总分不超过 2 时显示问号，由本人补选。试填版仅供自我探索，确认后才更新档案。

## 登录后首页

- 首页采用独立布局 `fronted/src/layouts/HomeLayout.vue`，与登录、注册页共用主题和星球组件 `PlanetIllustration.vue`。
- 昵称默认使用登录账号。点击「我的星球」可设置显示昵称、查看类型来源和确认日期。心情支持每天一条自评，允许修改，可在「成长轨迹」查看。
- 普通用户的人格类型和问卷进度随账号保存。昵称、心情和显示偏好按用户保存在当前浏览器中，退出后保留。
- 对话、同频推荐和广场内容是标明「示例」的本地预览，未连接 AI 或真人消息服务。可在「隐私与设置」中隐藏这些内容。

## 认证接口

请求使用 JSON。前端的 `api/http.ts` 在提交前自动获取 CSRF 令牌。手动联调时，先请求 `GET /api/auth/csrf`，保留同一客户端的会话 Cookie，将响应里的 `data.headerName` 和 `data.token` 分别作为请求头名称和值。登录和退出会切换会话。

| 请求 | 参数 | 成功结果 |
| --- | --- | --- |
| `POST /api/auth/register` | `username`、`email`、`password`、`agreement: true` | 201，返回新用户信息 |
| `POST /api/auth/login` | `identifier` 为账号或邮箱，另传 `password` | 200，建立会话 |
| `GET /api/auth/me` | 会话 Cookie | 200，返回当前用户 |
| `POST /api/auth/logout` | 会话 Cookie 和 CSRF 请求头 | 204，无响应体 |
| `POST /api/auth/password` | currentPassword、newPassword、confirmation | 204，修改当前账号密码并退出全部登录 |
| `GET /api/auth/sessions` | 会话 Cookie | 200，others 表示其他有效登录会话数 |
| `POST /api/auth/sessions/logout-others` | 空 JSON 对象、会话 Cookie 和 CSRF 请求头 | 200，ended 表示本次退出的会话数，当前登录保留 |

账号限 4–20 位英文字母、数字或下划线。密码限 8–32 位，包含英文字母和数字，无空白且 UTF-8 编码最多 72 字节。数据库只保存 BCrypt 哈希，注册用户由数据库默认赋予 `USER` 角色。

JSON 响应包含 `code`、`message` 和 `data`。输入无效返回 400，未登录或登录失败返回 401，无权限或 CSRF 校验失败返回 403，账号或邮箱重复返回 409。后端通过 MyBatis-Plus 的 `AppUserMapper` 写入并查询用户。Spring Security 为后续接口预留了 `/api/editor/**` 和 `/api/admin/**` 权限规则，前者允许编辑和管理员，后者仅允许管理员。

## 账号安全

登录后从「我的星球 → 账号安全」、编辑资料页的「账号安全」或「隐私与设置 → 账号安全与修改密码」打开 `#/profile/security`。密码修改和个人资料保存互相独立。输入当前密码和两次新密码，确认后需要重新登录。注册和改密共用密码校验规则。改密失败不会退出登录。

后端从登录会话获取账号编号，用 MyBatis-Plus 仅更新 `app_user.password_hash`。无需新增字段。现有数据库连接用户需有此字段的更新权限。如果仍在使用旧的 33306 独立测试实例，可由该实例管理员执行以下授权。

```sql
GRANT UPDATE (password_hash) ON mbti.app_user TO 'planet_app'@'127.0.0.1';
```

会话管理适用于当前的单实例后端。同一浏览器的多个标签页通常共用一个登录会话。被退出的其他浏览器在下次访问受保护接口时收到 401。重启后端需要重新登录。

## 验收

- 在 `backend` 运行 `.\mvnw.cmd test`，测试使用独立的 H2 内存数据库。
- 在 `fronted` 运行 `npm.cmd run build`，执行 Vue 类型检查和生产构建。
- 用新账号完成注册、账号登录、刷新、退出、邮箱登录，并尝试重复注册。验证错误提示和未登录跳转。

# 序章 · 后台管理前端

Vue 3 + TypeScript + Vite + Element Plus，后台端口 9091，前端开发端口 5173。

## 启动

先在 IDEA 运行 `ManagementApplication`，确保数据库配置可用；再在终端运行：

```powershell
cd E:\learningproject\admin-web
npm run dev
```

访问 http://127.0.0.1:5173 。首次安装依赖时运行 `npm install`。

## 真实账号登录

登录始终调用后台 `POST /admin/login`，不再提供固定演示账号、密码或离线登录回退。前端提交 `{username,password}`，Vite 将 `/api` 代理至 `http://localhost:9091`。

后台查询 `sys_user.user_name`，使用 BCrypt 校验 `sys_user.password`，并要求 `status=0`、`del_flag=0`。数据库若存的是明文或其他算法的密码，需要通过安全的密码重置流程改成 BCrypt 哈希；本次未修改任何数据库账号和密码。不要把密码或哈希发到聊天中。

成功响应为 `Result`：`code=200`，`data` 包含 `token`、`username`、`nickName` 和以秒计的 `expiresIn`，不返回密码。用户名显示使用服务端响应，密码只用于本次请求，不写入浏览器持久存储。

Token 保存在 sessionStorage，请求层发送 `Authorization: Bearer ...`。登录请求不携带旧 Token。旧版本演示会话会被清除，需重新登录。路由守卫和客户端过期检查仅用于体验，真实身份及权限由后端验证。退出目前只清除本地会话，不代表服务端撤销已签发 JWT。

## 配置

`.env.example` 只包含 `VITE_API_BASE_URL=/api`。可以复制为 `.env.local` 调整地址；不再使用 `VITE_DEMO_MODE`。改环境变量需重启开发服务。`VITE_*` 会暴露到浏览器，不能写数据库密码或 JWT 签名密钥。

后台默认激活 `local`，通过 profile 分组同时加载 common 中的 `application-datasource.yml` 和 `application-common-local.yml`。需要确保数据库地址、账号、密码及 JWT Base64 密钥有效。生产配置须另外准备，不应将本地配置用于线上。前端本地代理避免跨域；部署时由 Nginx 等提供 `/api` 转发，并启用 HTTPS。

## 页面与范围

已有登录、工作台、管理员列表、角色分组和菜单权限页面。**本次只对接真实登录**；管理列表、统计和操作记录仍是明确标注的本地演示数据，新增、编辑、删除及授权写入暂不可用，需后续补充真实后台接口后接入。菜单树不会自动生成新的 Vue 页面。

管理员/菜单采用 `0正常、1停用`，角色采用 `1启用、0停用`，与当前表约定一致。前端隐藏按钮不能替代后端权限检查。

## 检查与构建

```powershell
npm run build
npm run test:auth
```

构建输出 `dist/`。认证存储测试使用 Node.js 22.18+ 或其他支持 TypeScript 类型擦除的版本（本次在 Node.js 26 验证），不需要额外测试框架。使用 hash 路由，生产环境无需配置路由 history 回退。

后端新增 `AdminServiceLoginTests`，使用模拟 Mapper 验证正确/错误密码、账号不存在、停用、删除、拒绝明文和输入边界，不连接或修改数据库。本次独立 JDK 17 编译和测试运行通过；本机 Maven reactor 测试在 common 类路径解析处失败，不能据此声称整个 Maven 工程构建已通过。

## 后端侧栏菜单
登录及刷新页面后请求 `GET /admin/menu`，携带 Bearer Token，按返回树显示 M/C 节点并按 orderNum 排序；F 按钮节点和 visible=1 节点不显示在导航。数据库 user/role/menu 路径分别映射到 /users、/roles、/menus。未知页面标为“未接入”，不会跳转到错误地址。请求失败显示重试入口，不恢复固定菜单。退出账号清空菜单并忽略旧请求结果。
本次仅接入侧栏和工作台快捷入口；列表数据仍为演示，未增加按钮权限及路由授权。菜单隐藏不能替代后端权限校验。

## 管理员分页列表
管理员页面已请求 `GET /admin?page=1&pageSize=6`，使用 data.records 和 data.total 展示真实管理员、角色及分页。支持刷新、加载和错误提示，不回退演示列表。当前后端 DTO 只有 page/pageSize，因此搜索与状态筛选暂不开放；新增、编辑、删除尚未对接。工作台统计、角色和菜单管理列表仍为演示数据。本次构建通过；本地 9091 未监听，尚未完成真实接口联调。

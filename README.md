## 电脑配件管理系统（Vue3 + Spring Boot，无数据库）

### 特点
- **前端**：Vue 3 + Vite + Element Plus
- **后端**：Spring Boot（REST API）
- **不使用数据库**：数据持久化到后端本地文件 `backend/data/parts.json`

### 启动后端
进入 `backend` 目录后运行（需要 JDK 17+ 与 Maven）：

```bash
mvn spring-boot:run
```

后端默认监听 `http://localhost:8080`。

### 启动前端
进入 `frontend` 目录后运行：

```bash
npm install
npm run dev
```

前端默认 `http://localhost:5173`，开发环境已在 `frontend/vite.config.js` 配置 `/api` 代理到后端。

### 数据文件说明
- 文件：`backend/data/parts.json`
- 你可以直接删除该文件或清空为 `[]` 来重置数据


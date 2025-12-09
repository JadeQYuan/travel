# 旅行管理系统

一个基于 Spring Boot 和 Vue 3 的旅行管理系统。

## 项目结构

```
travel/
├── backend/          # Spring Boot 后端项目
│   ├── src/
│   │   └── main/
│   │       ├── java/com/travel/
│   │       └── resources/
│   └── pom.xml
└── frontend/         # Vue 3 前端项目
    ├── src/
    │   ├── api/
    │   ├── views/
    │   ├── router/
    │   └── App.vue
    └── package.json
```

## 快速开始

### 后端启动

1. 进入后端目录
```bash
cd backend
```

2. 运行项目
```bash
mvn spring-boot:run
```

后端服务将在 http://localhost:8080 启动

### 前端启动

1. 进入前端目录
```bash
cd frontend
```

2. 安装依赖
```bash
npm install
```

3. 启动开发服务器
```bash
npm run dev
```

前端应用将在 http://localhost:3000 启动

## 功能特性

- ✅ 旅行记录的增删改查
- ✅ 旅行状态管理（计划中、进行中、已完成、已取消）
- ✅ 预算管理
- ✅ 日期范围管理
- ✅ 响应式UI设计
- ✅ RESTful API
- ✅ CORS跨域支持

## 技术栈

### 后端
- Spring Boot 3.2.0
- Spring Data JPA
- SQLite Database
- Lombok
- Maven

### 前端
- Vue 3
- Vite
- Vue Router
- Element Plus
- Axios

## 开发说明

### 数据库配置

项目使用 SQLite 数据库，数据库文件为 `travel.db`，位于后端项目根目录。

首次运行时会自动创建数据库文件和表结构，无需额外配置。

如需修改数据库文件路径，修改 `backend/src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:sqlite:your_path/travel.db
```

### API 代理配置

前端开发服务器已配置代理，将 `/api` 请求转发到后端服务器。

## 许可证

MIT


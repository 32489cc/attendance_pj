# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## 项目概述

考勤管理系统，前后端分离架构：
- **前端**：Vue 3 + Vite（`front/`）
- **后端**：Spring Boot 4.0.6 + Java 21（`back/pj/`）

## 常用命令

### 前端（在 `front/` 目录下）

```bash
npm install          # 安装依赖
npm run dev          # 启动开发服务器（http://localhost:3000）
npm run build        # 构建生产包
npm run preview      # 预览构建结果
```

### 后端（在 `back/pj/` 目录下）

```bash
./mvnw spring-boot:run          # 启动后端（http://localhost:8080）
./mvnw test                     # 运行所有测试
./mvnw test -Dtest=ClassName    # 运行单个测试类
./mvnw package                  # 打包
```

## 架构说明

### 前端架构

`front/src/` 结构：
- `api/index.js` — 所有 API 调用的唯一入口，按模块导出（`authApi`、`attendanceApi`、`leaveApi`、`messageApi`、`adminAttendanceApi`、`adminLeaveApi`、`adminMessageApi`）。axios 实例自动注入 JWT token，401 时自动跳转登录页。
- `stores/auth.js` — Pinia store，管理 token 和 user（持久化到 localStorage）。
- `router/index.js` — 路由守卫基于 `auth.isLoggedIn` 和 `user.role` 做 employee/admin 双角色鉴权。
- `views/` — 按角色分为 `employee/` 和 `admin/` 两个子目录，各自有独立的 Layout（`components/layouts/`）。
- `utils/export.js` — 导出报表工具（html2canvas + jsPDF）。

Vite 开发时将 `/api` 代理到 `http://localhost:8080`，生产部署需自行配置反向代理。

### 后端架构

目前仅有 Spring Boot 应用入口（`PjApplication.java`），Controller / Service / Repository 层尚未实现，需按照 `front/API_SPEC.md` 中定义的接口规范进行开发。

### 后端编码规范

- **配置文件**：一律使用 `application.yml`，不使用 `.properties`
- **方法注释**：每个方法前写单行 `//` 注释，说明该方法职责
- **变量注释**：在变量声明右侧写行内注释，如 `private long expirationMs; // Token 有效期（毫秒）`
- **命名**：变量和方法名使用驼峰（camelCase），类名使用 PascalCase

### API 规范

所有接口详见 `front/API_SPEC.md`，要点：
- 前缀：`/api`
- 认证：JWT Bearer Token（登录接口除外）
- 双角色：`employee`（普通员工）和 `admin`（管理员）
- 考勤状态枚举：`normal` | `late` | `early` | `late-early` | `absent` | `leave` | `holiday` | `weekend`
- 请假类型枚举：`annual` | `sick` | `personal` | `marriage` | `bereavement` | `compensatory` | `other`
- 统一错误格式：`{ "message": "...", "code": 400 }`

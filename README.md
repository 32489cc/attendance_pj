# 考勤管理系统

前后端分离的企业考勤管理系统，支持员工打卡、请假申请、消息通知，以及管理员的考勤统计与人员管理。

## 技术栈

| 层 | 技术 |
|---|---|
| 前端 | Vue 3 + Vite 5、Element Plus、Pinia、Vue Router 4、vue-i18n、ECharts、axios |
| 后端 | Spring Boot 4.0.6、Java 21、MyBatis、JJWT 0.12.5、Lombok |
| 数据库 | MySQL 8.0（Docker） |
| 认证 | JWT Bearer Token |

## 项目结构

```
project/
├── front/              # Vue 3 前端
│   ├── src/
│   │   ├── api/        # API 调用统一入口（axios）
│   │   ├── stores/     # Pinia 状态管理（auth、locale）
│   │   ├── router/     # 路由与角色守卫
│   │   ├── views/
│   │   │   ├── employee/  # 员工端页面
│   │   │   └── admin/     # 管理员端页面
│   │   ├── components/    # 公共组件（Layout、LanguageSwitcher）
│   │   ├── locales/       # i18n（中文、英文、日文）
│   │   └── utils/         # 导出工具（html2canvas + jsPDF）
│   └── API_SPEC.md     # 前后端接口规范
├── back/pj/            # Spring Boot 后端
│   └── src/main/
│       ├── java/.../
│       │   ├── controller/  # REST 控制器
│       │   ├── service/     # 业务逻辑（接口 + impl）
│       │   ├── mapper/      # MyBatis Mapper
│       │   ├── entity/      # JPA 实体
│       │   ├── dto/         # 请求 / 响应 DTO
│       │   ├── security/    # JWT 工具与拦截器
│       │   └── config/      # Spring 配置
│       └── resources/
│           ├── application.yml
│           └── db/          # 初始化 SQL（01～06 按序执行）
├── mysql/              # MySQL 字符集配置
└── docker-compose.yml  # MySQL 容器
```

## 快速启动

### 前提条件

- Node.js 18+
- Java 21
- Docker & Docker Compose

### 1. 启动数据库

```bash
docker-compose up -d
```

MySQL 将在 `localhost:3306` 启动，并自动执行 `back/pj/src/main/resources/db/` 下的初始化 SQL。

### 2. 启动后端

```bash
cd back/pj
./mvnw spring-boot:run
# 监听 http://localhost:8080
```

### 3. 启动前端

```bash
cd front
npm install
npm run dev
# 监听 http://localhost:3000
```

前端开发服务器会将 `/api` 请求代理到 `http://localhost:8080`。

## 功能模块

### 员工端

- 考勤打卡（上班 / 下班）、查看今日状态
- 月度考勤记录查看与 PDF 导出
- 请假申请与申请记录
- 站内消息

### 管理员端

- 员工考勤列表与统计图表
- 请假审批
- 员工档案管理（基本信息、技能、项目、资质）
- 站内消息管理

## API 规范

详见 [`front/API_SPEC.md`](front/API_SPEC.md)。

- 接口前缀：`/api`
- 认证：`Authorization: Bearer <token>`（登录接口除外）
- 角色：`employee` / `admin`
- 考勤状态：`normal` | `late` | `early` | `late-early` | `absent` | `leave` | `holiday` | `weekend`
- 请假类型：`annual` | `sick` | `personal` | `marriage` | `bereavement` | `compensatory` | `other`
- 错误格式：`{ "message": "...", "code": 400 }`

## 数据库

| 参数 | 值 |
|---|---|
| Host | localhost:3306 |
| Database | attendance_db |
| User | admin |
| Password | admin |

> **注意**：生产环境请修改 `application.yml` 中的数据库密码和 JWT Secret。

## 国际化

前端支持三种语言，可通过右上角语言切换器切换：

- 简体中文（zh-CN）
- 英文（en）
- 日文（ja）

## 常用命令

```bash
# 前端
npm run build      # 构建生产包
npm run preview    # 预览构建结果

# 后端
./mvnw test        # 运行测试
./mvnw package     # 打包为 JAR
```

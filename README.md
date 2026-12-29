# 计算机学科在线作业系统（Online Homework System）

面向高校计算机类课程的教学作业平台，覆盖「教师发布作业 — 学生在线提交 — 教师批改评分 — 成绩统计分析」的完整业务闭环，支持管理员、教师、学生三类角色，前后端分离开发并整体部署在 Docker 中。

- 课程：Java Web 应用（2026-2027 学年第一学期课程设计）
- 题目：计算机学科在线作业系统
- 技术栈：Spring Boot 4.1.4 + Vue 3 + MySQL 8.0 + Nginx + Docker Compose

---

## 一、技术栈

| 层次 | 选型 |
| --- | --- |
| 后端框架 | Spring Boot 4.1.4（Spring Framework 7、Jakarta EE 11、Tomcat 11） |
| 运行环境 | JDK 21 |
| 持久层 | MyBatis 4.1.0（Mapper 接口 + XML 映射）、HikariCP 连接池 |
| 数据库 | MySQL 8.0（utf8mb4） |
| 鉴权 | JWT（jjwt 0.12.6）+ BCrypt 密码加密 + 拦截器统一校验 |
| 前端框架 | Vue 3.5（组合式 API）+ Vite 7 |
| 组件库 | Element Plus 2.9 + @element-plus/icons-vue |
| 状态与路由 | Pinia 3 + Vue Router 4 |
| 图表 | ECharts 5 |
| 部署 | Docker / Docker Compose（MySQL + Spring Boot + Nginx） |

## 二、功能清单

### 管理员

- 用户管理：学生 / 教师 / 管理员的新增、编辑、停用、删除、密码重置
- 专业管理：专业所属学院、专业代码、简介的维护，统计班级与学生数
- 班级管理：班级、年级、所属专业、班主任维护
- 全局统计：学生数、教师数、课程数、作业数、提交量、待批改量、平均分、提交率

### 教师

- 课程管理：新建课程、绑定授课班级（自动同步选课名单）、查看选课学生
- 作业管理：草稿 → 发布 → 截止 三态流转，支持附件、满分、截止时间设置
- 作业批改：按作业查看提交列表，打分 + 评语，支持退回重做；迟交自动识别
- 成绩统计：单次作业的平均分、最高分、最低分、及格率、迟交人数、分数段分布柱状图
- 成绩导出：一键导出 CSV（UTF-8 BOM，Excel 可直接打开）
- 通知公告：发布课程公告或全院公告，支持置顶

### 学生

- 我的作业：按课程查看作业、截止时间、提交状态与得分
- 在线提交：文字内容 + 附件上传，截止前可覆盖提交，已批改不可修改
- 我的提交：查看历史提交、得分与教师评语
- 通知公告：只看到全院公告与本人所选课程的公告

## 三、目录结构

```
online-homework-system/
├── backend/                     # Spring Boot 后端
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/jxust/onlinehw/
│       │   ├── OnlineHomeworkApplication.java
│       │   ├── common/          # 统一响应、分页、异常、登录上下文
│       │   ├── config/          # JWT、拦截器、跨域与静态资源配置
│       │   ├── controller/      # 表现层（9 个 Controller）
│       │   ├── dto/             # 请求/响应对象
│       │   ├── entity/          # 实体
│       │   ├── mapper/          # 持久层接口
│       │   └── service/         # 业务层
│       └── resources/
│           ├── application.yml
│           └── mapper/          # MyBatis XML（8 个映射文件）
├── frontend/                    # Vue 3 前端
│   ├── package.json
│   ├── vite.config.js
│   └── src/
│       ├── api/                 # axios 封装与接口定义
│       ├── layouts/             # 主框架布局
│       ├── router/              # 路由与角色守卫
│       ├── stores/              # Pinia 用户状态
│       ├── styles/
│       └── views/               # 页面（含 admin 子目录）
├── sql/
│   ├── 01_schema.sql            # 建表脚本（9 张表）
│   └── 02_data.sql             # 测试数据（46 用户 / 7 课程 / 20 作业 / 216 提交）
├── deploy/
│   ├── docker-compose.yml
│   ├── backend.Dockerfile
│   ├── frontend.Dockerfile
│   └── nginx.conf
├── docs/
│   ├── AI使用说明与对话记录.md
│   └── screenshots/             # 运行截图
└── README.md
```

## 四、快速开始

### 方式一：Docker 一键部署（推荐）

```bash
cd deploy
docker compose up -d --build
```

容器启动后：

- 前端访问地址：http://localhost
- 后端接口地址：http://localhost:8080/api
- MySQL：localhost:3310（root / 123456）

首次启动会自动执行 `sql/01_schema.sql` 与 `sql/02_data.sql` 完成建库建表与测试数据装载。停止与清理：

```bash
docker compose down          # 停止容器
docker compose down -v       # 停止并删除数据卷（重新初始化数据库）
```

### 方式二：本地开发

```bash
# 1. 初始化数据库
mysql -uroot -p < sql/01_schema.sql
mysql -uroot -p < sql/02_data.sql

# 2. 启动后端（默认连接 localhost:3306，可用环境变量覆盖）
cd backend
mvn spring-boot:run
# 或 java -jar target/online-homework.jar

# 3. 启动前端
cd frontend
npm install
npm run dev        # http://localhost:5173 ，/api 已代理到 8080
```

## 五、演示账号

| 角色 | 账号 | 密码 | 说明 |
| --- | --- | --- | --- |
| 管理员 | admin | 123456 | 全局管理 |
| 教师 | liutingcang | 123456 | 刘廷苍，讲授数据结构、Java Web 应用开发 |
| 教师 | zhangwei | 123456 | 张伟，讲授数据库系统原理、软件工程 |
| 学生 | s1120245703 | 123456 | 周满娇，24软件开发4班 |

其余教师账号：`lina`、`wangqiang`、`chenjing`；学生账号规则为 `s + 学号`。

## 六、主要接口

| 模块 | 方法与路径 | 说明 |
| --- | --- | --- |
| 认证 | POST /api/auth/login | 登录获取 JWT |
| 认证 | GET /api/auth/me | 获取当前用户 |
| 认证 | PUT /api/auth/password | 修改密码 |
| 用户 | GET /api/users | 分页查询用户（角色/关键字/班级过滤） |
| 用户 | POST/PUT/DELETE /api/users | 用户增改删 |
| 组织 | GET/POST /api/majors、/api/classes | 专业、班级维护 |
| 课程 | GET /api/courses | 按角色返回我的课程/全部课程 |
| 课程 | POST/PUT/DELETE /api/courses | 课程维护并同步选课名单 |
| 作业 | GET /api/assignments | 作业分页查询（教师/学生视角不同） |
| 作业 | POST /api/assignments | 新建作业（草稿） |
| 作业 | PUT /api/assignments/{id}/publish | 发布作业 |
| 作业 | POST /api/assignments/{id}/submit | 学生提交作业 |
| 批改 | GET /api/assignments/{id}/submissions | 查看提交列表 |
| 批改 | PUT /api/submissions/{id}/grade | 打分与评语 |
| 统计 | GET /api/stats/overview | 首页概览（按角色） |
| 统计 | GET /api/assignments/{id}/stats | 单次作业成绩统计 |
| 导出 | GET /api/assignments/{id}/export | 导出成绩 CSV |
| 公告 | GET/POST/DELETE /api/notices | 公告查询与发布 |

## 七、说明

- 统一响应格式：`{ "code": 200, "message": "操作成功", "data": ... }`，401 表示未登录或凭证失效，403 表示越权。
- 附件上传存放在容器内 `/app/uploads`，通过卷 `upload-data` 持久化，访问路径为 `/files/**`。
- AI 使用情况见 [docs/AI使用说明与对话记录.md](docs/AI使用说明与对话记录.md)。

# FreeImg2

FreeImg2 是一个基于 Vue 3 + Spring Boot 的 AI 图片生成平台，包含图片生成、图片编辑、公开画廊、提示词模板、资源管理、聊天和后台管理等功能。

## 功能特性

- AI 图片生成与图片编辑任务
- 图片公开/私有切换、画廊展示、详情页和点赞
- 用户注册、登录、审批、封禁和邀请码
- 管理后台统计、用户管理、邀请码管理、提示词模板管理和站点配置
- 聊天页面，支持流式响应
- Docker Compose 一键构建前后端与 webchat2api 服务

## 系统截图

![系统截图 1](https://picgo.19991029.xyz/20260611131735929.png)

![系统截图 2](https://picgo.19991029.xyz/20260611131805187.png)

## 技术栈

### 前端

- Vue 3
- Vite
- Pinia
- Vue Router
- Tailwind CSS
- Axios

### 后端

- Java 21
- Spring Boot 3
- MyBatis-Plus
- MySQL
- Redis
- Sa-Token
- LangChain4j

## 目录结构

```text
freeimg2/
├── backend/              # Spring Boot 后端
├── frontend/             # Vue 前端
├── docker-compose.yml    # Docker Compose 示例配置
├── pom.xml               # Maven 父工程
└── README.md
```

## 环境要求

- JDK 21+
- Maven 3.9+
- Node.js 22+
- pnpm
- MySQL 8+
- Redis 6+
- Docker / Docker Compose（可选）

## 配置说明

仓库中的配置只保留示例值。部署前请复制 `.env.example` 为 `.env`，再替换为自己的真实值；不要把真实密码、域名、API Key 或私钥提交到公开仓库。

常用环境变量：

| 变量 | 说明 | 示例 |
| --- | --- | --- |
| `MYSQL_URL` | MySQL JDBC 地址 | `jdbc:mysql://localhost:3306/freeimg2?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=UTF-8` |
| `MYSQL_USER` | MySQL 用户名 | `freeimg` |
| `MYSQL_PASSWORD` | MySQL 密码 | `change-me-db-password` |
| `REDIS_HOST` | Redis 主机 | `localhost` |
| `REDIS_PORT` | Redis 端口 | `6379` |
| `API_BASE_URL` | 图片/聊天 API 服务地址 | `http://localhost:83` |
| `API_KEY` | 图片/聊天 API Key | `change-me-api-key` |
| `IMAGE_BASE_URL` | 对外访问图片的基础地址 | `https://example.com` |
| `TURNSTILE_SECRET_KEY` | Cloudflare Turnstile 后端密钥，可留空关闭校验 | 空字符串 |
| `TURNSTILE_SITE_KEY` | Cloudflare Turnstile 前端 site key，可留空不加载组件 | 空字符串 |

## 初始化数据库

执行后端 SQL 初始化表结构：

```bash
mysql -u root -p < backend/src/main/resources/schema.sql
```

第一个注册的用户会自动成为管理员，后续用户默认需要管理员审批；也可以通过管理员后台生成邀请码，让新用户注册后自动通过审批。

## 本地开发

### 启动后端

```bash
cd backend
mvn spring-boot:run
```

后端默认监听 `http://localhost:8080`。

### 启动前端

```bash
cd frontend
pnpm install
pnpm dev
```

前端默认监听 `http://localhost:5173`，开发环境会把 `/api` 代理到 `http://localhost:8080`。

## Docker Compose 部署

复制环境变量模板：

```bash
cp .env.example .env
```

然后按需修改 `.env` 中的数据库地址、Redis 地址、API Key、图片访问域名、端口和本地挂载路径。

启动：

```bash
docker compose up -d --build
```

默认端口：

- 前端：`http://localhost:8088`
- webchat2api：`http://localhost:83`
- 后端容器内部端口：`8080`，由前端 Nginx 通过服务名代理访问

## Docker Hub 镜像部署（推荐）

本项目通过 GitHub Actions 自动构建并推送 Docker 镜像到 Docker Hub，无需本地构建。

### 前置条件

1. Fork 或 clone 本仓库到 GitHub
2. 在 GitHub 仓库 Settings → Secrets and variables → Actions 中配置：

**Variables：**
| 名称 | 说明 |
|---|---|
| `DOCKERHUB_USERNAME` | Docker Hub 用户名 |

**Secrets：**
| 名称 | 说明 |
|---|---|
| `DOCKERHUB_TOKEN` | Docker Hub Access Token |

3. 推送代码到 `main` 分支后，GitHub Actions 会自动构建并推送镜像：
   - `${DOCKERHUB_USERNAME}/freeimg2-backend:latest`
   - `${DOCKERHUB_USERNAME}/freeimg2-frontend:latest`

### 服务器部署

```bash
# 1. 拉取配置文件
curl -O https://raw.githubusercontent.com/YOUR_USERNAME/freeimg2/main/docker-compose.image.yml
curl -O https://raw.githubusercontent.com/YOUR_USERNAME/freeimg2/main/.env.example
cp .env.example .env

# 2. 修改 .env
#    - DOCKERHUB_USERNAME：你的 Docker Hub 用户名
#    - MYSQL_URL / MYSQL_USER / MYSQL_PASSWORD：数据库连接信息
#    - REDIS_HOST / REDIS_PORT：Redis 连接信息
#    - API_BASE_URL / API_KEY：AI 接口地址和密钥
#    - IMAGE_BASE_URL：图片对外访问域名

# 3. 启动服务
docker compose -f docker-compose.image.yml up -d

# 4. 查看日志
docker compose -f docker-compose.image.yml logs -f

# 5. 更新到最新版本
docker compose -f docker-compose.image.yml pull
docker compose -f docker-compose.image.yml up -d
```

默认端口与本地构建一致：

- 前端：`http://localhost:8088`
- webchat2api：`http://localhost:83`

## 安全提醒

- 公开仓库前请确认 Git 历史中没有提交过真实密钥、密码、域名或证书。
- 如果历史提交中可能包含敏感信息，建议创建一个不含历史记录的新初始提交后再推送。
- 即使删除了 Git 历史，也应轮换已经暴露过的密码、API Key、Turnstile key 和其他凭据。
- `.env`、`.env.*` 已被忽略；如果需要提供配置模板，请使用 `.env.example`。

## 常用命令

```bash
# 前端构建
cd frontend && pnpm build

# 后端打包
cd backend && mvn clean package

# Docker 构建并启动
docker compose up -d --build
```

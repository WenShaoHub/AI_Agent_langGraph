# AI智能体聊天网站（架构升级版）

基于微服务架构的AI聊天网站，采用前后端分离+独立AI服务的分层架构。

## 系统架构

```
┌─────────────────┐    ┌──────────────────┐    ┌─────────────────┐    ┌──────────────┐
│   Web前端       │    │  业务服务层      │    │  AI服务层       │    │  基础设施层  │
│  Vue3           │◄──►│  Spring Boot     │◄──►│  FastAPI        │◄──►│  MySQL       │
│                 │    │  (Java 21)       │    │  + LangGraph    │    │              │
└─────────────────┘    └──────────────────┘    └─────────────────┘    └──────────────┘
                                                                ▲
                                                                │
                                                        ┌─────▼──────┐
                                                        │ LangFuse   │
                                                        │ (观测平台) │
                                                        └────────────┘
```

## 技术栈

- **前端**: Vue3 + Pinia + Axios + Element Plus
- **业务层**: Spring Boot 3.x + Java 21 + Spring Data JPA + MySQL Driver
- **AI层**: FastAPI + LangGraph + LangChain + OpenAI API
- **基础设施**: MySQL 8.0 + LangFuse 2.x
- **部署**: Docker + Docker Compose

## 快速开始

### 前置要求

- Docker & Docker Compose
- OpenAI API Key（可选，用于AI对话）

### 1. 配置环境变量

创建 `.env` 文件（可选，用于配置OpenAI和LangFuse）：

```bash
# OpenAI API配置
OPENAI_API_KEY=your-openai-api-key-here

# LangFuse配置（首次运行后从LangFuse界面获取）
LANGFUSE_PUBLIC_KEY=pk-xxx
LANGFUSE_SECRET_KEY=sk-xxx
LANGFUSE_HOST=http://localhost:3000
```

### 2. 启动服务

```bash
# 启动所有服务
docker-compose up -d

# 查看服务状态
docker-compose ps

# 查看日志
docker-compose logs -f
```

### 3. 访问应用

- **前端**: http://localhost
- **后端API**: http://localhost:8080
- **AI服务**: http://localhost:8000
- **LangFuse**: http://localhost:3000

### 4. 首次使用LangFuse

1. 访问 http://localhost:3000
2. 注册账号（首次访问会自动创建）
3. 在设置中获取 Public Key 和 Secret Key
4. 更新 `.env` 文件中的 `LANGFUSE_PUBLIC_KEY` 和 `LANGFUSE_SECRET_KEY`
5. 重启AI服务：`docker-compose restart ai-service`

## 项目结构

```
AI_Agent_langGraph/
├── frontend/              # Vue3前端
│   ├── src/
│   │   ├── components/    # 组件
│   │   ├── stores/       # Pinia状态管理
│   │   └── api/          # API调用
│   ├── Dockerfile
│   └── package.json
├── backend/               # Spring Boot业务层
│   ├── src/main/java/
│   │   └── com/aichat/
│   │       ├── controller/  # REST API
│   │       ├── service/      # 业务逻辑
│   │       ├── entity/       # 实体类
│   │       └── repository/  # 数据访问
│   ├── Dockerfile
│   └── pom.xml
├── ai-service/            # FastAPI AI服务
│   ├── main.py            # FastAPI应用
│   ├── langgraph_agent.py # LangGraph Agent
│   ├── Dockerfile
│   └── requirements.txt
├── infra/                 # 基础设施配置
│   └── sql/
│       └── init.sql       # 数据库初始化脚本
├── docker-compose.yml     # Docker编排配置
└── README.md
```

## 核心功能

### 1. 对话流程

```
用户发送消息 → Vue3前端 → Spring Boot → FastAPI → LangGraph处理 → 
LLM生成回复 → 返回Spring Boot → 存储数据库 → 返回前端展示
```

### 2. API接口

#### 创建会话
```bash
POST /api/conversations
{
  "userId": "default_user",
  "title": "新对话"
}
```

#### 发送消息
```bash
POST /api/conversations/{id}/messages
{
  "content": "你好"
}
```

#### 获取消息历史
```bash
GET /api/conversations/{id}/messages
```

### 3. 数据库表结构

- `conversations`: 会话表
- `chat_messages`: 消息表

## 开发说明

### 本地开发（不使用Docker）

#### 前端开发
```bash
cd frontend
npm install
npm run dev
```

#### 后端开发
```bash
cd backend
mvn spring-boot:run
```

#### AI服务开发
```bash
cd ai-service
pip install -r requirements.txt
uvicorn main:app --reload --host 0.0.0.0 --port 8000
```

### 构建镜像

```bash
# 构建所有服务
docker-compose build

# 构建特定服务
docker-compose build frontend
docker-compose build backend
docker-compose build ai-service
```

## 配置说明

### MySQL配置

默认配置（可在 `docker-compose.yml` 中修改）：
- 数据库名: `ai_chat_db`
- 用户名: `aichat`
- 密码: `aichat123`
- 端口: `3306`

### LangFuse配置

1. 首次启动后访问 http://localhost:3000
2. 注册并登录
3. 在 Settings → API Keys 中创建密钥
4. 将密钥配置到环境变量中

### OpenAI配置

如果没有配置 `OPENAI_API_KEY`，AI服务会返回提示信息，不会调用实际的LLM。

## 故障排查

### 1. 服务无法启动

```bash
# 查看所有服务日志
docker-compose logs

# 查看特定服务日志
docker-compose logs backend
docker-compose logs ai-service
```

### 2. 数据库连接失败

检查MySQL服务是否正常：
```bash
docker-compose ps mysql
docker-compose logs mysql
```

### 3. AI服务调用失败

- 检查 `OPENAI_API_KEY` 是否配置正确
- 检查网络连接
- 查看AI服务日志：`docker-compose logs ai-service`

### 4. 前端无法连接后端

- 检查后端服务是否运行：`docker-compose ps backend`
- 检查端口是否被占用
- 查看nginx配置是否正确

## MVP边界说明

**包含功能**:
- ✅ 基础对话功能
- ✅ 消息持久化
- ✅ LangFuse基础追踪
- ✅ 微服务架构

**不包含功能**:
- ❌ 用户认证
- ❌ 多轮上下文记忆（仅传递历史消息）
- ❌ 流式响应
- ❌ 高级LangGraph工作流
- ❌ 多AI模型路由

## 后续扩展方向

1. **用户系统**: 添加用户认证和授权
2. **流式响应**: 实现WebSocket流式输出
3. **多模型支持**: 支持切换不同的LLM提供商
4. **高级工作流**: 实现更复杂的LangGraph对话流程
5. **消息搜索**: 添加对话历史搜索功能
6. **文件上传**: 支持图片、文档等多媒体消息

## 许可证

MIT License

## 贡献

欢迎提交Issue和Pull Request！

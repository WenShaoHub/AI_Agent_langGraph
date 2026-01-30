# 快速启动指南

## 一键启动

```bash
# 1. 克隆或进入项目目录
cd AI_Agent_langGraph

# 2. 启动所有服务（首次启动会自动构建镜像）
docker-compose up -d

# 3. 查看服务状态
docker-compose ps

# 4. 查看日志（可选）
docker-compose logs -f
```

## 访问服务

启动成功后，访问以下地址：

- **前端界面**: http://localhost
- **后端API**: http://localhost:8080/api/conversations
- **AI服务健康检查**: http://localhost:8000/health
- **LangFuse**: http://localhost:3000

## 配置OpenAI（可选）

如果需要使用真实的AI对话功能：

1. 获取OpenAI API Key: https://platform.openai.com/api-keys
2. 创建 `.env` 文件（参考 `.env.example`）
3. 添加配置：
   ```bash
   OPENAI_API_KEY=sk-your-api-key-here
   ```
4. 重启AI服务：
   ```bash
   docker-compose restart ai-service
   ```

## 配置LangFuse（可选）

1. 访问 http://localhost:3000
2. 首次访问会提示注册账号
3. 注册后进入 Settings → API Keys
4. 创建新的API Key，复制 Public Key 和 Secret Key
5. 更新 `.env` 文件：
   ```bash
   LANGFUSE_PUBLIC_KEY=pk-xxx
   LANGFUSE_SECRET_KEY=sk-xxx
   LANGFUSE_HOST=http://localhost:3000
   ```
6. 重启AI服务：
   ```bash
   docker-compose restart ai-service
   ```

## 停止服务

```bash
# 停止所有服务（保留数据）
docker-compose stop

# 停止并删除容器（保留数据卷）
docker-compose down

# 停止并删除所有数据（谨慎使用）
docker-compose down -v
```

## 常见问题

### 1. 端口被占用

如果端口被占用，可以修改 `docker-compose.yml` 中的端口映射：
- 前端: `80:80` → `8081:80`
- 后端: `8080:8080` → `8082:8080`
- AI服务: `8000:8000` → `8001:8000`
- LangFuse: `3000:3000` → `3001:3000`

### 2. 服务启动失败

查看具体服务日志：
```bash
# 查看所有日志
docker-compose logs

# 查看特定服务日志
docker-compose logs backend
docker-compose logs ai-service
docker-compose logs mysql
```

### 3. 数据库连接失败

确保MySQL服务已启动：
```bash
docker-compose ps mysql
docker-compose logs mysql
```

### 4. 前端无法连接后端

检查后端服务是否正常运行：
```bash
curl http://localhost:8080/api/conversations
```

如果返回404或连接错误，检查后端日志：
```bash
docker-compose logs backend
```

## 开发模式

### 前端开发（热重载）

```bash
cd frontend
npm install
npm run dev
```

前端将在 http://localhost:5173 运行（需要配置代理到后端）

### 后端开发

```bash
cd backend
mvn spring-boot:run
```

### AI服务开发

```bash
cd ai-service
pip install -r requirements.txt
uvicorn main:app --reload --host 0.0.0.0 --port 8000
```

## 测试API

### 创建会话
```bash
curl -X POST http://localhost:8080/api/conversations \
  -H "Content-Type: application/json" \
  -d '{"userId": "test_user", "title": "测试对话"}'
```

### 发送消息
```bash
curl -X POST http://localhost:8080/api/conversations/1/messages \
  -H "Content-Type: application/json" \
  -d '{"content": "你好"}'
```

### 获取消息历史
```bash
curl http://localhost:8080/api/conversations/1/messages
```

from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel
from typing import List, Optional
import os
from dotenv import load_dotenv
from langgraph_agent import create_agent
from langfuse.decorators import langfuse_context, observe
from langfuse import Langfuse

load_dotenv()

# 初始化LangFuse
langfuse = None
try:
    public_key = os.getenv("LANGFUSE_PUBLIC_KEY")
    secret_key = os.getenv("LANGFUSE_SECRET_KEY")
    host = os.getenv("LANGFUSE_HOST", "http://langfuse:3000")
    
    if public_key and secret_key:
        langfuse = Langfuse(
            public_key=public_key,
            secret_key=secret_key,
            host=host
        )
        print(f"LangFuse初始化成功: {host}")
    else:
        print("警告: LangFuse密钥未配置，将跳过追踪")
except Exception as e:
    print(f"LangFuse初始化失败: {e}")

app = FastAPI(title="AI Chat Service", version="1.0.0")

# CORS配置
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# 请求/响应模型
class Message(BaseModel):
    role: str
    content: str

class ChatCompletionsRequest(BaseModel):
    messages: List[Message]
    session_id: str

class ChatCompletionsResponse(BaseModel):
    reply: str
    trace_id: str

@app.get("/health")
def health_check():
    return {"status": "ok"}

@app.post("/ai/chat/completions", response_model=ChatCompletionsResponse)
@observe()
def chat_completions(request: ChatCompletionsRequest):
    """
    AI对话接口
    接收消息列表，通过LangGraph处理，返回AI回复
    """
    try:
        # 获取当前trace ID
        trace_id = langfuse_context.get_current_trace_id()
        
        # 调用LangGraph Agent处理对话
        agent = create_agent()
        
        # 将消息转换为LangChain消息格式
        from langchain_core.messages import HumanMessage, AIMessage
        
        langchain_messages = []
        for msg in request.messages:
            if msg.role == "user":
                langchain_messages.append(HumanMessage(content=msg.content))
            elif msg.role == "assistant":
                langchain_messages.append(AIMessage(content=msg.content))
        
        if not langchain_messages:
            raise HTTPException(status_code=400, detail="消息列表为空")
        
        # 执行Agent处理
        result = agent.invoke({
            "messages": langchain_messages
        })
        
        # 提取AI回复（最后一条消息应该是AI的回复）
        final_messages = result.get("messages", [])
        if not final_messages:
            raise HTTPException(status_code=500, detail="AI服务未返回消息")
        
        # 获取最后一条AI消息
        ai_reply = ""
        for msg in reversed(final_messages):
            if isinstance(msg, AIMessage):
                ai_reply = msg.content
                break
        
        if not ai_reply:
            ai_reply = str(final_messages[-1].content) if hasattr(final_messages[-1], 'content') else str(final_messages[-1])
        
        return ChatCompletionsResponse(
            reply=ai_reply,
            trace_id=trace_id or "unknown"
        )
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"AI服务处理失败: {str(e)}")

if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="0.0.0.0", port=8000)

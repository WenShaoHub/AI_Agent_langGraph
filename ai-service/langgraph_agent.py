"""
LangGraph Agent实现
使用LangGraph构建简单的对话流程
"""
from typing import TypedDict, Annotated
from langgraph.graph import StateGraph, END
from langchain_openai import ChatOpenAI
from langchain_core.messages import HumanMessage, AIMessage, BaseMessage
from langfuse.decorators import observe
import os

class AgentState(TypedDict):
    messages: Annotated[list[BaseMessage], "对话消息列表"]

@observe()
def call_llm(state: AgentState) -> AgentState:
    """
    调用LLM生成回复
    """
    # 获取OpenAI API Key
    api_key = os.getenv("OPENAI_API_KEY")
    if not api_key:
        # 如果没有配置OpenAI，返回默认回复
        error_msg = AIMessage(content="抱歉，AI服务未配置。请设置OPENAI_API_KEY环境变量。")
        return {
            "messages": state["messages"] + [error_msg]
        }
    
    try:
        # 初始化LLM
        llm = ChatOpenAI(
            model="gpt-3.5-turbo",
            temperature=0.7,
            api_key=api_key
        )
        
        # 调用LLM（LangChain会自动处理消息格式）
        response = llm.invoke(state["messages"])
        
        # 返回新的消息列表
        return {
            "messages": state["messages"] + [response]
        }
    except Exception as e:
        error_msg = AIMessage(content=f"LLM调用失败: {str(e)}")
        return {
            "messages": state["messages"] + [error_msg]
        }

def create_agent():
    """
    创建LangGraph Agent
    定义简单的对话流程：用户输入 -> LLM处理 -> 返回回复
    """
    # 创建状态图
    workflow = StateGraph(AgentState)
    
    # 添加节点
    workflow.add_node("llm", call_llm)
    
    # 定义流程
    workflow.set_entry_point("llm")
    workflow.add_edge("llm", END)
    
    # 编译图
    app = workflow.compile()
    
    return app

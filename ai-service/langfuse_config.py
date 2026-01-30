"""
LangFuse配置初始化
"""
import os
from langfuse import Langfuse

def init_langfuse():
    """
    初始化LangFuse客户端
    """
    public_key = os.getenv("LANGFUSE_PUBLIC_KEY")
    secret_key = os.getenv("LANGFUSE_SECRET_KEY")
    host = os.getenv("LANGFUSE_HOST", "http://localhost:3000")
    
    if public_key and secret_key:
        return Langfuse(
            public_key=public_key,
            secret_key=secret_key,
            host=host
        )
    else:
        print("警告: LangFuse配置未设置，将使用默认配置")
        return None

# 全局LangFuse实例
langfuse_client = init_langfuse()

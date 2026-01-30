import { defineStore } from 'pinia'
import { ref } from 'vue'
import api from '../api'

export const useChatStore = defineStore('chat', () => {
  const conversationId = ref(null)
  const messages = ref([])

  // 初始化会话
  const initConversation = async () => {
    try {
      const response = await api.createConversation({
        userId: 'default_user',
        title: '新对话'
      })
      conversationId.value = response.data.id
      return response.data
    } catch (error) {
      console.error('创建会话失败:', error)
      throw new Error('创建会话失败')
    }
  }

  // 加载历史消息
  const loadMessages = async () => {
    if (!conversationId.value) {
      await initConversation()
    }
    
    try {
      const response = await api.getMessages(conversationId.value)
      messages.value = response.data.map(msg => ({
        role: msg.role,
        content: msg.content,
        createdAt: msg.createdAt
      }))
    } catch (error) {
      console.error('加载消息失败:', error)
      throw new Error('加载消息失败')
    }
  }

  // 发送消息
  const sendMessage = async (content) => {
    if (!conversationId.value) {
      await initConversation()
    }

    try {
      const response = await api.sendMessage(conversationId.value, { content })
      
      // 添加用户消息
      messages.value.push({
        role: response.data.userMessage.role,
        content: response.data.userMessage.content,
        createdAt: response.data.userMessage.createdAt
      })
      
      // 添加AI回复
      messages.value.push({
        role: response.data.aiMessage.role,
        content: response.data.aiMessage.content,
        createdAt: response.data.aiMessage.createdAt
      })
    } catch (error) {
      console.error('发送消息失败:', error)
      throw new Error(error.response?.data?.message || '发送消息失败')
    }
  }

  // 清空消息
  const clearMessages = () => {
    messages.value = []
    conversationId.value = null
  }

  return {
    conversationId,
    messages,
    initConversation,
    loadMessages,
    sendMessage,
    clearMessages
  }
})

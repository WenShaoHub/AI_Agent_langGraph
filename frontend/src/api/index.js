import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 60000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器
api.interceptors.request.use(
  config => {
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器
api.interceptors.response.use(
  response => {
    return response
  },
  error => {
    if (error.response) {
      const message = error.response.data?.message || error.response.data?.detail || '请求失败'
      return Promise.reject(new Error(message))
    } else if (error.request) {
      return Promise.reject(new Error('网络错误，请检查服务是否启动'))
    } else {
      return Promise.reject(error)
    }
  }
)

export default {
  // 创建会话
  createConversation(data) {
    return api.post('/conversations', data)
  },

  // 获取会话
  getConversation(id) {
    return api.get(`/conversations/${id}`)
  },

  // 发送消息
  sendMessage(conversationId, data) {
    return api.post(`/conversations/${conversationId}/messages`, data)
  },

  // 获取消息列表
  getMessages(conversationId) {
    return api.get(`/conversations/${conversationId}/messages`)
  }
}

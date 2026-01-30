<template>
  <div class="chat-window">
    <div class="chat-messages" ref="messagesContainer">
      <div v-if="loading && messages.length === 0" class="loading-container">
        <el-icon class="is-loading"><Loading /></el-icon>
        <span>正在加载对话历史...</span>
      </div>
      
      <div v-for="(message, index) in messages" :key="index" 
           :class="['message-item', message.role === 'user' ? 'user-message' : 'ai-message']">
        <div class="message-avatar">
          <el-avatar v-if="message.role === 'user'" :size="40" :icon="User" />
          <el-avatar v-else :size="40" :icon="Robot" />
        </div>
        <div class="message-content">
          <div class="message-text">{{ message.content }}</div>
          <div class="message-time">{{ formatTime(message.createdAt) }}</div>
        </div>
      </div>
      
      <div v-if="sending" class="message-item ai-message">
        <div class="message-avatar">
          <el-avatar :size="40" :icon="Robot" />
        </div>
        <div class="message-content">
          <div class="message-text">
            <el-icon class="is-loading"><Loading /></el-icon>
            <span>AI正在思考中...</span>
          </div>
        </div>
      </div>
    </div>
    
    <div class="chat-input-container">
      <el-input
        v-model="inputMessage"
        type="textarea"
        :rows="3"
        placeholder="输入消息..."
        @keydown.ctrl.enter="sendMessage"
        :disabled="sending || loading"
      />
      <div class="input-actions">
        <el-button 
          type="primary" 
          @click="sendMessage"
          :loading="sending"
          :disabled="!inputMessage.trim() || sending || loading"
        >
          发送 (Ctrl+Enter)
        </el-button>
        <el-button @click="clearMessages" :disabled="sending || loading">
          清空
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick, watch } from 'vue'
import { useChatStore } from '../stores/chat'
import { User, Robot, Loading } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const chatStore = useChatStore()
const inputMessage = ref('')
const sending = ref(false)
const loading = ref(false)
const messagesContainer = ref(null)

const messages = computed(() => chatStore.messages)

// 格式化时间
const formatTime = (timeStr) => {
  if (!timeStr) return ''
  const date = new Date(timeStr)
  return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
}

// 滚动到底部
const scrollToBottom = () => {
  nextTick(() => {
    if (messagesContainer.value) {
      messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
    }
  })
}

// 监听消息变化，自动滚动
watch(messages, () => {
  scrollToBottom()
}, { deep: true })

// 发送消息
const sendMessage = async () => {
  if (!inputMessage.value.trim() || sending.value) return
  
  const content = inputMessage.value.trim()
  inputMessage.value = ''
  sending.value = true
  
  try {
    await chatStore.sendMessage(content)
    scrollToBottom()
  } catch (error) {
    ElMessage.error(error.message || '发送消息失败')
  } finally {
    sending.value = false
  }
}

// 清空消息
const clearMessages = () => {
  chatStore.clearMessages()
}

// 初始化：创建会话并加载历史消息
onMounted(async () => {
  loading.value = true
  try {
    await chatStore.initConversation()
    await chatStore.loadMessages()
  } catch (error) {
    ElMessage.error('初始化失败: ' + (error.message || '未知错误'))
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.chat-window {
  display: flex;
  flex-direction: column;
  height: 100%;
  max-width: 1200px;
  margin: 0 auto;
  background: white;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  background: #f9f9f9;
}

.loading-container {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  padding: 40px;
  color: #999;
}

.message-item {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
  animation: fadeIn 0.3s ease-in;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.user-message {
  flex-direction: row-reverse;
}

.user-message .message-content {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border-radius: 18px 18px 4px 18px;
}

.ai-message .message-content {
  background: white;
  color: #333;
  border-radius: 18px 18px 18px 4px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.message-content {
  max-width: 70%;
  padding: 12px 16px;
  word-wrap: break-word;
}

.message-text {
  line-height: 1.6;
  white-space: pre-wrap;
}

.message-time {
  font-size: 12px;
  margin-top: 4px;
  opacity: 0.7;
}

.chat-input-container {
  padding: 16px;
  background: white;
  border-top: 1px solid #e0e0e0;
}

.input-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 10px;
}

:deep(.el-textarea__inner) {
  resize: none;
}
</style>

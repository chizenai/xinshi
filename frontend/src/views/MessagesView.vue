<template>
  <div class="page-container">
    <div class="background-overlay"></div>
    <NavBar />
    
    <div class="content-container">
      <div class="page-header fade-in">
        <h1 class="page-title">💬 私信</h1>
        <p class="page-subtitle">和好友聊聊心事</p>
      </div>
      
      <div class="messages-container fade-in" style="animation-delay: 0.1s;">
        <div v-if="!selectedConversation" class="conversation-list">
          <div v-if="loadingConversations" class="loading-message">加载中...</div>
          <div v-else-if="conversations.length === 0" class="empty-message">
            暂无私信记录，去心事广场找到有趣的人吧～
            <router-link to="/square" class="go-square-link">去广场</router-link>
          </div>
          <div v-else class="conversations">
            <div
              v-for="conv in conversations"
              :key="conv.partnerId"
              class="conversation-item"
              @click="selectConversation(conv)"
            >
              <div class="conversation-avatar">
                {{ conv.partnerUsername?.charAt(0) || '?' }}
              </div>
              <div class="conversation-info">
                <div class="conversation-header">
                  <span class="conversation-name">{{ conv.partnerUsername }}</span>
                  <span class="conversation-time">{{ formatTime(conv.latestMessageTime) }}</span>
                </div>
                <div class="conversation-preview">
                  <span class="preview-text">{{ conv.latestMessage || '暂无消息' }}</span>
                  <span v-if="conv.unreadCount > 0" class="unread-dot">{{ conv.unreadCount }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
        
        <div v-else class="chat-area">
          <div class="chat-header">
            <button class="back-btn" @click="selectedConversation = null">
              ← 返回
            </button>
            <span class="chat-partner">{{ selectedConversation.partnerUsername }}</span>
          </div>
          
          <div class="chat-messages" ref="messagesContainer">
            <div v-if="loadingMessages" class="loading-message">加载中...</div>
            <div v-else-if="messages.length === 0" class="empty-message">
              开始和 {{ selectedConversation.partnerUsername }} 聊天吧～
            </div>
            <div v-else class="messages-list">
              <div
                v-for="(message, index) in messages"
                :key="message.id"
                class="message-item"
                :class="{ 'message-sent': isSentByMe(message), 'message-received': !isSentByMe(message) }"
              >
                <div class="message-bubble">
                  <div class="message-content">{{ message.content }}</div>
                  <div class="message-time">{{ formatTime(message.createdAt) }}</div>
                </div>
              </div>
            </div>
          </div>
          
          <div class="chat-input-area">
            <textarea
              v-model="newMessage"
              class="message-input"
              placeholder="输入消息..."
              rows="1"
              @keydown.enter.exact.prevent="sendMessage"
            ></textarea>
            <button
              class="send-btn"
              @click="sendMessage"
              :disabled="!newMessage?.trim()"
            >
              发送
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch, nextTick } from 'vue'
import { useAuthStore } from '../stores/auth'
import { useToastStore } from '../stores/toast'
import api from '../api'
import NavBar from '../components/NavBar.vue'

const authStore = useAuthStore()
const toastStore = useToastStore()

const conversations = ref([])
const selectedConversation = ref(null)
const messages = ref([])
const newMessage = ref('')
const loadingConversations = ref(false)
const loadingMessages = ref(false)
const messagesContainer = ref(null)

function formatTime(timeString) {
  if (!timeString) return ''
  const date = new Date(timeString)
  const now = new Date()
  const diff = now - date
  
  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟前`
  if (diff < 86400000) return `${Math.floor(diff / 3600000)}小时前`
  if (diff < 604800000) return `${Math.floor(diff / 86400000)}天前`
  
  return date.toLocaleDateString('zh-CN')
}

function isSentByMe(message) {
  return message.senderId === authStore.user.id
}

async function loadConversations() {
  loadingConversations.value = true
  try {
    const response = await api.get('/messages/conversations')
    conversations.value = response.data
  } catch (error) {
    console.error('加载会话列表失败:', error)
  } finally {
    loadingConversations.value = false
  }
}

async function selectConversation(conv) {
  selectedConversation.value = conv
  await loadMessages(conv.partnerId)
  
  if (conv.unreadCount > 0) {
    try {
      await api.post(`/messages/mark-read/${conv.partnerId}`)
      conv.unreadCount = 0
    } catch (error) {
      console.error('标记已读失败:', error)
    }
  }
}

async function loadMessages(partnerId) {
  loadingMessages.value = true
  try {
    const response = await api.get(`/messages/conversation/${partnerId}`)
    messages.value = response.data
    await nextTick()
    scrollToBottom()
  } catch (error) {
    console.error('加载消息失败:', error)
  } finally {
    loadingMessages.value = false
  }
}

function scrollToBottom() {
  if (messagesContainer.value) {
    messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
  }
}

async function sendMessage() {
  if (!newMessage.value?.trim() || !selectedConversation.value) return
  
  const content = newMessage.value.trim()
  newMessage.value = ''
  
  try {
    const response = await api.post('/messages/send', {
      receiverId: selectedConversation.value.partnerId,
      content
    })
    
    messages.value.push(response.data.message)
    await nextTick()
    scrollToBottom()
    
    const conv = conversations.value.find(c => c.partnerId === selectedConversation.value.partnerId)
    if (conv) {
      conv.latestMessage = content
      conv.latestMessageTime = new Date().toISOString()
    }
  } catch (error) {
    console.error('发送消息失败:', error)
    toastStore.error('发送失败，请稍后重试')
    newMessage.value = content
  }
}

onMounted(() => {
  loadConversations()
})
</script>

<style scoped>
.page-container {
  min-height: 100vh;
  position: relative;
  padding-top: 80px;
}

.background-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: var(--bg-primary);
  z-index: -1;
}

.content-container {
  max-width: 1000px;
  margin: 0 auto;
  padding: 20px;
  padding-bottom: 50px;
}

.page-header {
  text-align: center;
  margin-bottom: 30px;
}

.page-title {
  font-size: 2.5rem;
  color: var(--text-white);
  margin-bottom: 10px;
  text-shadow: 2px 2px 10px rgba(0, 0, 0, 0.3);
}

.page-subtitle {
  color: rgba(255, 255, 255, 0.9);
  font-size: 1rem;
}

.messages-container {
  display: flex;
  gap: 20px;
  height: calc(100vh - 200px);
  min-height: 500px;
}

.conversation-list {
  width: 350px;
  background: var(--bg-secondary);
  backdrop-filter: blur(10px);
  border-radius: 20px;
  box-shadow: var(--shadow-primary);
  overflow-y: auto;
  flex-shrink: 0;
}

.conversations {
  display: flex;
  flex-direction: column;
}

.conversation-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 15px 20px;
  cursor: pointer;
  transition: var(--transition-normal);
  border-bottom: 1px solid var(--border-light);
}

.conversation-item:hover {
  background: var(--bg-card);
}

.conversation-avatar {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  background: var(--bg-button);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-weight: bold;
  font-size: 1.3rem;
  flex-shrink: 0;
}

.conversation-info {
  flex: 1;
  min-width: 0;
}

.conversation-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 5px;
}

.conversation-name {
  font-weight: 600;
  color: var(--text-primary);
  font-size: 1rem;
}

.conversation-time {
  color: var(--text-light);
  font-size: 0.8rem;
  flex-shrink: 0;
  margin-left: 10px;
}

.conversation-preview {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.preview-text {
  color: var(--text-muted);
  font-size: 0.9rem;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  flex: 1;
}

.unread-dot {
  background: var(--text-danger);
  color: white;
  font-size: 0.75rem;
  min-width: 20px;
  height: 20px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 6px;
  margin-left: 10px;
  flex-shrink: 0;
}

.chat-area {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: var(--bg-secondary);
  backdrop-filter: blur(10px);
  border-radius: 20px;
  box-shadow: var(--shadow-primary);
  overflow: hidden;
}

.chat-header {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 15px 20px;
  border-bottom: 1px solid var(--border-light);
  flex-shrink: 0;
}

.back-btn {
  background: var(--bg-tertiary);
  color: var(--text-primary);
  border: none;
  padding: 8px 12px;
  border-radius: 10px;
  cursor: pointer;
  font-size: 0.9rem;
  transition: var(--transition-fast);
}

.back-btn:hover {
  background: var(--bg-card);
}

.chat-partner {
  font-weight: 600;
  color: var(--text-primary);
  font-size: 1.1rem;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
}

.messages-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.message-item {
  display: flex;
}

.message-sent {
  justify-content: flex-end;
}

.message-received {
  justify-content: flex-start;
}

.message-bubble {
  max-width: 70%;
  padding: 12px 16px;
  border-radius: 18px;
}

.message-sent .message-bubble {
  background: var(--bg-button);
  color: white;
  border-bottom-right-radius: 5px;
}

.message-received .message-bubble {
  background: var(--bg-card);
  color: var(--text-primary);
  border-bottom-left-radius: 5px;
}

.message-content {
  line-height: 1.5;
  word-break: break-word;
}

.message-time {
  font-size: 0.75rem;
  opacity: 0.7;
  margin-top: 4px;
  text-align: right;
}

.message-sent .message-time {
  color: rgba(255, 255, 255, 0.8);
}

.message-received .message-time {
  color: var(--text-light);
}

.chat-input-area {
  display: flex;
  gap: 10px;
  padding: 15px 20px;
  border-top: 1px solid var(--border-light);
  flex-shrink: 0;
}

.message-input {
  flex: 1;
  padding: 12px 16px;
  border: 1px solid var(--input-border);
  border-radius: 20px;
  resize: none;
  font-size: 1rem;
  background: var(--bg-card);
  color: var(--text-primary);
  transition: var(--transition-fast);
  min-height: 44px;
  max-height: 120px;
}

.message-input:focus {
  outline: none;
  border-color: var(--input-focus-border);
}

.send-btn {
  padding: 12px 24px;
  background: var(--bg-button);
  color: white;
  border: none;
  border-radius: 20px;
  cursor: pointer;
  font-weight: 500;
  font-size: 0.95rem;
  transition: var(--transition-fast);
}

.send-btn:hover:not(:disabled) {
  transform: scale(1.02);
}

.send-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.loading-message,
.empty-message {
  text-align: center;
  color: var(--text-light);
  padding: 40px 20px;
  font-size: 1rem;
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.go-square-link {
  color: var(--text-accent);
  text-decoration: none;
  font-weight: 600;
  padding: 10px 25px;
  border: 2px solid var(--text-accent);
  border-radius: 20px;
  align-self: center;
  transition: var(--transition-normal);
}

.go-square-link:hover {
  background: var(--text-accent);
  color: white;
}

@media (max-width: 768px) {
  .messages-container {
    height: calc(100vh - 180px);
    min-height: auto;
  }
  
  .conversation-list {
    width: 100%;
  }
  
  .chat-area {
    position: fixed;
    top: 60px;
    left: 0;
    right: 0;
    bottom: 0;
    z-index: 1001;
    border-radius: 0;
  }
}
</style>

<template>
  <div class="page-container">
    <div class="background-overlay"></div>
    <NavBar />
    
    <div class="content-container">
      <div class="profile-header fade-in">
        <div class="profile-info">
          <div class="avatar-large">
            {{ authStore.user?.username?.charAt(0) || '?' }}
          </div>
          <div class="user-details">
            <h1 class="username">{{ authStore.user?.username }}</h1>
            <p class="user-email">{{ authStore.user?.email }}</p>
          </div>
        </div>
        
        <div class="stats-section">
          <div class="stat-item">
            <span class="stat-number">{{ myThoughts.length }}</span>
            <span class="stat-label">心事</span>
          </div>
          <div class="stat-item">
            <span class="stat-number">{{ totalLikes }}</span>
            <span class="stat-label">获赞</span>
          </div>
          <div class="stat-item">
            <span class="stat-number">{{ totalComments }}</span>
            <span class="stat-label">评论</span>
          </div>
        </div>
      </div>
      
      <div class="my-thoughts-section fade-in" style="animation-delay: 0.2s;">
        <h2 class="section-title">我的心事</h2>
        
        <div v-if="loading" class="loading-message">加载中...</div>
        
        <div v-else-if="myThoughts.length === 0" class="empty-message">
          你还没有发布过心事，去主页写下第一条吧～
          <router-link to="/" class="go-home-link">去写心事</router-link>
        </div>
        
        <div v-else class="thoughts-list">
          <div
            v-for="thought in myThoughts"
            :key="thought.id"
            class="thought-card"
          >
            <div class="thought-header">
              <span class="category-tag">{{ thought.category }}</span>
              <div class="header-actions">
                <span class="created-time">{{ formatTime(thought.createdAt) }}</span>
                <button class="delete-btn" @click="deleteThought(thought.id)">
                  删除
                </button>
              </div>
            </div>
            
            <div class="thought-content">{{ thought.content }}</div>
            
            <div class="thought-stats">
              <div class="stat">
                <span class="stat-icon">❤️</span>
                <span class="stat-value">{{ thought.likeCount }}</span>
              </div>
              <div class="stat">
                <span class="stat-icon">💬</span>
                <span class="stat-value">{{ thought.commentCount }}</span>
              </div>
              <div v-if="thought.isAnonymous" class="anonymous-badge">
                匿名发布
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useAuthStore } from '../stores/auth'
import { useToastStore } from '../stores/toast'
import api from '../api'
import NavBar from '../components/NavBar.vue'

const authStore = useAuthStore()
const toastStore = useToastStore()

const myThoughts = ref([])
const loading = ref(false)

const totalLikes = computed(() => {
  return myThoughts.value.reduce((sum, thought) => sum + thought.likeCount, 0)
})

const totalComments = computed(() => {
  return myThoughts.value.reduce((sum, thought) => sum + thought.commentCount, 0)
})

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

async function loadMyThoughts() {
  loading.value = true
  
  try {
    const response = await api.get('/thoughts/my')
    myThoughts.value = response.data
  } catch (error) {
    console.error('加载我的心事失败:', error)
  } finally {
    loading.value = false
  }
}

async function deleteThought(thoughtId) {
  if (!confirm('确定要删除这条心事吗？')) return
  
  try {
    await api.delete(`/thoughts/${thoughtId}`)
    myThoughts.value = myThoughts.value.filter(t => t.id !== thoughtId)
    toastStore.success('删除成功')
  } catch (error) {
    console.error('删除失败:', error)
    toastStore.error('删除失败，请稍后重试')
  }
}

onMounted(() => {
  loadMyThoughts()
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
  background: linear-gradient(180deg, rgba(34, 139, 34, 0.95), rgba(144, 238, 144, 0.9));
  z-index: -1;
}

.content-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
  padding-bottom: 50px;
}

.profile-header {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-radius: 25px;
  padding: 30px;
  margin-bottom: 30px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
}

.profile-info {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 25px;
}

.avatar-large {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  background: linear-gradient(135deg, #228B22, #32CD32);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-weight: bold;
  font-size: 2rem;
  box-shadow: 0 4px 15px rgba(34, 139, 34, 0.3);
}

.user-details {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.username {
  font-size: 1.5rem;
  color: #333;
  margin: 0;
}

.user-email {
  color: #888;
  margin: 0;
}

.stats-section {
  display: flex;
  justify-content: space-around;
  padding-top: 20px;
  border-top: 1px solid #eee;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 5px;
}

.stat-number {
  font-size: 1.8rem;
  font-weight: bold;
  color: #228B22;
}

.stat-label {
  color: #888;
  font-size: 0.9rem;
}

.my-thoughts-section {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-radius: 25px;
  padding: 30px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
}

.section-title {
  color: #228B22;
  font-size: 1.3rem;
  margin-bottom: 20px;
}

.thoughts-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.thought-card {
  background: rgba(34, 139, 34, 0.05);
  border-radius: 15px;
  padding: 20px;
  transition: all 0.3s ease;
}

.thought-card:hover {
  background: rgba(34, 139, 34, 0.08);
}

.thought-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 15px;
}

.category-tag {
  font-size: 0.85rem;
  color: #228B22;
  background: rgba(34, 139, 34, 0.15);
  padding: 5px 15px;
  border-radius: 15px;
  font-weight: 500;
}

.created-time {
  color: #999;
  font-size: 0.85rem;
}

.delete-btn {
  background: rgba(220, 38, 38, 0.1);
  color: #dc2626;
  border: none;
  padding: 6px 12px;
  border-radius: 10px;
  cursor: pointer;
  font-size: 0.85rem;
  transition: all 0.3s ease;
}

.delete-btn:hover {
  background: rgba(220, 38, 38, 0.2);
}

.thought-content {
  color: #444;
  line-height: 1.7;
  margin-bottom: 12px;
}

.thought-stats {
  display: flex;
  align-items: center;
  gap: 20px;
}

.stat {
  display: flex;
  align-items: center;
  gap: 5px;
  color: #888;
  font-size: 0.9rem;
}

.stat-icon {
  font-size: 1rem;
}

.anonymous-badge {
  color: #f59e0b;
  background: rgba(245, 158, 11, 0.1);
  padding: 4px 10px;
  border-radius: 8px;
  font-size: 0.8rem;
}

.loading-message,
.empty-message {
  text-align: center;
  color: #888;
  padding: 40px 20px;
  font-size: 1rem;
}

.empty-message {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.go-home-link {
  color: #228B22;
  text-decoration: none;
  font-weight: 600;
  padding: 10px 25px;
  border: 2px solid #228B22;
  border-radius: 20px;
  align-self: center;
  transition: all 0.3s ease;
}

.go-home-link:hover {
  background: #228B22;
  color: white;
}

@media (max-width: 600px) {
  .profile-header,
  .my-thoughts-section {
    padding: 20px;
  }
  
  .avatar-large {
    width: 60px;
    height: 60px;
    font-size: 1.5rem;
  }
  
  .username {
    font-size: 1.3rem;
  }
  
  .stat-number {
    font-size: 1.5rem;
  }
}
</style>

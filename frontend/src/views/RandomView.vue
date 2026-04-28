<template>
  <div class="page-container">
    <div class="background-overlay"></div>
    <NavBar />
    
    <div class="content-container">
      <div class="page-header fade-in">
        <h1 class="page-title">🎲 随机心事</h1>
        <p class="page-subtitle">抽取一份来自陌生人的心事，给他/她一些温暖的回应</p>
      </div>
      
      <div class="random-section fade-in" style="animation-delay: 0.2s;">
        <button class="random-btn" @click="fetchRandomThought" :disabled="loading">
          {{ loading ? '抽取中...' : '抽取心事' }}
        </button>
      </div>
      
      <div v-if="thought" class="thought-card fade-in" style="animation-delay: 0.3s;">
        <div class="thought-header">
          <div class="thought-user">
            <div class="user-avatar">
              {{ thought.isAnonymous ? '?' : thought.user?.username?.charAt(0) || '?' }}
            </div>
            <div class="user-info">
              <span class="username">
                {{ thought.isAnonymous ? '匿名用户' : thought.user?.username || '匿名用户' }}
              </span>
              <span class="category-tag">{{ thought.category }}</span>
            </div>
          </div>
          <span class="created-time">{{ formatTime(thought.createdAt) }}</span>
        </div>
        
        <div class="thought-content">{{ thought.content }}</div>
        
        <div class="thought-actions">
          <button
            class="action-btn"
            :class="{ liked: thought.isLikedByMe }"
            @click="toggleLike"
          >
            <span class="action-icon">{{ thought.isLikedByMe ? '❤️' : '🤍' }}</span>
            <span class="action-count">{{ thought.likeCount }}</span>
          </button>
          
          <div class="action-info">
            <span class="action-icon">💬</span>
            <span class="action-count">{{ thought.commentCount }} 条评论</span>
          </div>
        </div>
        
        <div class="comments-section">
          <h3 class="comments-title">留下你的温暖回应</h3>
          
          <div class="comment-input-area">
            <textarea
              v-model="commentContent"
              class="comment-input"
              placeholder="写下你的评论，给对方一些温暖..."
              rows="3"
            ></textarea>
            <button
              class="comment-submit-btn"
              @click="submitComment"
              :disabled="!commentContent.trim() || submittingComment"
            >
              {{ submittingComment ? '发送中...' : '发送评论' }}
            </button>
          </div>
          
          <div v-if="comments.length > 0" class="existing-comments">
            <h4 class="existing-title">其他温暖的回应</h4>
            <div class="comments-list">
              <div
                v-for="comment in comments"
                :key="comment.id"
                class="comment-item"
              >
                <div class="comment-header">
                  <span class="comment-user">{{ comment.user?.username || '用户' }}</span>
                  <span class="comment-time">{{ formatTime(comment.createdAt) }}</span>
                </div>
                <div class="comment-content">{{ comment.content }}</div>
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <div v-else-if="!loading && !thought" class="empty-message">
        点击上方按钮抽取一份心事吧 🌟
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import { useToastStore } from '../stores/toast'
import api from '../api'
import NavBar from '../components/NavBar.vue'

const authStore = useAuthStore()
const toastStore = useToastStore()
const router = useRouter()

const thought = ref(null)
const comments = ref([])
const commentContent = ref('')
const loading = ref(false)
const submittingComment = ref(false)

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

async function fetchRandomThought() {
  loading.value = true
  thought.value = null
  comments.value = []
  
  try {
    let url = '/random/public'
    let useAuthApi = authStore.isAuthenticated
    
    if (useAuthApi) {
      try {
        const response = await api.get('/random')
        thought.value = response.data
        thought.value.isLikedByMe = false
        
        try {
          const likeResponse = await api.get(`/likes/public/check/${thought.value.id}`)
          thought.value.isLikedByMe = likeResponse.data.isLiked
          thought.value.likeCount = likeResponse.data.likeCount
        } catch (e) {
          console.error('检查点赞状态失败:', e)
        }
      } catch (authError) {
        console.log('认证接口调用失败，回退到公共接口:', authError)
        useAuthApi = false
        const publicResponse = await api.get('/random/public')
        thought.value = publicResponse.data
        thought.value.isLikedByMe = false
      }
    } else {
      const publicResponse = await api.get('/random/public')
      thought.value = publicResponse.data
      thought.value.isLikedByMe = false
    }
    
    await loadComments()
  } catch (error) {
    console.error('抽取心事失败:', error)
    toastStore.warning('暂时没有更多心事了，稍后再试试吧～')
  } finally {
    loading.value = false
  }
}

async function loadComments() {
  if (!thought.value) return
  
  try {
    const response = await api.get(`/comments/public/thought/${thought.value.id}`)
    comments.value = response.data
  } catch (error) {
    console.error('加载评论失败:', error)
    comments.value = []
  }
}

async function toggleLike() {
  if (!authStore.isAuthenticated) {
    toastStore.warning('请先登录后再点赞')
    router.push({ path: '/login', query: { redirect: '/random' } })
    return
  }
  
  if (!thought.value) return
  
  try {
    const response = await api.post(`/likes/toggle/${thought.value.id}`)
    thought.value.isLikedByMe = response.data.isLiked
    thought.value.likeCount = response.data.likeCount
  } catch (error) {
    console.error('点赞失败:', error)
    if (error.response?.status === 401) {
      toastStore.warning('请先登录后再点赞')
      router.push({ path: '/login', query: { redirect: '/random' } })
    } else {
      toastStore.error('操作失败，请稍后重试')
    }
  }
}

async function submitComment() {
  if (!authStore.isAuthenticated) {
    toastStore.warning('请先登录后再发表评论')
    router.push({ path: '/login', query: { redirect: '/random' } })
    return
  }
  
  if (!thought.value || !commentContent.value.trim()) return
  
  submittingComment.value = true
  
  try {
    const response = await api.post('/comments', {
      thoughtId: thought.value.id,
      content: commentContent.value.trim()
    })
    
    comments.value.unshift(response.data)
    commentContent.value = ''
    thought.value.commentCount++
    
    toastStore.success('评论发送成功！你的温暖会被收到的 💕')
  } catch (error) {
    console.error('发表评论失败:', error)
    if (error.response?.status === 401) {
      toastStore.warning('请先登录后再发表评论')
      router.push({ path: '/login', query: { redirect: '/random' } })
    } else {
      toastStore.error('发表评论失败，请稍后重试')
    }
  } finally {
    submittingComment.value = false
  }
}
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
  max-width: 700px;
  margin: 0 auto;
  padding: 20px;
  padding-bottom: 50px;
}

.page-header {
  text-align: center;
  margin-bottom: 40px;
}

.page-title {
  font-size: 2.5rem;
  color: white;
  margin-bottom: 10px;
  text-shadow: 2px 2px 10px rgba(0, 0, 0, 0.3);
}

.page-subtitle {
  color: rgba(255, 255, 255, 0.9);
  font-size: 1rem;
}

.random-section {
  text-align: center;
  margin-bottom: 40px;
}

.random-btn {
  padding: 16px 50px;
  background: linear-gradient(135deg, #FFD700, #FFA500);
  color: white;
  border: none;
  border-radius: 30px;
  font-size: 1.2rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 8px 30px rgba(255, 215, 0, 0.4);
}

.random-btn:hover:not(:disabled) {
  transform: translateY(-3px) scale(1.05);
  box-shadow: 0 12px 40px rgba(255, 215, 0, 0.5);
}

.random-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.thought-card {
  background: var(--bg-secondary);
  backdrop-filter: blur(10px);
  border-radius: 25px;
  padding: 30px;
  box-shadow: var(--shadow-primary);
}

.thought-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 20px;
}

.thought-user {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-avatar {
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
}

.user-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.username {
  font-weight: 600;
  color: var(--text-primary);
  font-size: 1.1rem;
}

.category-tag {
  font-size: 0.85rem;
  color: var(--text-accent);
  background: var(--bg-card);
  padding: 4px 12px;
  border-radius: 15px;
  width: fit-content;
}

.created-time {
  color: var(--text-light);
  font-size: 0.9rem;
}

.thought-content {
  color: var(--text-secondary);
  line-height: 2;
  margin-bottom: 20px;
  font-size: 1.05rem;
  padding: 15px;
  background: var(--bg-card);
  border-radius: 15px;
}

.thought-actions {
  display: flex;
  gap: 25px;
  padding-top: 15px;
  border-top: 1px solid var(--border-light);
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  background: none;
  border: none;
  cursor: pointer;
  color: var(--text-muted);
  font-size: 1rem;
  transition: var(--transition-normal);
}

.action-btn:hover {
  color: var(--text-accent);
}

.action-btn.liked {
  color: var(--text-danger);
}

.action-info {
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--text-light);
  font-size: 0.95rem;
}

.action-icon {
  font-size: 1.3rem;
}

.comments-section {
  margin-top: 25px;
  padding-top: 20px;
  border-top: var(--border-divider);
}

.comments-title {
  color: var(--text-accent);
  font-size: 1.1rem;
  margin-bottom: 15px;
}

.comment-input-area {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 20px;
}

.comment-input {
  width: 100%;
  padding: 15px;
  border: 1px solid var(--input-border);
  border-radius: 15px;
  background: var(--bg-card);
  color: var(--text-primary);
  resize: none;
  font-size: 1rem;
  font-family: inherit;
  line-height: 1.6;
  transition: var(--transition-fast);
}

.comment-input:focus {
  outline: none;
  border-color: var(--input-focus-border);
}

.comment-submit-btn {
  align-self: flex-end;
  padding: 12px 30px;
  background: var(--bg-button);
  color: white;
  border: none;
  border-radius: 20px;
  cursor: pointer;
  font-weight: 600;
  font-size: 1rem;
  transition: var(--transition-normal);
}

.comment-submit-btn:hover:not(:disabled) {
  transform: scale(1.05);
  box-shadow: var(--shadow-hover);
}

.comment-submit-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.existing-comments {
  margin-top: 20px;
}

.existing-title {
  color: var(--text-muted);
  font-size: 0.95rem;
  margin-bottom: 12px;
}

.comments-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.comment-item {
  background: var(--bg-card);
  padding: 12px 15px;
  border-radius: 12px;
}

.comment-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 5px;
}

.comment-user {
  font-weight: 600;
  color: var(--text-accent);
  font-size: 0.9rem;
}

.comment-time {
  color: var(--text-light);
  font-size: 0.8rem;
}

.comment-content {
  color: var(--text-secondary);
  font-size: 0.95rem;
  line-height: 1.5;
}

.empty-message {
  text-align: center;
  color: rgba(255, 255, 255, 0.9);
  padding: 60px 20px;
  font-size: 1.2rem;
}

@media (max-width: 600px) {
  .page-title {
    font-size: 1.8rem;
  }
  
  .thought-card {
    padding: 20px;
  }
  
  .random-btn {
    padding: 14px 40px;
    font-size: 1.1rem;
  }
}
</style>

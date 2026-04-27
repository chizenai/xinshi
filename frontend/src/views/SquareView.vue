<template>
  <div class="page-container">
    <div class="background-overlay"></div>
    <NavBar />
    
    <div class="content-container">
      <div class="page-header fade-in">
        <h1 class="page-title">🌳 心事广场</h1>
        <p class="page-subtitle">在这里看看大家的心事，或许你能找到共鸣</p>
      </div>
      
      <div class="category-filter fade-in" style="animation-delay: 0.1s;">
        <button
          class="filter-chip"
          :class="{ active: selectedFilter === 'all' }"
          @click="selectedFilter = 'all'; loadThoughts()"
        >
          全部
        </button>
        <button
          v-for="category in categories"
          :key="category"
          class="filter-chip"
          :class="{ active: selectedFilter === category }"
          @click="selectedFilter = category; loadThoughts()"
        >
          {{ category }}
        </button>
      </div>
      
      <div class="thoughts-list">
        <div
          v-for="(thought, index) in thoughts"
          :key="thought.id"
          class="thought-card fade-in"
          :style="{ animationDelay: `${0.2 + index * 0.1}s` }"
        >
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
              @click="toggleLike(thought)"
            >
              <span class="action-icon">{{ thought.isLikedByMe ? '❤️' : '🤍' }}</span>
              <span class="action-count">{{ thought.likeCount }}</span>
            </button>
            
            <button class="action-btn" @click="toggleComments(thought.id)">
              <span class="action-icon">💬</span>
              <span class="action-count">{{ thought.commentCount }}</span>
            </button>
          </div>
          
          <div v-if="expandedComments[thought.id]" class="comments-section">
            <div class="comment-input-area">
              <textarea
                v-model="commentInputs[thought.id]"
                class="comment-input"
                placeholder="写下你的评论..."
                rows="2"
              ></textarea>
              <button
                class="comment-submit-btn"
                @click="submitComment(thought.id)"
                :disabled="!commentInputs[thought.id]?.trim()"
              >
                发送
              </button>
            </div>
            
            <div class="comments-list">
              <div
                v-for="comment in comments[thought.id]"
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
        
        <div v-if="loading" class="loading-message">加载中...</div>
        <div v-else-if="thoughts.length === 0" class="empty-message">
          暂无心事，来分享第一个吧～
        </div>
      </div>
      
      <div v-if="hasMore && !loading" class="load-more">
        <button class="load-more-btn" @click="loadMore">加载更多</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import { useToastStore } from '../stores/toast'
import api from '../api'
import NavBar from '../components/NavBar.vue'

const authStore = useAuthStore()
const toastStore = useToastStore()
const router = useRouter()

const thoughts = ref([])
const selectedFilter = ref('all')
const loading = ref(false)
const hasMore = ref(true)
const currentPage = ref(0)
const expandedComments = ref({})
const comments = ref({})
const commentInputs = ref({})

const categories = ['工作', '学习', '社交', '家庭', '爱情', '友情', '生活', '其他']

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

async function loadThoughts(reset = true) {
  if (reset) {
    thoughts.value = []
    currentPage.value = 0
    hasMore.value = true
  }
  
  if (loading.value || !hasMore.value) return
  
  loading.value = true
  
  try {
    let url = '/thoughts/public'
    if (selectedFilter.value !== 'all') {
      url = `/thoughts/public/category/${selectedFilter.value}`
    }
    
    const response = await api.get(url, {
      params: {
        page: currentPage.value,
        size: 10
      }
    })
    
    const newThoughts = response.data.content || []
    
    newThoughts.forEach(thought => {
      thought.isLikedByMe = false
    })
    
    thoughts.value = [...thoughts.value, ...newThoughts]
    hasMore.value = !response.data.last
    currentPage.value++
    
    if (authStore.isAuthenticated) {
      checkLikeStatus()
    }
  } catch (error) {
    console.error('加载心事失败:', error)
  } finally {
    loading.value = false
  }
}

async function checkLikeStatus() {
  for (const thought of thoughts.value) {
    try {
      const response = await api.get(`/likes/public/check/${thought.id}`)
      thought.isLikedByMe = response.data.isLiked
      thought.likeCount = response.data.likeCount
    } catch (error) {
      console.error('检查点赞状态失败:', error)
    }
  }
}

async function toggleLike(thought) {
  if (!authStore.isAuthenticated) {
    toastStore.warning('请先登录后再点赞')
    router.push({ path: '/login', query: { redirect: '/square' } })
    return
  }
  
  try {
    const response = await api.post(`/likes/toggle/${thought.id}`)
    thought.isLikedByMe = response.data.isLiked
    thought.likeCount = response.data.likeCount
  } catch (error) {
    console.error('点赞失败:', error)
    if (error.response?.status === 401) {
      toastStore.warning('请先登录后再点赞')
      router.push({ path: '/login', query: { redirect: '/square' } })
    } else {
      toastStore.error('操作失败，请稍后重试')
    }
  }
}

async function toggleComments(thoughtId) {
  if (expandedComments.value[thoughtId]) {
    expandedComments.value[thoughtId] = false
    return
  }
  
  expandedComments.value[thoughtId] = true
  
  if (!comments.value[thoughtId]) {
    try {
      const response = await api.get(`/comments/public/thought/${thoughtId}`)
      comments.value[thoughtId] = response.data
    } catch (error) {
      console.error('加载评论失败:', error)
      comments.value[thoughtId] = []
    }
  }
}

async function submitComment(thoughtId) {
  if (!authStore.isAuthenticated) {
    toastStore.warning('请先登录后再发表评论')
    router.push({ path: '/login', query: { redirect: '/square' } })
    return
  }
  
  const content = commentInputs.value[thoughtId]
  if (!content?.trim()) return
  
  try {
    const response = await api.post('/comments', {
      thoughtId,
      content: content.trim()
    })
    
    if (!comments.value[thoughtId]) {
      comments.value[thoughtId] = []
    }
    comments.value[thoughtId].unshift(response.data)
    commentInputs.value[thoughtId] = ''
    
    const thought = thoughts.value.find(t => t.id === thoughtId)
    if (thought) {
      thought.commentCount++
    }
    toastStore.success('评论发表成功！')
  } catch (error) {
    console.error('发表评论失败:', error)
    if (error.response?.status === 401) {
      toastStore.warning('请先登录后再发表评论')
      router.push({ path: '/login', query: { redirect: '/square' } })
    } else {
      toastStore.error('发表评论失败，请稍后重试')
    }
  }
}

function loadMore() {
  loadThoughts(false)
}

watch(selectedFilter, () => {
  loadThoughts(true)
})

onMounted(() => {
  loadThoughts()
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

.page-header {
  text-align: center;
  margin-bottom: 30px;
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

.category-filter {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 30px;
  justify-content: center;
}

.filter-chip {
  padding: 8px 18px;
  border: 1px solid rgba(255, 255, 255, 0.4);
  background: rgba(255, 255, 255, 0.15);
  color: white;
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.3s ease;
  font-size: 0.9rem;
}

.filter-chip:hover {
  background: rgba(255, 255, 255, 0.25);
}

.filter-chip.active {
  background: rgba(255, 255, 255, 0.9);
  color: #228B22;
  border-color: white;
}

.thoughts-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.thought-card {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-radius: 20px;
  padding: 25px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
}

.thought-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.15);
}

.thought-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 15px;
}

.thought-user {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-avatar {
  width: 45px;
  height: 45px;
  border-radius: 50%;
  background: linear-gradient(135deg, #228B22, #32CD32);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-weight: bold;
  font-size: 1.2rem;
}

.user-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.username {
  font-weight: 600;
  color: #333;
}

.category-tag {
  font-size: 0.8rem;
  color: #228B22;
  background: rgba(34, 139, 34, 0.1);
  padding: 3px 10px;
  border-radius: 12px;
  width: fit-content;
}

.created-time {
  color: #999;
  font-size: 0.85rem;
}

.thought-content {
  color: #444;
  line-height: 1.8;
  margin-bottom: 15px;
  font-size: 1rem;
}

.thought-actions {
  display: flex;
  gap: 20px;
  padding-top: 15px;
  border-top: 1px solid #eee;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  background: none;
  border: none;
  cursor: pointer;
  color: #666;
  font-size: 0.95rem;
  transition: all 0.3s ease;
}

.action-btn:hover {
  color: #228B22;
}

.action-btn.liked {
  color: #e74c3c;
}

.action-icon {
  font-size: 1.2rem;
}

.comments-section {
  margin-top: 15px;
  padding-top: 15px;
  border-top: 1px dashed #eee;
}

.comment-input-area {
  display: flex;
  gap: 10px;
  margin-bottom: 15px;
}

.comment-input {
  flex: 1;
  padding: 10px 15px;
  border: 1px solid #ddd;
  border-radius: 12px;
  resize: none;
  font-size: 0.95rem;
  font-family: inherit;
}

.comment-input:focus {
  outline: none;
  border-color: #228B22;
}

.comment-submit-btn {
  padding: 10px 20px;
  background: linear-gradient(135deg, #228B22, #32CD32);
  color: white;
  border: none;
  border-radius: 12px;
  cursor: pointer;
  font-weight: 500;
  transition: all 0.3s ease;
}

.comment-submit-btn:hover:not(:disabled) {
  transform: scale(1.05);
}

.comment-submit-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.comments-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.comment-item {
  background: rgba(34, 139, 34, 0.05);
  padding: 12px 15px;
  border-radius: 12px;
}

.comment-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 6px;
}

.comment-user {
  font-weight: 600;
  color: #228B22;
  font-size: 0.9rem;
}

.comment-time {
  color: #999;
  font-size: 0.8rem;
}

.comment-content {
  color: #555;
  font-size: 0.95rem;
  line-height: 1.5;
}

.loading-message,
.empty-message {
  text-align: center;
  color: rgba(255, 255, 255, 0.9);
  padding: 40px;
  font-size: 1.1rem;
}

.load-more {
  text-align: center;
  margin-top: 30px;
}

.load-more-btn {
  padding: 12px 40px;
  background: rgba(255, 255, 255, 0.2);
  color: white;
  border: 1px solid rgba(255, 255, 255, 0.4);
  border-radius: 25px;
  cursor: pointer;
  font-size: 1rem;
  transition: all 0.3s ease;
}

.load-more-btn:hover {
  background: rgba(255, 255, 255, 0.3);
}

@media (max-width: 600px) {
  .page-title {
    font-size: 1.8rem;
  }
  
  .thought-card {
    padding: 18px;
  }
  
  .category-filter {
    gap: 5px;
  }
  
  .filter-chip {
    padding: 6px 14px;
    font-size: 0.8rem;
  }
}
</style>

<template>
  <div class="page-container">
    <div class="background-overlay"></div>
    <NavBar />
    
    <div class="content-container">
      <div class="page-header fade-in">
        <h1 class="page-title">🌳 心事广场</h1>
        <p class="page-subtitle">在这里看看大家的心事，或许你能找到共鸣</p>
      </div>
      
      <div v-if="authStore.isAuthenticated" class="view-toggle fade-in" style="animation-delay: 0.05s;">
        <button
          class="view-btn"
          :class="{ active: viewMode === 'following' }"
          @click="viewMode = 'following'; resetAndLoad()"
        >
          👥 关注的人
        </button>
        <button
          class="view-btn"
          :class="{ active: viewMode === 'all' }"
          @click="viewMode = 'all'; resetAndLoad()"
        >
          🌍 全部
        </button>
      </div>
      
      <div class="category-filter fade-in" style="animation-delay: 0.1s;">
        <button
          class="filter-chip"
          :class="{ active: selectedFilter === 'all' }"
          @click="selectedFilter = 'all'; resetAndLoad()"
        >
          全部
        </button>
        <button
          v-for="category in categories"
          :key="category"
          class="filter-chip"
          :class="{ active: selectedFilter === category }"
          @click="selectedFilter = category; resetAndLoad()"
        >
          {{ category }}
        </button>
      </div>
      
      <div class="thoughts-list">
        <TransitionGroup name="list" tag="div">
          <div
            v-for="(thought, index) in thoughts"
            :key="thought.id"
            class="thought-card fade-in"
            :style="{ animationDelay: `${0.2 + index * 0.05}s` }"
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
                  <div class="user-actions">
                    <span class="category-tag">{{ thought.category }}</span>
                    <button
                      v-if="authStore.isAuthenticated && !thought.isAnonymous && thought.user?.id !== authStore.user?.id"
                      class="follow-mini-btn"
                      :class="{ following: isFollowingUser(thought.user?.id) }"
                      @click.stop="toggleFollow(thought.user?.id)"
                    >
                      {{ isFollowingUser(thought.user?.id) ? '已关注' : '+ 关注' }}
                    </button>
                  </div>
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
              
              <button
                v-if="authStore.isAuthenticated && !thought.isAnonymous && thought.user?.id !== authStore.user?.id"
                class="action-btn"
                @click="startMessage(thought.user)"
              >
                <span class="action-icon">✉️</span>
                <span>私信</span>
              </button>
            </div>
            
            <Transition name="slide">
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
            </Transition>
          </div>
        </TransitionGroup>
        
        <div v-if="loading" class="loading-message">加载中...</div>
        <div v-else-if="thoughts.length === 0 && !loading" class="empty-message">
          {{ viewMode === 'following' ? '关注的人还没有发布心事，去看看全部吧～' : '暂无心事，来分享第一个吧～' }}
        </div>
      </div>
      
      <div v-if="hasMore && !loading" class="load-more">
        <button class="load-more-btn" @click="loadMore">加载更多</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch, computed } from 'vue'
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
const viewMode = ref('all')
const loading = ref(false)
const hasMore = ref(true)
const currentPage = ref(0)
const expandedComments = ref({})
const comments = ref({})
const commentInputs = ref({})
const followingIds = ref([])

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

function isFollowingUser(userId) {
  return followingIds.value.includes(userId)
}

async function loadFollowingIds() {
  if (!authStore.isAuthenticated) return
  try {
    const response = await api.get('/follows/following')
    followingIds.value = response.data.map(u => u.id)
  } catch (error) {
    console.error('加载关注列表失败:', error)
  }
}

function resetAndLoad() {
  thoughts.value = []
  currentPage.value = 0
  hasMore.value = true
  loadThoughts()
}

async function loadThoughts(reset = false) {
  if (reset) {
    thoughts.value = []
    currentPage.value = 0
    hasMore.value = true
  }
  
  if (loading.value || !hasMore.value) return
  
  loading.value = true
  
  try {
    let url = ''
    if (viewMode.value === 'following' && authStore.isAuthenticated) {
      url = selectedFilter.value === 'all' 
        ? '/thoughts/public/following'
        : `/thoughts/public/following/category/${selectedFilter.value}`
    } else {
      url = selectedFilter.value === 'all' 
        ? '/thoughts/public'
        : `/thoughts/public/category/${selectedFilter.value}`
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

async function toggleFollow(userId) {
  if (!userId) return
  
  const isFollowing = isFollowingUser(userId)
  
  try {
    if (isFollowing) {
      await api.delete(`/follows/${userId}`)
      followingIds.value = followingIds.value.filter(id => id !== userId)
      toastStore.success('已取消关注')
    } else {
      await api.post(`/follows/${userId}`)
      followingIds.value.push(userId)
      toastStore.success('关注成功')
    }
  } catch (error) {
    console.error('操作失败:', error)
    toastStore.error('操作失败，请稍后重试')
  }
}

function startMessage(user) {
  if (!user) return
  router.push({ 
    path: '/messages', 
    query: { userId: user.id, username: user.username } 
  })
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

onMounted(() => {
  loadFollowingIds()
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
  background: var(--bg-primary);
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
  margin-bottom: 20px;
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

.view-toggle {
  display: flex;
  justify-content: center;
  gap: 10px;
  margin-bottom: 15px;
}

.view-btn {
  padding: 10px 24px;
  background: var(--bg-tertiary);
  color: var(--text-white);
  border: 1px solid var(--border-color);
  border-radius: 20px;
  cursor: pointer;
  font-size: 0.95rem;
  transition: var(--transition-normal);
}

.view-btn:hover {
  background: var(--bg-hover);
}

.view-btn.active {
  background: var(--text-white);
  color: var(--text-accent);
  border-color: var(--text-white);
  font-weight: 600;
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
  border: 1px solid var(--border-color);
  background: var(--bg-tertiary);
  color: var(--text-white);
  border-radius: 20px;
  cursor: pointer;
  transition: var(--transition-normal);
  font-size: 0.9rem;
}

.filter-chip:hover {
  background: var(--bg-hover);
}

.filter-chip.active {
  background: var(--text-white);
  color: var(--text-accent);
  border-color: var(--text-white);
  font-weight: 600;
}

.thoughts-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.thought-card {
  background: var(--bg-secondary);
  backdrop-filter: blur(10px);
  border-radius: 20px;
  padding: 25px;
  box-shadow: var(--shadow-primary);
  transition: var(--transition-normal);
}

.thought-card:hover {
  transform: translateY(-3px);
  box-shadow: var(--shadow-hover);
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
  background: var(--bg-button);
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
  color: var(--text-primary);
}

.user-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.category-tag {
  font-size: 0.8rem;
  color: var(--text-accent);
  background: rgba(34, 139, 34, 0.1);
  padding: 3px 10px;
  border-radius: 12px;
  width: fit-content;
}

.follow-mini-btn {
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 0.75rem;
  font-weight: 500;
  cursor: pointer;
  transition: var(--transition-fast);
  border: none;
}

.follow-mini-btn:not(.following) {
  background: var(--bg-button);
  color: white;
}

.follow-mini-btn.following {
  background: var(--bg-card);
  color: var(--text-muted);
  border: 1px solid var(--border-color);
}

.follow-mini-btn:hover {
  transform: scale(1.02);
}

.created-time {
  color: var(--text-light);
  font-size: 0.85rem;
}

.thought-content {
  color: var(--text-secondary);
  line-height: 1.8;
  margin-bottom: 15px;
  font-size: 1rem;
}

.thought-actions {
  display: flex;
  gap: 20px;
  padding-top: 15px;
  border-top: 1px solid var(--border-light);
  flex-wrap: wrap;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  background: none;
  border: none;
  cursor: pointer;
  color: var(--text-muted);
  font-size: 0.95rem;
  transition: var(--transition-fast);
}

.action-btn:hover {
  color: var(--text-accent);
}

.action-btn.liked {
  color: var(--text-danger);
}

.action-icon {
  font-size: 1.2rem;
}

.comments-section {
  margin-top: 15px;
  padding-top: 15px;
  border-top: var(--border-divider);
}

.comment-input-area {
  display: flex;
  gap: 10px;
  margin-bottom: 15px;
}

.comment-input {
  flex: 1;
  padding: 10px 15px;
  border: 1px solid var(--input-border);
  border-radius: 12px;
  resize: none;
  font-size: 0.95rem;
  font-family: inherit;
  background: var(--bg-card);
  color: var(--text-primary);
}

.comment-input:focus {
  outline: none;
  border-color: var(--input-focus-border);
}

.comment-submit-btn {
  padding: 10px 20px;
  background: var(--bg-button);
  color: white;
  border: none;
  border-radius: 12px;
  cursor: pointer;
  font-weight: 500;
  transition: var(--transition-fast);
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
  background: var(--bg-card);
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
  color: var(--text-accent);
  font-size: 0.9rem;
}

.comment-time {
  color: var(--text-light);
  font-size: 0.8rem;
}

.comment-content {
  color: var(--text-tertiary);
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
  background: var(--bg-tertiary);
  color: var(--text-white);
  border: 1px solid var(--border-color);
  border-radius: 25px;
  cursor: pointer;
  font-size: 1rem;
  transition: var(--transition-normal);
}

.load-more-btn:hover {
  background: var(--bg-hover);
}

.slide-enter-active,
.slide-leave-active {
  transition: all 0.3s ease;
}

.slide-enter-from,
.slide-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}

.list-enter-active,
.list-leave-active,
.list-move {
  transition: all 0.3s ease;
}

.list-enter-from {
  opacity: 0;
  transform: translateY(30px);
}

.list-leave-to {
  opacity: 0;
  transform: scale(0.95);
}

.list-leave-active {
  position: absolute;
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
  
  .view-toggle {
    flex-direction: column;
    align-items: center;
  }
  
  .view-btn {
    width: 200px;
  }
}
</style>

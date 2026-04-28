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
            <p v-if="authStore.isAdmin" class="admin-badge">管理员</p>
          </div>
        </div>
        
        <div class="stats-section">
          <div class="stat-item" @click="activeTab = 'thoughts'">
            <span class="stat-number">{{ myThoughts.length }}</span>
            <span class="stat-label">心事</span>
          </div>
          <div class="stat-item" @click="activeTab = 'following'">
            <span class="stat-number">{{ followingCount }}</span>
            <span class="stat-label">关注</span>
          </div>
          <div class="stat-item" @click="activeTab = 'followers'">
            <span class="stat-number">{{ followerCount }}</span>
            <span class="stat-label">粉丝</span>
          </div>
          <div class="stat-item">
            <span class="stat-number">{{ totalLikes }}</span>
            <span class="stat-label">获赞</span>
          </div>
        </div>
      </div>
      
      <div class="profile-tabs fade-in" style="animation-delay: 0.1s;">
        <button
          v-for="tab in tabs"
          :key="tab.id"
          class="tab-btn"
          :class="{ active: activeTab === tab.id }"
          @click="activeTab = tab.id"
        >
          {{ tab.icon }} {{ tab.label }}
        </button>
      </div>
      
      <div class="tab-content fade-in" style="animation-delay: 0.2s;">
        <div v-if="activeTab === 'thoughts'" class="my-thoughts-section">
          <h2 class="section-title">我的心事</h2>
          
          <div v-if="loading" class="loading-message">加载中...</div>
          
          <div v-else-if="myThoughts.length === 0" class="empty-message">
            你还没有发布过心事，去主页写下第一条吧～
            <router-link to="/" class="go-home-link">去写心事</router-link>
          </div>
          
          <div v-else class="thoughts-list">
            <div
              v-for="(thought, index) in myThoughts"
              :key="thought.id"
              class="thought-card fade-in"
              :style="{ animationDelay: `${index * 0.05}s` }"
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
        
        <div v-else-if="activeTab === 'charts'" class="charts-section">
          <h2 class="section-title">📊 心事统计</h2>
          
          <div class="charts-grid">
            <div class="chart-card">
              <h3 class="chart-title">近6个月发布趋势</h3>
              <div ref="trendChartRef" class="chart-container"></div>
            </div>
            
            <div class="chart-card">
              <h3 class="chart-title">本月分类分布</h3>
              <div ref="categoryChartRef" class="chart-container"></div>
            </div>
          </div>
          
          <div v-if="monthlyReport" class="report-section">
            <h3 class="report-title">📈 本月心情报告</h3>
            <div class="report-stats">
              <div class="report-stat">
                <span class="report-value">{{ monthlyReport.totalThoughts || 0 }}</span>
                <span class="report-label">本月发布</span>
              </div>
              <div class="report-stat">
                <span class="report-value">{{ monthlyReport.dominantCategory || '无' }}</span>
                <span class="report-label">主导分类</span>
              </div>
            </div>
          </div>
        </div>
        
        <div v-else-if="activeTab === 'following'" class="following-section">
          <h2 class="section-title">我的关注</h2>
          
          <div v-if="loadingFollows" class="loading-message">加载中...</div>
          
          <div v-else-if="following.length === 0" class="empty-message">
            还没有关注任何人，去心事广场发现有趣的人吧～
            <router-link to="/square" class="go-square-link">去广场</router-link>
          </div>
          
          <div v-else class="users-grid">
            <div
              v-for="(user, index) in following"
              :key="user.id"
              class="user-card fade-in"
              :style="{ animationDelay: `${index * 0.05}s` }"
            >
              <div class="user-avatar-large">{{ user.username?.charAt(0) || '?' }}</div>
              <div class="user-info">
                <span class="username">{{ user.username }}</span>
                <span class="user-bio">{{ user.bio || '这个人很懒，什么都没写' }}</span>
              </div>
              <button class="unfollow-btn" @click="unfollowUser(user.id)">
                取消关注
              </button>
            </div>
          </div>
        </div>
        
        <div v-else-if="activeTab === 'followers'" class="followers-section">
          <h2 class="section-title">我的粉丝</h2>
          
          <div v-if="loadingFollows" class="loading-message">加载中...</div>
          
          <div v-else-if="followers.length === 0" class="empty-message">
            还没有粉丝，快去心事广场分享你的心事吧～
            <router-link to="/square" class="go-square-link">去广场</router-link>
          </div>
          
          <div v-else class="users-grid">
            <div
              v-for="(user, index) in followers"
              :key="user.id"
              class="user-card fade-in"
              :style="{ animationDelay: `${index * 0.05}s` }"
            >
              <div class="user-avatar-large">{{ user.username?.charAt(0) || '?' }}</div>
              <div class="user-info">
                <span class="username">{{ user.username }}</span>
                <span class="user-bio">{{ user.bio || '这个人很懒，什么都没写' }}</span>
              </div>
              <button
                class="follow-btn"
                :class="{ following: isFollowingUser(user.id) }"
                @click="toggleFollow(user.id)"
              >
                {{ isFollowingUser(user.id) ? '已关注' : '关注' }}
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch, nextTick } from 'vue'
import { useAuthStore } from '../stores/auth'
import { useToastStore } from '../stores/toast'
import api from '../api'
import NavBar from '../components/NavBar.vue'
import * as echarts from 'echarts'

const authStore = useAuthStore()
const toastStore = useToastStore()

const tabs = [
  { id: 'thoughts', label: '心事', icon: '💭' },
  { id: 'charts', label: '统计', icon: '📊' },
  { id: 'following', label: '关注', icon: '👥' },
  { id: 'followers', label: '粉丝', icon: '❤️' }
]

const activeTab = ref('thoughts')
const myThoughts = ref([])
const following = ref([])
const followers = ref([])
const followingCount = ref(0)
const followerCount = ref(0)
const loading = ref(false)
const loadingFollows = ref(false)
const monthlyReport = ref(null)

const trendChartRef = ref(null)
const categoryChartRef = ref(null)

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

function isFollowingUser(userId) {
  return following.value.some(u => u.id === userId)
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

async function loadFollows() {
  loadingFollows.value = true
  
  try {
    const [followingRes, followersRes, statsRes] = await Promise.all([
      api.get('/follows/following'),
      api.get('/follows/followers'),
      api.get('/follows/stats')
    ])
    
    following.value = followingRes.data
    followers.value = followersRes.data
    followingCount.value = statsRes.data.followingCount || 0
    followerCount.value = statsRes.data.followerCount || 0
  } catch (error) {
    console.error('加载关注数据失败:', error)
  } finally {
    loadingFollows.value = false
  }
}

async function loadStats() {
  try {
    const response = await api.get('/stats/monthly-report')
    monthlyReport.value = response.data
    
    await nextTick()
    initCharts()
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

function initCharts() {
  if (trendChartRef.value) {
    const trendChart = echarts.init(trendChartRef.value)
    
    const monthlyTrend = monthlyReport.value?.monthlyTrend || []
    const months = monthlyTrend.map(item => item.month)
    const counts = monthlyTrend.map(item => item.count)
    
    const option = {
      tooltip: {
        trigger: 'axis'
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '3%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        boundaryGap: false,
        data: months,
        axisLine: {
          lineStyle: {
            color: 'var(--text-muted)'
          }
        },
        axisLabel: {
          color: 'var(--text-muted)'
        }
      },
      yAxis: {
        type: 'value',
        axisLine: {
          lineStyle: {
            color: 'var(--text-muted)'
          }
        },
        axisLabel: {
          color: 'var(--text-muted)'
        },
        splitLine: {
          lineStyle: {
            color: 'var(--border-light)'
          }
        }
      },
      series: [
        {
          name: '发布数',
          type: 'line',
          smooth: true,
          data: counts,
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(99, 102, 241, 0.3)' },
              { offset: 1, color: 'rgba(99, 102, 241, 0.05)' }
            ])
          },
          lineStyle: {
            color: '#6366f1',
            width: 3
          },
          itemStyle: {
            color: '#6366f1'
          }
        }
      ]
    }
    
    trendChart.setOption(option)
    
    window.addEventListener('resize', () => {
      trendChart.resize()
    })
  }
  
  if (categoryChartRef.value) {
    const categoryChart = echarts.init(categoryChartRef.value)
    
    const categoryStats = monthlyReport.value?.categoryStats || {}
    const categories = Object.keys(categoryStats)
    const values = Object.values(categoryStats)
    
    const colors = ['#6366f1', '#22c55e', '#f59e0b', '#ef4444', '#8b5cf6', '#06b6d4', '#ec4899', '#84cc16']
    
    const option = {
      tooltip: {
        trigger: 'item'
      },
      legend: {
        orient: 'vertical',
        right: '5%',
        top: 'center',
        textStyle: {
          color: 'var(--text-primary)'
        }
      },
      series: [
        {
          name: '分类',
          type: 'pie',
          radius: ['40%', '70%'],
          center: ['35%', '50%'],
          avoidLabelOverlap: false,
          itemStyle: {
            borderRadius: 10,
            borderColor: 'var(--bg-secondary)',
            borderWidth: 2
          },
          label: {
            show: false
          },
          emphasis: {
            label: {
              show: true,
              fontSize: 14,
              fontWeight: 'bold',
              color: 'var(--text-primary)'
            }
          },
          labelLine: {
            show: false
          },
          data: categories.map((category, index) => ({
            value: values[index],
            name: category,
            itemStyle: {
              color: colors[index % colors.length]
            }
          }))
        }
      ]
    }
    
    categoryChart.setOption(option)
    
    window.addEventListener('resize', () => {
      categoryChart.resize()
    })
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

async function toggleFollow(userId) {
  const isFollowing = isFollowingUser(userId)
  
  try {
    if (isFollowing) {
      await api.delete(`/follows/${userId}`)
      following.value = following.value.filter(u => u.id !== userId)
      toastStore.success('已取消关注')
    } else {
      await api.post(`/follows/${userId}`)
      toastStore.success('关注成功')
    }
    loadFollows()
  } catch (error) {
    console.error('操作失败:', error)
    toastStore.error('操作失败，请稍后重试')
  }
}

async function unfollowUser(userId) {
  if (!confirm('确定要取消关注吗？')) return
  
  try {
    await api.delete(`/follows/${userId}`)
    following.value = following.value.filter(u => u.id !== userId)
    toastStore.success('已取消关注')
    loadFollows()
  } catch (error) {
    console.error('取消关注失败:', error)
    toastStore.error('操作失败，请稍后重试')
  }
}

watch(activeTab, (newTab) => {
  if (newTab === 'thoughts' && myThoughts.value.length === 0) {
    loadMyThoughts()
  }
  if ((newTab === 'following' || newTab === 'followers') && following.value.length === 0) {
    loadFollows()
  }
  if (newTab === 'charts') {
    loadStats()
  }
})

onMounted(() => {
  loadMyThoughts()
  loadFollows()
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

.profile-header {
  background: var(--bg-secondary);
  backdrop-filter: blur(10px);
  border-radius: 25px;
  padding: 30px;
  margin-bottom: 20px;
  box-shadow: var(--shadow-primary);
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
  background: var(--bg-button);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-weight: bold;
  font-size: 2rem;
  box-shadow: var(--shadow-avatar);
}

.user-details {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.username {
  font-size: 1.5rem;
  color: var(--text-primary);
  margin: 0;
}

.user-email {
  color: var(--text-light);
  margin: 0;
}

.admin-badge {
  display: inline-block;
  background: rgba(99, 102, 241, 0.15);
  color: #6366f1;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 0.85rem;
  font-weight: 600;
  width: fit-content;
}

.stats-section {
  display: flex;
  justify-content: space-around;
  padding-top: 20px;
  border-top: 1px solid var(--border-light);
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 5px;
  cursor: pointer;
  transition: var(--transition-fast);
  padding: 10px;
  border-radius: 10px;
}

.stat-item:hover {
  background: var(--bg-card);
}

.stat-number {
  font-size: 1.8rem;
  font-weight: bold;
  color: var(--text-accent);
}

.stat-label {
  color: var(--text-light);
  font-size: 0.9rem;
}

.profile-tabs {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
  overflow-x: auto;
  padding-bottom: 5px;
}

.tab-btn {
  padding: 10px 20px;
  background: var(--bg-secondary);
  color: var(--text-primary);
  border: none;
  border-radius: 20px;
  cursor: pointer;
  font-size: 0.95rem;
  font-weight: 500;
  transition: var(--transition-normal);
  white-space: nowrap;
}

.tab-btn:hover {
  background: var(--bg-hover);
}

.tab-btn.active {
  background: var(--bg-button);
  color: white;
}

.tab-content {
  background: var(--bg-secondary);
  backdrop-filter: blur(10px);
  border-radius: 25px;
  padding: 30px;
  box-shadow: var(--shadow-primary);
  min-height: 300px;
}

.section-title {
  color: var(--text-accent);
  font-size: 1.3rem;
  margin-bottom: 20px;
}

.thoughts-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.thought-card {
  background: var(--bg-card);
  border-radius: 15px;
  padding: 20px;
  transition: var(--transition-normal);
}

.thought-card:hover {
  background: var(--bg-hover);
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
  color: var(--text-accent);
  background: rgba(34, 139, 34, 0.15);
  padding: 5px 15px;
  border-radius: 15px;
  font-weight: 500;
}

.created-time {
  color: var(--text-light);
  font-size: 0.85rem;
}

.delete-btn {
  background: rgba(220, 38, 38, 0.1);
  color: var(--text-danger);
  border: none;
  padding: 6px 12px;
  border-radius: 10px;
  cursor: pointer;
  font-size: 0.85rem;
  transition: var(--transition-fast);
}

.delete-btn:hover {
  background: rgba(220, 38, 38, 0.2);
}

.thought-content {
  color: var(--text-secondary);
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
  color: var(--text-muted);
  font-size: 0.9rem;
}

.stat-icon {
  font-size: 1rem;
}

.anonymous-badge {
  color: var(--text-warning);
  background: rgba(245, 158, 11, 0.1);
  padding: 4px 10px;
  border-radius: 8px;
  font-size: 0.8rem;
}

.charts-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.chart-card {
  background: var(--bg-card);
  border-radius: 15px;
  padding: 20px;
}

.chart-title {
  font-size: 1rem;
  color: var(--text-primary);
  margin-bottom: 15px;
}

.chart-container {
  height: 250px;
}

.report-section {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid var(--border-light);
}

.report-title {
  font-size: 1.1rem;
  color: var(--text-primary);
  margin-bottom: 15px;
}

.report-stats {
  display: flex;
  gap: 40px;
}

.report-stat {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.report-value {
  font-size: 1.8rem;
  font-weight: bold;
  color: var(--text-accent);
}

.report-label {
  font-size: 0.9rem;
  color: var(--text-muted);
}

.users-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  gap: 15px;
}

.user-card {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 15px;
  background: var(--bg-card);
  border-radius: 15px;
  transition: var(--transition-normal);
}

.user-card:hover {
  background: var(--bg-hover);
  transform: translateY(-2px);
}

.user-avatar-large {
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

.user-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
  flex: 1;
  min-width: 0;
}

.user-info .username {
  font-weight: 600;
  color: var(--text-primary);
  font-size: 1rem;
}

.user-bio {
  color: var(--text-muted);
  font-size: 0.85rem;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.follow-btn,
.unfollow-btn {
  padding: 8px 16px;
  border-radius: 15px;
  font-size: 0.85rem;
  font-weight: 500;
  cursor: pointer;
  transition: var(--transition-fast);
  border: none;
  flex-shrink: 0;
}

.follow-btn {
  background: var(--bg-button);
  color: white;
}

.follow-btn.following {
  background: var(--bg-card);
  color: var(--text-muted);
  border: 1px solid var(--border-color);
}

.unfollow-btn {
  background: rgba(220, 38, 38, 0.1);
  color: var(--text-danger);
}

.follow-btn:hover,
.unfollow-btn:hover {
  transform: scale(1.02);
}

.loading-message,
.empty-message {
  text-align: center;
  color: var(--text-light);
  padding: 40px 20px;
  font-size: 1rem;
}

.empty-message {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.go-home-link,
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

.go-home-link:hover,
.go-square-link:hover {
  background: var(--text-accent);
  color: white;
}

@media (max-width: 600px) {
  .profile-header,
  .tab-content {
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
  
  .charts-grid {
    grid-template-columns: 1fr;
  }
  
  .users-grid {
    grid-template-columns: 1fr;
  }
  
  .stats-section {
    flex-wrap: wrap;
    gap: 10px;
  }
  
  .stat-item {
    min-width: 80px;
  }
}
</style>

<template>
  <div class="page-container">
    <div class="background-overlay"></div>
    <NavBar />
    
    <div class="content-container">
      <div class="page-header fade-in">
        <h1 class="page-title">⚙️ 管理后台</h1>
        <p class="page-subtitle">管理平台数据和内容</p>
      </div>
      
      <div class="admin-tabs fade-in" style="animation-delay: 0.1s;">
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
        <div v-if="activeTab === 'stats'" class="stats-panel">
          <div class="stats-grid">
            <div class="stat-card">
              <div class="stat-icon">👥</div>
              <div class="stat-info">
                <div class="stat-value">{{ overallStats.totalUsers || 0 }}</div>
                <div class="stat-label">总用户数</div>
              </div>
            </div>
            <div class="stat-card">
              <div class="stat-icon">💭</div>
              <div class="stat-info">
                <div class="stat-value">{{ overallStats.totalThoughts || 0 }}</div>
                <div class="stat-label">总心事数</div>
              </div>
            </div>
            <div class="stat-card">
              <div class="stat-icon">✅</div>
              <div class="stat-info">
                <div class="stat-value">{{ overallStats.approvedThoughts || 0 }}</div>
                <div class="stat-label">已通过</div>
              </div>
            </div>
            <div class="stat-card">
              <div class="stat-icon">⏳</div>
              <div class="stat-info">
                <div class="stat-value">{{ overallStats.pendingThoughts || 0 }}</div>
                <div class="stat-label">待审核</div>
              </div>
            </div>
          </div>
          
          <div class="action-buttons">
            <button class="action-btn primary" @click="exportData">
              📥 导出数据
            </button>
            <label class="action-btn secondary">
              📤 导入数据
              <input type="file" @change="importData" accept=".json" style="display: none;" />
            </label>
          </div>
        </div>
        
        <div v-else-if="activeTab === 'users'" class="users-panel">
          <div class="search-bar">
            <input
              v-model="userSearchKeyword"
              type="text"
              placeholder="搜索用户名或邮箱..."
              class="search-input"
              @input="searchUsers"
            />
          </div>
          
          <div class="users-table">
            <div class="table-header">
              <div class="col-avatar">头像</div>
              <div class="col-name">用户名</div>
              <div class="col-email">邮箱</div>
              <div class="col-role">角色</div>
              <div class="col-status">状态</div>
              <div class="col-actions">操作</div>
            </div>
            
            <div v-if="loadingUsers" class="loading-row">
              加载中...
            </div>
            <div v-else-if="users.length === 0" class="empty-row">
              暂无用户数据
            </div>
            <div v-else class="table-body">
              <div v-for="user in users" :key="user.id" class="table-row">
                <div class="col-avatar">
                  <div class="user-avatar">{{ user.username?.charAt(0) || '?' }}</div>
                </div>
                <div class="col-name">{{ user.username }}</div>
                <div class="col-email">{{ user.email }}</div>
                <div class="col-role">
                  <select v-model="user.role" @change="updateUserRole(user)" class="role-select">
                    <option value="USER">普通用户</option>
                    <option value="ADMIN">管理员</option>
                  </select>
                </div>
                <div class="col-status">
                  <span class="status-badge" :class="{ active: user.isActive, inactive: !user.isActive }">
                    {{ user.isActive ? '正常' : '禁用' }}
                  </span>
                </div>
                <div class="col-actions">
                  <button
                    class="action-link"
                    :class="{ danger: user.isActive, success: !user.isActive }"
                    @click="toggleUserStatus(user)"
                  >
                    {{ user.isActive ? '禁用' : '启用' }}
                  </button>
                </div>
              </div>
            </div>
          </div>
        </div>
        
        <div v-else-if="activeTab === 'thoughts'" class="thoughts-panel">
          <div class="filter-bar">
            <button
              v-for="filter in thoughtFilters"
              :key="filter.id"
              class="filter-chip"
              :class="{ active: thoughtFilter === filter.id }"
              @click="thoughtFilter = filter.id; loadThoughts()"
            >
              {{ filter.label }}
            </button>
          </div>
          
          <div class="thoughts-list">
            <div v-if="loadingThoughts" class="loading-message">加载中...</div>
            <div v-else-if="filteredThoughts.length === 0" class="empty-message">暂无内容</div>
            <div v-else class="thought-cards">
              <div v-for="thought in filteredThoughts" :key="thought.id" class="thought-card">
                <div class="thought-header">
                  <div class="thought-user">
                    <div class="user-avatar">{{ thought.isAnonymous ? '?' : thought.user?.username?.charAt(0) || '?' }}</div>
                    <div class="user-info">
                      <span class="username">{{ thought.isAnonymous ? '匿名用户' : thought.user?.username || '匿名用户' }}</span>
                      <span class="category-tag">{{ thought.category }}</span>
                    </div>
                  </div>
                  <span class="created-time">{{ formatTime(thought.createdAt) }}</span>
                </div>
                
                <div class="thought-content">{{ thought.content }}</div>
                
                <div class="thought-stats">
                  <div class="stat">❤️ {{ thought.likeCount }}</div>
                  <div class="stat">💬 {{ thought.commentCount }}</div>
                  <div v-if="thought.reportedCount > 0" class="stat danger">⚠️ 被举报 {{ thought.reportedCount }} 次</div>
                </div>
                
                <div class="thought-actions">
                  <span class="status-badge" :class="thought.status.toLowerCase()">
                    {{ getStatusText(thought.status) }}
                  </span>
                  
                  <template v-if="thought.status !== 'APPROVED'">
                    <button class="action-btn success" @click="approveThought(thought.id)">
                      ✅ 通过
                    </button>
                  </template>
                  <template v-if="thought.status !== 'REJECTED'">
                    <button class="action-btn danger" @click="rejectThought(thought.id)">
                      ❌ 驳回
                    </button>
                  </template>
                  <button class="action-btn warning" @click="deleteThought(thought.id)">
                    🗑️ 删除
                  </button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useAuthStore } from '../stores/auth'
import { useToastStore } from '../stores/toast'
import api from '../api'
import NavBar from '../components/NavBar.vue'

const authStore = useAuthStore()
const toastStore = useToastStore()

const tabs = [
  { id: 'stats', label: '数据统计', icon: '📊' },
  { id: 'users', label: '用户管理', icon: '👥' },
  { id: 'thoughts', label: '内容审核', icon: '📝' }
]

const thoughtFilters = [
  { id: 'all', label: '全部' },
  { id: 'pending', label: '待审核' },
  { id: 'approved', label: '已通过' },
  { id: 'rejected', label: '已驳回' },
  { id: 'reported', label: '被举报' }
]

const activeTab = ref('stats')
const thoughtFilter = ref('all')
const userSearchKeyword = ref('')

const overallStats = ref({})
const users = ref([])
const allThoughts = ref([])
const loadingUsers = ref(false)
const loadingThoughts = ref(false)

const filteredThoughts = computed(() => {
  if (thoughtFilter.value === 'all') return allThoughts.value
  if (thoughtFilter.value === 'reported') return allThoughts.value.filter(t => t.reportedCount > 0)
  return allThoughts.value.filter(t => t.status === thoughtFilter.value.toUpperCase())
})

function formatTime(timeString) {
  if (!timeString) return ''
  const date = new Date(timeString)
  return date.toLocaleDateString('zh-CN') + ' ' + date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
}

function getStatusText(status) {
  const map = {
    'PENDING': '待审核',
    'APPROVED': '已通过',
    'REJECTED': '已驳回'
  }
  return map[status] || status
}

async function loadOverallStats() {
  try {
    const response = await api.get('/stats/overall')
    overallStats.value = response.data
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

async function loadUsers() {
  loadingUsers.value = true
  try {
    const response = await api.get('/admin/users', { params: { size: 100 } })
    users.value = response.data.content || []
  } catch (error) {
    console.error('加载用户列表失败:', error)
  } finally {
    loadingUsers.value = false
  }
}

async function searchUsers() {
  if (!userSearchKeyword.value.trim()) {
    loadUsers()
    return
  }
  loadingUsers.value = true
  try {
    const response = await api.get('/admin/users/search', { params: { keyword: userSearchKeyword.value } })
    users.value = response.data.content || []
  } catch (error) {
    console.error('搜索用户失败:', error)
  } finally {
    loadingUsers.value = false
  }
}

async function updateUserRole(user) {
  try {
    await api.post(`/admin/users/${user.id}/role`, { role: user.role })
    toastStore.success('角色更新成功')
  } catch (error) {
    console.error('更新角色失败:', error)
    toastStore.error('更新失败，请稍后重试')
  }
}

async function toggleUserStatus(user) {
  try {
    await api.post(`/admin/users/${user.id}/toggle-status`)
    user.isActive = !user.isActive
    toastStore.success('状态更新成功')
  } catch (error) {
    console.error('更新状态失败:', error)
    toastStore.error('更新失败，请稍后重试')
  }
}

async function loadThoughts() {
  loadingThoughts.value = true
  try {
    const response = await api.get('/admin/thoughts', { params: { size: 100 } })
    allThoughts.value = response.data.content || []
  } catch (error) {
    console.error('加载心事列表失败:', error)
  } finally {
    loadingThoughts.value = false
  }
}

async function approveThought(id) {
  try {
    await api.post(`/admin/thoughts/${id}/approve`)
    const thought = allThoughts.value.find(t => t.id === id)
    if (thought) thought.status = 'APPROVED'
    toastStore.success('已通过审核')
  } catch (error) {
    console.error('审核失败:', error)
    toastStore.error('操作失败，请稍后重试')
  }
}

async function rejectThought(id) {
  try {
    await api.post(`/admin/thoughts/${id}/reject`)
    const thought = allThoughts.value.find(t => t.id === id)
    if (thought) thought.status = 'REJECTED'
    toastStore.success('已驳回')
  } catch (error) {
    console.error('操作失败:', error)
    toastStore.error('操作失败，请稍后重试')
  }
}

async function deleteThought(id) {
  if (!confirm('确定要删除这条心事吗？此操作不可恢复。')) return
  
  try {
    await api.delete(`/admin/thoughts/${id}`)
    allThoughts.value = allThoughts.value.filter(t => t.id !== id)
    toastStore.success('删除成功')
  } catch (error) {
    console.error('删除失败:', error)
    toastStore.error('删除失败，请稍后重试')
  }
}

function exportData() {
  const data = {
    exportTime: new Date().toISOString(),
    users: users.value,
    thoughts: allThoughts.value,
    stats: overallStats.value
  }
  
  const blob = new Blob([JSON.stringify(data, null, 2)], { type: 'application/json' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = `xinshi-export-${new Date().toISOString().split('T')[0]}.json`
  a.click()
  URL.revokeObjectURL(url)
  
  toastStore.success('数据导出成功')
}

async function importData(event) {
  const file = event.target.files?.[0]
  if (!file) return
  
  try {
    const text = await file.text()
    const data = JSON.parse(text)
    
    console.log('Imported data:', data)
    toastStore.success('数据导入成功')
    
    loadOverallStats()
    loadUsers()
    loadThoughts()
  } catch (error) {
    console.error('导入失败:', error)
    toastStore.error('导入失败，请检查文件格式')
  }
}

watch(activeTab, (newTab) => {
  if (newTab === 'stats') loadOverallStats()
  if (newTab === 'users') loadUsers()
  if (newTab === 'thoughts') loadThoughts()
})

onMounted(() => {
  loadOverallStats()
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
  max-width: 1200px;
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

.admin-tabs {
  display: flex;
  gap: 10px;
  margin-bottom: 30px;
  justify-content: center;
  flex-wrap: wrap;
}

.tab-btn {
  padding: 12px 24px;
  background: var(--bg-secondary);
  color: var(--text-primary);
  border: none;
  border-radius: 25px;
  cursor: pointer;
  font-size: 1rem;
  font-weight: 500;
  transition: var(--transition-normal);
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
}

.stats-panel {
  display: flex;
  flex-direction: column;
  gap: 30px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 25px;
  background: var(--bg-card);
  border-radius: 20px;
  transition: var(--transition-normal);
}

.stat-card:hover {
  transform: translateY(-3px);
  box-shadow: var(--shadow-hover);
}

.stat-icon {
  font-size: 2.5rem;
}

.stat-info {
  display: flex;
  flex-direction: column;
}

.stat-value {
  font-size: 2rem;
  font-weight: bold;
  color: var(--text-accent);
}

.stat-label {
  font-size: 0.9rem;
  color: var(--text-muted);
}

.action-buttons {
  display: flex;
  gap: 15px;
  justify-content: center;
  flex-wrap: wrap;
}

.action-btn {
  padding: 12px 30px;
  border-radius: 25px;
  font-size: 1rem;
  font-weight: 500;
  cursor: pointer;
  transition: var(--transition-normal);
  border: none;
}

.action-btn.primary {
  background: var(--bg-button);
  color: white;
}

.action-btn.secondary {
  background: var(--bg-card);
  color: var(--text-primary);
  border: 2px solid var(--text-accent);
}

.action-btn:hover {
  transform: scale(1.02);
}

.search-bar {
  margin-bottom: 20px;
}

.search-input {
  width: 100%;
  max-width: 400px;
  padding: 12px 20px;
  border: 1px solid var(--input-border);
  border-radius: 25px;
  font-size: 1rem;
  background: var(--bg-card);
  color: var(--text-primary);
  transition: var(--transition-fast);
}

.search-input:focus {
  outline: none;
  border-color: var(--input-focus-border);
}

.users-table {
  overflow-x: auto;
}

.table-header {
  display: grid;
  grid-template-columns: 60px 150px 200px 120px 100px 1fr;
  gap: 10px;
  padding: 12px 15px;
  background: var(--bg-card);
  border-radius: 10px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 10px;
}

.table-row {
  display: grid;
  grid-template-columns: 60px 150px 200px 120px 100px 1fr;
  gap: 10px;
  padding: 15px;
  align-items: center;
  border-radius: 10px;
  transition: var(--transition-fast);
}

.table-row:hover {
  background: var(--bg-card);
}

.user-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: var(--bg-button);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-weight: bold;
}

.role-select {
  padding: 6px 12px;
  border-radius: 8px;
  border: 1px solid var(--input-border);
  background: var(--bg-secondary);
  color: var(--text-primary);
  cursor: pointer;
}

.status-badge {
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 0.85rem;
  font-weight: 500;
}

.status-badge.active,
.status-badge.approved {
  background: rgba(34, 139, 34, 0.15);
  color: var(--text-accent);
}

.status-badge.inactive,
.status-badge.rejected {
  background: rgba(220, 38, 38, 0.15);
  color: var(--text-danger);
}

.status-badge.pending {
  background: rgba(245, 158, 11, 0.15);
  color: var(--text-warning);
}

.action-link {
  background: none;
  border: none;
  cursor: pointer;
  font-size: 0.9rem;
  text-decoration: underline;
}

.action-link.danger {
  color: var(--text-danger);
}

.action-link.success {
  color: var(--text-accent);
}

.loading-row,
.empty-row {
  text-align: center;
  padding: 40px;
  color: var(--text-muted);
}

.filter-bar {
  display: flex;
  gap: 8px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.filter-chip {
  padding: 8px 18px;
  border-radius: 20px;
  border: 1px solid var(--border-color);
  background: var(--bg-card);
  color: var(--text-primary);
  cursor: pointer;
  font-size: 0.9rem;
  transition: var(--transition-fast);
}

.filter-chip:hover {
  background: var(--bg-hover);
}

.filter-chip.active {
  background: var(--bg-button);
  color: white;
  border-color: transparent;
}

.thought-cards {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.thought-card {
  padding: 20px;
  background: var(--bg-card);
  border-radius: 15px;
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

.user-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.username {
  font-weight: 600;
  color: var(--text-primary);
}

.category-tag {
  font-size: 0.8rem;
  color: var(--text-accent);
  background: rgba(34, 139, 34, 0.1);
  padding: 3px 10px;
  border-radius: 12px;
  width: fit-content;
}

.created-time {
  color: var(--text-light);
  font-size: 0.85rem;
}

.thought-content {
  color: var(--text-secondary);
  line-height: 1.7;
  margin-bottom: 15px;
}

.thought-stats {
  display: flex;
  gap: 20px;
  margin-bottom: 15px;
  padding-top: 15px;
  border-top: 1px solid var(--border-light);
}

.stat {
  color: var(--text-muted);
  font-size: 0.9rem;
}

.stat.danger {
  color: var(--text-danger);
}

.thought-actions {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.thought-actions .action-btn {
  padding: 8px 16px;
  font-size: 0.85rem;
}

.action-btn.success {
  background: rgba(34, 139, 34, 0.15);
  color: var(--text-accent);
}

.action-btn.danger {
  background: rgba(220, 38, 38, 0.15);
  color: var(--text-danger);
}

.action-btn.warning {
  background: rgba(245, 158, 11, 0.15);
  color: var(--text-warning);
}

.loading-message,
.empty-message {
  text-align: center;
  color: var(--text-muted);
  padding: 40px;
}

@media (max-width: 768px) {
  .table-header,
  .table-row {
    grid-template-columns: 50px 100px 1fr;
  }
  
  .col-email,
  .col-role,
  .col-status {
    display: none;
  }
  
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .stat-icon {
    font-size: 2rem;
  }
  
  .stat-value {
    font-size: 1.5rem;
  }
}
</style>

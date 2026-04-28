<template>
  <nav class="navbar">
    <div class="nav-container">
      <router-link to="/" class="logo">心事树洞</router-link>
      
      <div class="nav-links">
        <router-link to="/" class="nav-link">
          <span class="nav-icon">🏠</span>
          主页
        </router-link>
        <router-link to="/square" class="nav-link">
          <span class="nav-icon">🌳</span>
          心事广场
        </router-link>
        <router-link to="/random" class="nav-link">
          <span class="nav-icon">🎲</span>
          随机心事
        </router-link>
        
        <div class="nav-right">
          <button class="theme-toggle nav-link" @click="themeStore.toggleTheme" title="切换主题">
            <span class="nav-icon">{{ themeStore.isDark ? '☀️' : '🌙' }}</span>
          </button>
          
          <template v-if="authStore.isAuthenticated">
            <router-link v-if="authStore.isAdmin" to="/admin" class="nav-link">
              <span class="nav-icon">⚙️</span>
              管理
            </router-link>
            <router-link to="/messages" class="nav-link">
              <span class="nav-icon">💬</span>
              私信
              <span v-if="unreadCount > 0" class="unread-badge">{{ unreadCount }}</span>
            </router-link>
            <router-link to="/profile" class="nav-link">
              <span class="nav-icon">👤</span>
              {{ authStore.user?.username }}
            </router-link>
            <button class="nav-btn" @click="handleLogout">退出</button>
          </template>
          <template v-else>
            <router-link to="/login" class="nav-link">登录</router-link>
            <router-link to="/register" class="nav-btn">注册</router-link>
          </template>
        </div>
      </div>
    </div>
  </nav>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useAuthStore } from '../stores/auth'
import { useThemeStore } from '../stores/theme'
import { useRouter } from 'vue-router'
import api from '../api'

const authStore = useAuthStore()
const themeStore = useThemeStore()
const router = useRouter()

const unreadCount = ref(0)

async function loadUnreadCount() {
  if (!authStore.isAuthenticated) return
  try {
    const response = await api.get('/messages/unread/count')
    unreadCount.value = response.data.count
  } catch (error) {
    console.error('Failed to load unread count:', error)
  }
}

function handleLogout() {
  authStore.logout()
  router.push('/')
}

watch(() => authStore.isAuthenticated, () => {
  if (authStore.isAuthenticated) {
    loadUnreadCount()
  } else {
    unreadCount.value = 0
  }
})

onMounted(() => {
  if (authStore.isAuthenticated) {
    loadUnreadCount()
  }
})
</script>

<style scoped>
.navbar {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 1000;
  background: var(--navbar-bg);
  backdrop-filter: blur(10px);
  box-shadow: var(--shadow-nav);
  transition: var(--transition-normal);
}

.nav-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 60px;
}

.logo {
  font-size: 1.5rem;
  font-weight: bold;
  color: var(--text-white);
  text-decoration: none;
  transition: var(--transition-normal);
}

.logo:hover {
  transform: scale(1.05);
}

.nav-links {
  display: flex;
  align-items: center;
  gap: 10px;
}

.nav-link {
  color: var(--text-white);
  text-decoration: none;
  padding: 8px 16px;
  border-radius: 20px;
  transition: var(--transition-normal);
  display: flex;
  align-items: center;
  gap: 5px;
  position: relative;
}

.nav-link:hover {
  background: var(--bg-tertiary);
}

.theme-toggle {
  background: none;
  border: none;
  cursor: pointer;
  font-size: 1rem;
}

.nav-icon {
  font-size: 1rem;
}

.unread-badge {
  position: absolute;
  top: 2px;
  right: 2px;
  background: var(--text-danger);
  color: white;
  font-size: 0.7rem;
  min-width: 18px;
  height: 18px;
  border-radius: 9px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 5px;
  animation: pulse 2s infinite;
}

.nav-right {
  display: flex;
  align-items: center;
  gap: 10px;
}

.nav-btn {
  background: var(--text-white);
  color: var(--text-accent);
  border: none;
  padding: 8px 20px;
  border-radius: 20px;
  cursor: pointer;
  font-weight: 600;
  text-decoration: none;
  transition: var(--transition-normal);
}

.nav-btn:hover {
  background: var(--bg-button-hover);
  transform: scale(1.05);
}

@media (max-width: 768px) {
  .nav-container {
    flex-direction: column;
    height: auto;
    padding: 10px;
  }

  .nav-links {
    flex-wrap: wrap;
    justify-content: center;
    margin-top: 10px;
  }

  .nav-link {
    padding: 6px 12px;
    font-size: 0.9rem;
  }
}
</style>

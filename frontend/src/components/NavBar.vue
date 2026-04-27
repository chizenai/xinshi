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
          <template v-if="authStore.isAuthenticated">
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
import { useAuthStore } from '../stores/auth'
import { useRouter } from 'vue-router'

const authStore = useAuthStore()
const router = useRouter()

function handleLogout() {
  authStore.logout()
  router.push('/')
}
</script>

<style scoped>
.navbar {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 1000;
  background: rgba(34, 139, 34, 0.85);
  backdrop-filter: blur(10px);
  box-shadow: 0 2px 20px rgba(0, 0, 0, 0.1);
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
  color: white;
  text-decoration: none;
  transition: transform 0.3s ease;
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
  color: white;
  text-decoration: none;
  padding: 8px 16px;
  border-radius: 20px;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 5px;
}

.nav-link:hover {
  background: rgba(255, 255, 255, 0.2);
}

.nav-icon {
  font-size: 1rem;
}

.nav-right {
  display: flex;
  align-items: center;
  gap: 10px;
}

.nav-btn {
  background: white;
  color: #228B22;
  border: none;
  padding: 8px 20px;
  border-radius: 20px;
  cursor: pointer;
  font-weight: 600;
  text-decoration: none;
  transition: all 0.3s ease;
}

.nav-btn:hover {
  background: #f0f0f0;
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

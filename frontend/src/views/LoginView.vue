<template>
  <div class="page-container">
    <div class="background-overlay"></div>
    <NavBar />
    
    <div class="login-container fade-in">
      <div class="login-card">
        <h1 class="login-title">登录</h1>
        <p class="login-subtitle">欢迎回来，继续记录你的心事</p>
        
        <form @submit.prevent="handleLogin" class="login-form">
          <div class="form-group">
            <label class="form-label">用户名</label>
            <input
              v-model="form.username"
              type="text"
              class="form-input"
              placeholder="请输入用户名"
              required
            />
          </div>
          
          <div class="form-group">
            <label class="form-label">密码</label>
            <input
              v-model="form.password"
              type="password"
              class="form-input"
              placeholder="请输入密码"
              required
            />
          </div>
          
          <div v-if="error" class="error-message">{{ error }}</div>
          
          <button type="submit" class="login-btn" :disabled="loading">
            {{ loading ? '登录中...' : '登录' }}
          </button>
        </form>
        
        <div class="login-footer">
          <span>还没有账号？</span>
          <router-link to="/register" class="register-link">立即注册</router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import NavBar from '../components/NavBar.vue'

const form = ref({
  username: '',
  password: ''
})

const loading = ref(false)
const error = ref('')

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()

if (route.query.message) {
  error.value = route.query.message
}

async function handleLogin() {
  loading.value = true
  error.value = ''
  
  const result = await authStore.login(form.value.username, form.value.password)
  
  loading.value = false
  
  if (result.success) {
    const redirect = route.query.redirect || '/'
    router.push(redirect)
  } else {
    error.value = result.message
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
  background: linear-gradient(135deg, rgba(34, 139, 34, 0.9), rgba(144, 238, 144, 0.9));
  z-index: -1;
}

.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: calc(100vh - 80px);
  padding: 20px;
}

.login-card {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-radius: 20px;
  padding: 40px;
  width: 100%;
  max-width: 400px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.2);
}

.login-title {
  font-size: 2rem;
  color: #228B22;
  text-align: center;
  margin-bottom: 10px;
}

.login-subtitle {
  color: #666;
  text-align: center;
  margin-bottom: 30px;
}

.login-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.form-label {
  color: #333;
  font-weight: 500;
}

.form-input {
  padding: 14px 20px;
  border: 2px solid #e0e0e0;
  border-radius: 12px;
  font-size: 1rem;
  transition: all 0.3s ease;
}

.form-input:focus {
  outline: none;
  border-color: #228B22;
  box-shadow: 0 0 0 3px rgba(34, 139, 34, 0.1);
}

.error-message {
  color: #dc2626;
  background: rgba(220, 38, 38, 0.1);
  padding: 10px;
  border-radius: 8px;
  text-align: center;
}

.login-btn {
  background: linear-gradient(135deg, #228B22, #32CD32);
  color: white;
  border: none;
  padding: 14px 30px;
  border-radius: 12px;
  font-size: 1rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
}

.login-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 10px 30px rgba(34, 139, 34, 0.3);
}

.login-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.login-footer {
  text-align: center;
  margin-top: 30px;
  color: #666;
}

.register-link {
  color: #228B22;
  text-decoration: none;
  font-weight: 600;
  margin-left: 5px;
}

.register-link:hover {
  text-decoration: underline;
}
</style>

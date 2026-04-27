<template>
  <div class="page-container">
    <div class="background-overlay"></div>
    <NavBar />
    
    <div class="register-container fade-in">
      <div class="register-card">
        <h1 class="register-title">注册</h1>
        <p class="register-subtitle">创建账号，开始记录你的心事</p>
        
        <form @submit.prevent="handleRegister" class="register-form">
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
            <label class="form-label">邮箱</label>
            <input
              v-model="form.email"
              type="email"
              class="form-input"
              placeholder="请输入邮箱"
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
          
          <div class="form-group">
            <label class="form-label">确认密码</label>
            <input
              v-model="form.confirmPassword"
              type="password"
              class="form-input"
              placeholder="请再次输入密码"
              required
            />
          </div>
          
          <div v-if="error" class="error-message">{{ error }}</div>
          
          <button type="submit" class="register-btn" :disabled="loading">
            {{ loading ? '注册中...' : '注册' }}
          </button>
        </form>
        
        <div class="register-footer">
          <span>已有账号？</span>
          <router-link to="/login" class="login-link">立即登录</router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import NavBar from '../components/NavBar.vue'

const form = ref({
  username: '',
  email: '',
  password: '',
  confirmPassword: ''
})

const loading = ref(false)
const error = ref('')

const router = useRouter()
const authStore = useAuthStore()

async function handleRegister() {
  if (form.value.password !== form.value.confirmPassword) {
    error.value = '两次输入的密码不一致'
    return
  }
  
  loading.value = true
  error.value = ''
  
  const result = await authStore.register(
    form.value.username,
    form.value.password,
    form.value.email
  )
  
  loading.value = false
  
  if (result.success) {
    router.push('/login?registered=true')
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

.register-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: calc(100vh - 80px);
  padding: 20px;
}

.register-card {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-radius: 20px;
  padding: 40px;
  width: 100%;
  max-width: 400px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.2);
}

.register-title {
  font-size: 2rem;
  color: #228B22;
  text-align: center;
  margin-bottom: 10px;
}

.register-subtitle {
  color: #666;
  text-align: center;
  margin-bottom: 30px;
}

.register-form {
  display: flex;
  flex-direction: column;
  gap: 15px;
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

.register-btn {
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

.register-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 10px 30px rgba(34, 139, 34, 0.3);
}

.register-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.register-footer {
  text-align: center;
  margin-top: 30px;
  color: #666;
}

.login-link {
  color: #228B22;
  text-decoration: none;
  font-weight: 600;
  margin-left: 5px;
}

.login-link:hover {
  text-decoration: underline;
}
</style>

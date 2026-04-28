<template>
  <div class="home-container">
    <div class="background-wrapper">
      <div 
        class="tree-background"
        :style="{ backgroundImage: `url(${treeImage})` }"
      ></div>
      <div class="background-overlay"></div>
    </div>
    
    <div class="falling-leaves" ref="leavesContainer">
      <div
        v-for="leaf in leaves"
        :key="leaf.id"
        class="leaf"
        :style="getLeafStyle(leaf)"
      >
        {{ leaf.emoji }}
      </div>
    </div>
    
    <NavBar />
    
    <div class="content-container">
      <div class="hero-section fade-in">
        <h1 class="main-title">写下你的心事</h1>
        <p class="subtitle">让心事随风飘散，让温暖留在心间</p>
      </div>
      
      <div class="input-section fade-in" style="animation-delay: 0.2s;">
        <div class="glass-input-container">
          <textarea
            v-model="thoughtContent"
            class="glass-textarea"
            placeholder="在这里写下你的心事..."
            rows="4"
          ></textarea>
          
          <div class="input-actions">
            <div class="category-selector">
              <span class="category-label">分类：</span>
              <div class="category-chips">
                <button
                  v-for="category in categories"
                  :key="category"
                  class="category-chip"
                  :class="{ active: selectedCategory === category }"
                  @click="selectedCategory = category"
                >
                  {{ category }}
                </button>
              </div>
            </div>
            
            <div class="anonymous-option">
              <label class="checkbox-label">
                <input
                  v-model="isAnonymous"
                  type="checkbox"
                  class="anonymous-checkbox"
                />
                <span class="checkmark"></span>
                匿名发布
              </label>
            </div>
            
            <button
              class="submit-btn"
              @click="submitThought"
              :disabled="submitting || !thoughtContent.trim()"
            >
              {{ submitting ? '发布中...' : '发布心事' }}
            </button>
          </div>
        </div>
      </div>
      
      <div class="quick-links fade-in" style="animation-delay: 0.4s;">
        <router-link to="/square" class="quick-link-card">
          <span class="link-icon">🌳</span>
          <span class="link-text">心事广场</span>
          <span class="link-desc">看看大家的心事</span>
        </router-link>
        
        <router-link to="/random" class="quick-link-card">
          <span class="link-icon">🎲</span>
          <span class="link-text">随机心事</span>
          <span class="link-desc">抽取一份心事</span>
        </router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import { useToastStore } from '../stores/toast'
import { useThemeStore } from '../stores/theme'
import api from '../api'
import NavBar from '../components/NavBar.vue'

const authStore = useAuthStore()
const toastStore = useToastStore()
const router = useRouter()
const themeStore = useThemeStore()

const thoughtContent = ref('')
const selectedCategory = ref('生活')
const isAnonymous = ref(false)
const submitting = ref(false)

const leavesContainer = ref(null)
const leaves = ref([])

const dayTreeImage = 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=a%20serene%20big%20tree%20in%20a%20peaceful%20forest%20with%20soft%20sunlight%20filtering%20through%20leaves%2C%20nature%20background%2C%20green%20tones%2C%20healing%20atmosphere&image_size=landscape_16_9'
const nightTreeImage = 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=a%20mysterious%20big%20tree%20at%20night%20under%20starry%20sky%2C%20moonlight%20shining%20through%20silhouette%20leaves%2C%20dark%20blue%20and%20purple%20tones%2C%20peaceful%20night%20atmosphere&image_size=landscape_16_9'

const treeImage = computed(() => themeStore.isDark ? nightTreeImage : dayTreeImage)

const categories = ['工作', '学习', '社交', '家庭', '爱情', '友情', '生活', '其他']

const leafEmojis = ['🍂', '🍃', '🌿', '🍁']

function getLeafStyle(leaf) {
  return {
    left: `${leaf.startX}%`,
    animationDelay: `${leaf.delay}s`,
    animationDuration: `${leaf.duration}s`,
    fontSize: `${leaf.size}px`,
    opacity: leaf.opacity
  }
}

function createLeaf(index) {
  return {
    id: index,
    emoji: leafEmojis[Math.floor(Math.random() * leafEmojis.length)],
    startX: Math.random() * 100,
    delay: Math.random() * 5,
    duration: 8 + Math.random() * 7,
    size: 15 + Math.random() * 25,
    opacity: 0.6 + Math.random() * 0.4
  }
}

function initLeaves() {
  const leafCount = 25
  leaves.value = Array.from({ length: leafCount }, (_, i) => createLeaf(i))
}

async function submitThought() {
  if (!authStore.isAuthenticated) {
    toastStore.warning('请先登录后再发布心事')
    router.push({ path: '/login', query: { redirect: '/' } })
    return
  }

  if (!thoughtContent.value.trim()) {
    toastStore.warning('请输入心事内容')
    return
  }

  submitting.value = true

  try {
    await api.post('/thoughts', {
      content: thoughtContent.value,
      category: selectedCategory.value,
      isAnonymous: isAnonymous.value
    })

    thoughtContent.value = ''
    toastStore.success('心事发布成功！')
  } catch (error) {
    console.error('发布失败:', error)
    if (error.response?.status === 401) {
      toastStore.warning('请先登录后再发布心事')
      router.push({ path: '/login', query: { redirect: '/' } })
    } else {
      toastStore.error('发布失败，请稍后重试')
    }
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  initLeaves()
})

onUnmounted(() => {
  leaves.value = []
})
</script>

<style scoped>
.home-container {
  min-height: 100vh;
  position: relative;
  overflow: hidden;
}

.background-wrapper {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: -2;
}

.tree-background {
  width: 100%;
  height: 100%;
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
}

.background-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: var(--bg-primary);
}

.falling-leaves {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
  z-index: 1;
  overflow: hidden;
}

.leaf {
  position: absolute;
  top: -50px;
  animation: fall linear infinite;
  will-change: transform;
}

@keyframes fall {
  0% {
    transform: translateY(0) rotate(0deg) translateX(0);
  }
  25% {
    transform: translateY(25vh) rotate(90deg) translateX(30px);
  }
  50% {
    transform: translateY(50vh) rotate(180deg) translateX(-20px);
  }
  75% {
    transform: translateY(75vh) rotate(270deg) translateX(25px);
  }
  100% {
    transform: translateY(110vh) rotate(360deg) translateX(-10px);
  }
}

.content-container {
  position: relative;
  z-index: 10;
  padding-top: 100px;
  padding-bottom: 50px;
  min-height: 100vh;
}

.hero-section {
  text-align: center;
  margin-bottom: 50px;
}

.main-title {
  font-size: 4rem;
  font-weight: bold;
  color: var(--text-white);
  text-shadow: 2px 2px 10px rgba(0, 0, 0, 0.5);
  margin-bottom: 15px;
  letter-spacing: 5px;
}

.subtitle {
  font-size: 1.3rem;
  color: rgba(255, 255, 255, 0.9);
  text-shadow: 1px 1px 5px rgba(0, 0, 0, 0.3);
}

.input-section {
  display: flex;
  justify-content: center;
  padding: 0 20px;
  margin-bottom: 40px;
}

.glass-input-container {
  width: 100%;
  max-width: 700px;
  background: var(--bg-secondary);
  backdrop-filter: blur(20px);
  border-radius: 25px;
  padding: 30px;
  border: 1px solid var(--border-color);
  box-shadow: var(--shadow-primary);
}

.glass-textarea {
  width: 100%;
  padding: 20px;
  border: 1px solid var(--input-border);
  border-radius: 15px;
  background: var(--bg-tertiary);
  color: var(--text-primary);
  font-size: 1.1rem;
  resize: none;
  outline: none;
  transition: var(--transition-normal);
  font-family: inherit;
}

.glass-textarea:focus {
  box-shadow: 0 0 0 3px rgba(var(--text-accent), 0.3);
  border-color: var(--input-focus-border);
}

.glass-textarea::placeholder {
  color: var(--text-muted);
}

.input-actions {
  margin-top: 20px;
}

.category-selector {
  margin-bottom: 15px;
}

.category-label {
  color: var(--text-white);
  font-weight: 500;
  margin-right: 10px;
  text-shadow: 1px 1px 3px rgba(0, 0, 0, 0.3);
}

.category-chips {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 10px;
}

.category-chip {
  padding: 8px 16px;
  border: 1px solid var(--border-color);
  background: var(--bg-tertiary);
  color: var(--text-white);
  border-radius: 20px;
  cursor: pointer;
  transition: var(--transition-normal);
  font-size: 0.9rem;
}

.category-chip:hover {
  background: var(--bg-hover);
}

.category-chip.active {
  background: var(--bg-button);
  border-color: transparent;
  color: white;
}

.anonymous-option {
  margin-bottom: 15px;
}

.checkbox-label {
  display: flex;
  align-items: center;
  color: var(--text-white);
  cursor: pointer;
  text-shadow: 1px 1px 3px rgba(0, 0, 0, 0.3);
}

.anonymous-checkbox {
  display: none;
}

.checkmark {
  width: 20px;
  height: 20px;
  border: 2px solid var(--border-color);
  border-radius: 4px;
  margin-right: 8px;
  position: relative;
  transition: var(--transition-fast);
}

.anonymous-checkbox:checked + .checkmark {
  background: var(--bg-button);
  border-color: transparent;
}

.anonymous-checkbox:checked + .checkmark::after {
  content: '✓';
  position: absolute;
  color: white;
  font-size: 14px;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
}

.submit-btn {
  width: 100%;
  padding: 15px;
  background: var(--bg-button);
  color: white;
  border: none;
  border-radius: 12px;
  font-size: 1.1rem;
  font-weight: 600;
  cursor: pointer;
  transition: var(--transition-normal);
}

.submit-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: var(--shadow-hover);
}

.submit-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.quick-links {
  display: flex;
  justify-content: center;
  gap: 30px;
  padding: 0 20px;
  flex-wrap: wrap;
}

.quick-link-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 25px 40px;
  background: var(--bg-tertiary);
  backdrop-filter: blur(10px);
  border-radius: 20px;
  border: 1px solid var(--border-color);
  text-decoration: none;
  color: var(--text-white);
  transition: var(--transition-normal);
  min-width: 180px;
}

.quick-link-card:hover {
  background: var(--bg-hover);
  transform: translateY(-5px);
  box-shadow: var(--shadow-hover);
}

.link-icon {
  font-size: 2.5rem;
  margin-bottom: 10px;
}

.link-text {
  font-size: 1.1rem;
  font-weight: 600;
  margin-bottom: 5px;
}

.link-desc {
  font-size: 0.85rem;
  opacity: 0.8;
}

@media (max-width: 768px) {
  .main-title {
    font-size: 2.5rem;
    letter-spacing: 2px;
  }

  .subtitle {
    font-size: 1rem;
  }

  .glass-input-container {
    padding: 20px;
  }

  .category-chips {
    gap: 5px;
  }

  .category-chip {
    padding: 6px 12px;
    font-size: 0.8rem;
  }

  .quick-links {
    flex-direction: column;
    align-items: center;
    gap: 15px;
  }

  .quick-link-card {
    width: 100%;
    max-width: 280px;
  }
}
</style>

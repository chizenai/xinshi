<template>
  <div class="app-container">
    <Toast />
    <router-view />
  </div>
</template>

<script setup>
import Toast from './components/Toast.vue'
</script>

<style scoped>
.app-container {
  min-height: 100vh;
  position: relative;
}
</style>

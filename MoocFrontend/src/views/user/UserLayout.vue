<template>
  <div class="user-layout">
    <!-- 统一导航栏，仅在指定路由下显示完整菜单 -->
    <nav class="navbar" v-if="showFullNav">
      <div class="nav-container">
        <div class="nav-logo">
          <img src="/images/logo.svg" alt="Logo" class="logo-img" />
          <span class="logo-text">高校排名&MOOC评论可视化平台</span>
        </div>
        <div class="nav-menu">
          <router-link to="/user" class="nav-item" :class="{ active: $route.path === '/user' }">首页</router-link>
          <router-link to="/user/schools" class="nav-item" :class="{ active: $route.path === '/user/schools' }">高校排名</router-link>
          <router-link to="/user/mooc" class="nav-item" :class="{ active: $route.path === '/user/mooc' }">MOOC</router-link>
        </div>
        <div class="nav-user">
          <UserInfoPopover />
        </div>
      </div>
    </nav>
    
    <!-- 简化版顶部，用于分析和评论页面 -->
    <div class="top-header" v-else>
      <div class="header-container">
        <div class="header-logo">
          <img src="/images/logo.svg" alt="Logo" class="logo-img" />
          <span class="logo-text">高校排名&MOOC评论可视化平台</span>
        </div>
      </div>
    </div>

    <!-- 子路由内容区域 -->
    <router-view></router-view>
    <ChatWidget />
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import UserInfoPopover from '@/components/UserInfoPopover.vue'
import ChatWidget from '@/components/ChatWidget.vue'

const route = useRoute()

// 判断是否显示完整的导航栏（包含菜单项）
const showFullNav = computed(() => {
  // 分析页面和评论页面不显示完整导航栏
  return !route.path.includes('/analysis/') && !route.path.includes('/comments/')
})
</script>

<style scoped>
.user-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

/* 导航栏样式 */
.navbar, .top-header {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  background: linear-gradient(135deg, #4a90e2 0%, #357abd 100%);
  backdrop-filter: blur(20px);
  border-bottom: 1px solid rgba(0, 0, 0, 0.1);
  z-index: 1000;
  transition: all 0.3s ease;
}

.nav-container, .header-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px;
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.header-container {
  justify-content: flex-start;
}

.nav-logo, .header-logo {
  display: flex;
  align-items: center;
  gap: 12px;
}

.logo-img {
  width: 32px;
  height: 32px;
}

.logo-text {
  font-size: 18px;
  font-weight: 600;
  color: #ffffff;
}

.nav-menu {
  display: flex;
  gap: 32px;
}

.nav-item {
  color: #ffffff;
  text-decoration: none;
  font-size: 16px;
  font-weight: 400;
  padding: 8px 16px;
  border-radius: 8px;
  transition: all 0.3s ease;
  position: relative;
  display: flex;
  align-items: center;
  height: 40px;
  line-height: 1.5;
}

.nav-item:hover {
  background: rgba(255, 255, 255, 0.2);
  color: #ffffff;
}

.nav-item.active {
  color: #ffffff;
  font-weight: 500;
  background: rgba(255, 255, 255, 0.2);
}

.nav-item.active::after {
  content: '';
  position: absolute;
  bottom: -2px;
  left: 16px;
  right: 16px;
  height: 2px;
  background: #ffffff;
  border-radius: 1px;
}

.nav-user {
  display: flex;
  align-items: center;
}
</style>

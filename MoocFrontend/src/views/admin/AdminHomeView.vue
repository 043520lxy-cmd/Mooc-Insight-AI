<template>
  <div class="admin-home-view">
    <el-container>
      <!-- 顶部导航栏 -->
      <el-header class="header">
        <div class="header-content">
          <h1>高校排名&MOOC评论可视化平台 - 管理后台</h1>
          <div class="header-actions">
            <UserInfoPopover />
          </div>
        </div>
      </el-header>
      
      <el-container>
        <!-- 左侧导航菜单 -->
        <el-aside class="sidebar" width="250px">
          <div class="sidebar-fixed">
            <el-menu
              :default-active="activeMenu"
              class="sidebar-menu"
              @select="handleMenuSelect"
              router
            >
              <el-menu-item index="/admin/dashboard">
                <el-icon><House /></el-icon>
                <span>首页</span>
              </el-menu-item>
              <el-menu-item index="/admin/users">
                <el-icon><User /></el-icon>
                <span>用户管理</span>
              </el-menu-item>
              <el-menu-item index="/admin/sync">
                <el-icon><Refresh /></el-icon>
                <span>同步管理</span>
              </el-menu-item>
            </el-menu>
          </div>
        </el-aside>
        
        <!-- 主内容区域 -->
        <el-main class="main-content">
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { User, House, Refresh } from '@element-plus/icons-vue'
import UserInfoPopover from '../../components/UserInfoPopover.vue'

export default {
  name: 'AdminHomeView',
  components: {
    User,
    House,
    Refresh,
    UserInfoPopover
  },
  setup() {
    const router = useRouter()
    const route = useRoute()
    
    // 当前激活的菜单项
    const activeMenu = computed(() => {
      return route.path
    })
    
    // 处理菜单选择
    const handleMenuSelect = (index) => {
      router.push(index)
    }
    
    onMounted(() => {
      // 如果当前路径是 /admin，重定向到 dashboard
      if (route.path === '/admin') {
        router.push('/admin/dashboard')
      }
    })
    
    return {
      activeMenu,
      handleMenuSelect
    }
  }
}
</script>

<style scoped>
.admin-home-view {
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
}

.header {
  background: linear-gradient(135deg, #4a90e2 0%, #357abd 100%);
  color: white;
  padding: 0;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  backdrop-filter: blur(20px);
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 1000;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 100%;
  padding: 0 24px;
  max-width: 1200px;
  margin: 0 auto;
}

.header h1 {
  margin: 0;
  font-size: 24px;
  font-weight: 600;
  color: #ffffff;
  letter-spacing: -0.02em;
}

.sidebar {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  box-shadow: 4px 0 20px rgba(0, 0, 0, 0.08);
  position: fixed;
  top: 60px;
  left: 0;
  width: 250px;
  height: calc(100vh - 60px);
  border-right: 1px solid rgba(255, 255, 255, 0.2);
  z-index: 999;
}

.sidebar-fixed {
  width: 100%;
  height: 100%;
  background: transparent;
  overflow: hidden;
}

.sidebar-menu {
  border-right: none;
  height: 100%;
  background: transparent;
}

.sidebar-menu .el-menu-item {
  height: 56px;
  line-height: 56px;
  font-size: 16px;
  font-weight: 500;
  border-bottom: 1px solid rgba(0, 0, 0, 0.05);
  margin: 4px 12px;
  border-radius: 12px;
  transition: all 0.3s ease;
  color: #1d1d1f;
}

.sidebar-menu .el-menu-item:hover {
  background: rgba(74, 144, 226, 0.1);
  color: #4a90e2;
  transform: translateX(4px);
}

.sidebar-menu .el-menu-item.is-active {
  background: linear-gradient(135deg, #4a90e2 0%, #357abd 100%);
  color: #ffffff;
  border-right: none;
  box-shadow: 0 4px 15px rgba(74, 144, 226, 0.3);
}

.sidebar-menu .el-menu-item .el-icon {
  margin-right: 12px;
  font-size: 18px;
}

.main-content {
  background: transparent;
  padding: 24px;
  overflow-y: auto;
  margin-left: 250px;
  margin-top: 60px;
  min-height: calc(100vh - 60px);
}

@media (max-width: 768px) {
  .header-content {
    padding: 0 16px;
  }
  
  .header h1 {
    font-size: 18px;
  }
  
  .sidebar {
    width: 200px !important;
  }
  
  .main-content {
    padding: 16px;
    margin-left: 200px;
  }
  
  .sidebar-menu .el-menu-item {
    margin: 4px 8px;
    font-size: 14px;
  }
}
</style>
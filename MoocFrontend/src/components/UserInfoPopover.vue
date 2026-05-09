<template>
  <el-popover
    placement="bottom-end"
    :width="300"
    trigger="click"
    popper-class="user-info-popover"
  >
    <template #reference>
      <div class="user-trigger">
        <el-avatar 
          :size="32" 
          :src="getAvatarUrlLocal(userInfo.userAvatar)"
          class="user-avatar"
        >
          <el-icon><User /></el-icon>
        </el-avatar>
        <span class="username">{{ userInfo.userName || userInfo.userAccount || '用户' }}</span>
        <el-icon class="arrow-icon"><ArrowDown /></el-icon>
      </div>
    </template>
    
    <div class="user-info-content" v-loading="loading">
      <div class="user-header">
        <el-avatar 
          :size="60" 
          :src="getAvatarUrlLocal(userInfo.userAvatar)"
          class="user-avatar-large"
        >
          <el-icon><User /></el-icon>
        </el-avatar>
        <div class="user-basic">
          <div class="user-name">{{ userInfo.userName || userInfo.userAccount || '用户' }}</div>
          <div class="user-role">
            <el-tag :type="userInfo.userRole === 0 ? 'danger' : 'primary'" size="small">
              {{ userInfo.userRole === 0 ? '管理员' : '普通用户' }}
            </el-tag>
          </div>
        </div>
      </div>
      
      <el-divider style="margin: 12px 0;" />
      
      <div class="user-details">
        <div class="detail-item">
          <span class="label">账号：</span>
          <span class="value">{{ userInfo.userAccount || '-' }}</span>
        </div>
        <div class="detail-item">
          <span class="label">邮箱：</span>
          <span class="value">{{ userInfo.userEmail || '-' }}</span>
        </div>
        <div class="detail-item">
          <span class="label">注册时间：</span>
          <span class="value">{{ formatDate(userInfo.createTime) }}</span>
        </div>
      </div>
      
      <el-divider style="margin: 12px 0;" />
      
      <div class="user-actions">
        <el-button type="primary" size="small" @click="editProfile" class="action-button">
          <el-icon><Edit /></el-icon>
          编辑资料
        </el-button>
        <el-button type="danger" size="small" @click="logout" class="action-button">
          <el-icon><SwitchButton /></el-icon>
          退出登录
        </el-button>
      </div>
    </div>
  </el-popover>
  
  <!-- 编辑资料弹窗 -->
  <EditProfileDialog
    v-model="showEditDialog"
    :user-info="userInfo"
    @success="handleEditSuccess"
  />
</template>

<script>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  User, 
  ArrowDown, 
  Edit, 
  SwitchButton 
} from '@element-plus/icons-vue'
import request from '../utils/request'
import EditProfileDialog from './EditProfileDialog.vue'
import { getAvatarUrl } from '../utils/apiConfig'

export default {
  name: 'UserInfoPopover',
  components: {
    User,
    ArrowDown,
    Edit,
    SwitchButton,
    EditProfileDialog
  },
  setup() {
    const router = useRouter()
    const loading = ref(false)
    const userInfo = ref({})
    const showEditDialog = ref(false)
    
    // 获取用户信息
    const fetchUserInfo = async () => {
      loading.value = true
      try {
        const response = await request.get('/user/profile')
        if (response.code === 200) {
          userInfo.value = response.data
        }
      } catch (error) {
        console.error('获取用户信息失败:', error)
      } finally {
        loading.value = false
      }
    }
    
    // 编辑资料
    const editProfile = () => {
      showEditDialog.value = true
    }
    
    // 编辑成功回调
    const handleEditSuccess = (updatedUserInfo) => {
      userInfo.value = { ...userInfo.value, ...updatedUserInfo }
    }
    
    // 退出登录
    const logout = async () => {
      try {
        await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        // 清除localStorage和sessionStorage中的登录信息
        localStorage.removeItem('token')
        localStorage.removeItem('userInfo')
        sessionStorage.removeItem('token')
        sessionStorage.removeItem('userInfo')
        sessionStorage.removeItem('window_id')
        ElMessage.success('退出登录成功')
        router.push('/login')
      } catch {
        // 用户取消
      }
    }
    
    // 获取头像URL - 使用动态配置
    const getAvatarUrlLocal = getAvatarUrl
    
    // 格式化日期
    const formatDate = (dateString) => {
      if (!dateString) return '-'
      const date = new Date(dateString)
      return date.toLocaleDateString('zh-CN')
    }
    
    // 监听头像更新事件
    const handleAvatarUpdate = (event) => {
      if (event.detail && event.detail.userAvatar) {
        userInfo.value.userAvatar = event.detail.userAvatar
      }
    }
    
    onMounted(() => {
      fetchUserInfo()
      // 添加头像更新事件监听器
      window.addEventListener('userAvatarUpdated', handleAvatarUpdate)
    })
    
    onUnmounted(() => {
      // 移除事件监听器
      window.removeEventListener('userAvatarUpdated', handleAvatarUpdate)
    })
    
    return {
      loading,
      userInfo,
      showEditDialog,
      fetchUserInfo,
      editProfile,
      handleEditSuccess,
      logout,
      getAvatarUrlLocal,
      formatDate
    }
  }
}
</script>

<style scoped>
.user-trigger {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 8px 12px;
  border-radius: 8px;
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
}

.user-trigger::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(255, 255, 255, 0.1);
  opacity: 0;
  transition: opacity 0.3s ease;
  border-radius: 8px;
}

.user-trigger:hover::before {
  opacity: 1;
}

.user-trigger:active {
  transform: scale(0.98);
  transition: transform 0.1s ease;
}

.user-avatar {
  margin-right: 8px;
  transition: transform 0.3s ease;
}

.user-trigger:hover .user-avatar {
  transform: scale(1.05);
}

.username {
  color: white;
  font-size: 14px;
  margin-right: 4px;
  font-weight: 500;
  transition: color 0.3s ease;
}

.arrow-icon {
  color: white;
  font-size: 12px;
  transition: transform 0.3s ease;
}

.user-trigger:hover .arrow-icon {
  transform: rotate(180deg);
}

.user-info-content {
  padding: 0;
}

.user-header {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f0f0f0;
}

.user-avatar-large {
  border: 3px solid #0071e3;
  box-shadow: 0 8px 25px rgba(0, 113, 227, 0.3);
}

.user-basic {
  flex: 1;
}

.user-name {
  font-size: 18px;
  font-weight: 700;
  color: #1d1d1f;
  margin-bottom: 6px;
  background: linear-gradient(135deg, #0071e3 0%, #00a8ff 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.user-role {
  margin-bottom: 4px;
}

.user-details {
  margin-bottom: 16px;
  background: #f5f7fa;
  padding: 16px;
  border-radius: 12px;
  border: 1px solid rgba(0, 113, 227, 0.05);
}

.detail-item {
  display: flex;
  justify-content: space-between;
  margin-bottom: 10px;
  font-size: 13px;
  padding: 4px 0;
}

.detail-item:last-child {
  margin-bottom: 0;
}

.label {
  color: #6e6e73;
  font-weight: 600;
  min-width: 60px;
}

.value {
  color: #1d1d1f;
  max-width: 180px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  font-weight: 500;
}

.user-actions {
  margin-top: 16px;
  display: flex;
  flex-direction: column;
  gap: 10px;
  align-items: stretch;
}

.action-button {
  width: 100% !important;
  margin: 0 !important;
  border-radius: 10px;
  font-weight: 500;
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 12px 16px;
  border: none;
}

.action-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.15);
}

.action-button:active {
  transform: translateY(0);
  transition: transform 0.1s ease;
}

.action-button.el-button--primary {
  background: #0071e3;
  color: white;
  border: none;
}

.action-button.el-button--primary:hover {
  background: #0056b3;
  box-shadow: 0 8px 25px rgba(0, 113, 227, 0.3);
}

.action-button.el-button--danger {
  background: #ff3b30;
  color: white;
  border: none;
}

.action-button.el-button--danger:hover {
  background: #d70015;
  box-shadow: 0 8px 25px rgba(255, 59, 48, 0.3);
}

.action-button .el-icon {
  font-size: 14px;
}
</style>

<style>
.user-info-popover {
  padding: 20px !important;
  border-radius: 20px !important;
  box-shadow: 0 20px 40px rgba(0, 113, 227, 0.15) !important;
  border: 1px solid rgba(0, 113, 227, 0.1) !important;
  backdrop-filter: blur(20px);
  background: rgba(255, 255, 255, 0.95) !important;
  z-index: 2000 !important;
}

.user-info-popover .el-divider {
  margin: 16px 0 !important;
  border-color: #f0f0f0 !important;
}
</style>
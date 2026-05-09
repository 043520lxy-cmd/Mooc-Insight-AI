<template>
  <div class="dashboard-view">
    <div class="dashboard-header">
      <h2>系统概览</h2>
    </div>
    
    <!-- 统计卡片 -->
    <div class="stats-grid">
      <el-card class="stat-card" v-loading="loading">
        <div class="stat-content">
          <div class="stat-icon users">
            <el-icon><User /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.totalUsers }}</div>
            <div class="stat-label">存量用户</div>
          </div>
        </div>
      </el-card>
      
      <el-card class="stat-card" v-loading="loading">
        <div class="stat-content">
          <div class="stat-icon courses">
            <el-icon><Reading /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.totalCourses }}</div>
            <div class="stat-label">收录课程</div>
          </div>
        </div>
      </el-card>
      
      <el-card class="stat-card" v-loading="loading">
        <div class="stat-content">
          <div class="stat-icon schools">
            <el-icon><School /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.totalSchools }}</div>
            <div class="stat-label">学校总数</div>
          </div>
        </div>
      </el-card>
      
      <el-card class="stat-card" v-loading="loading">
        <div class="stat-content">
          <div class="stat-icon teachers">
            <el-icon><Avatar /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.totalTeachers }}</div>
            <div class="stat-label">教师总数</div>
          </div>
        </div>
      </el-card>
    </div>
    
    <!-- 详细信息区域 -->
    <div class="details-section">
      <el-row :gutter="20">
        <!-- 用户统计详情 -->
        <el-col :span="12">
          <el-card class="detail-card">
            <template #header>
              <div class="card-header">
                <el-icon><User /></el-icon>
                <span>用户统计详情</span>
              </div>
            </template>
            <div class="detail-content" v-loading="loading">
              <div class="detail-item">
                <span class="label">管理员数：</span>
                <span class="value warning">{{ stats.adminUsers }}</span>
              </div>
              <div class="detail-item">
                <span class="label">禁用用户：</span>
                <span class="value danger">{{ stats.inactiveUsers }}</span>
              </div>
              <div class="detail-item">
                <span class="label">今日新增：</span>
                <span class="value info">{{ stats.todayNewUsers }}</span>
              </div>
            </div>
          </el-card>
        </el-col>
        
        <!-- 课程统计详情 -->
        <el-col :span="12">
          <el-card class="detail-card">
            <template #header>
              <div class="card-header">
                <el-icon><Reading /></el-icon>
                <span>课程统计详情</span>
              </div>
            </template>
            <div class="detail-content" v-loading="loading">
              <div class="detail-item">
                <span class="label">已获取评论课程数：</span>
                <span class="value success">{{ stats.coursesWithComments }}</span>
              </div>
              <div class="detail-item">
                <span class="label">情感平均评分：</span>
                <span class="value warning">{{ stats.averageRating }}</span>
              </div>
              <div class="detail-item">
                <span class="label">总评论数：</span>
                <span class="value info">{{ stats.totalComments }}</span>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
    

  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Reading, School, Avatar, Operation, Refresh, RefreshRight } from '@element-plus/icons-vue'
import { getSystemStats } from '../../api/admin'
import request from '../../utils/request'

export default {
  name: 'DashboardView',
  components: {
    User,
    Reading,
    School,
    Avatar,
    Operation,
    Refresh,
    RefreshRight
  },
  setup() {
    const router = useRouter()
    const loading = ref(false)
    
    const stats = reactive({
      totalUsers: 0,
      totalCourses: 0,
      totalSchools: 0,
      totalTeachers: 0,
      activeUsers: 0,
      inactiveUsers: 0,
      adminUsers: 0,
      todayNewUsers: 0,
      coursesWithComments: 0,
      totalComments: 0,
      todayComments: 0,
      averageRating: '0.0'
    })
    
    // 获取统计数据
    const fetchStats = async () => {
      loading.value = true
      try {
        const response = await getSystemStats()
        if (response.code === 200) {
          Object.assign(stats, response.data)
        }
      } catch (error) {
        console.error('获取统计数据失败:', error)
        ElMessage.error('获取统计数据失败')
      } finally {
        loading.value = false
      }
    }
    
    // 刷新统计数据
    const refreshStats = () => {
      fetchStats()
      ElMessage.success('数据已刷新')
    }
    
    // 跳转到用户管理
    const goToUserManage = () => {
      router.push('/admin/users')
    }
    
    // 跳转到同步管理
    const goToSyncManage = () => {
      router.push('/admin/sync')
    }
    
    onMounted(() => {
      fetchStats()
    })
    
    return {
      loading,
      stats,
      refreshStats,
      goToUserManage,
      goToSyncManage
    }
  }
}
</script>

<style scoped>
.dashboard-view {
  padding: 0;
}

.dashboard-header {
  margin-bottom: 32px;
}

.dashboard-header h2 {
  margin: 0 0 8px 0;
  font-size: 40px;
  font-weight: 700;
  color: #1d1d1f;
  letter-spacing: -0.02em;
}

.subtitle {
  margin: 0;
  color: #6e6e73;
  font-size: 18px;
  font-weight: 400;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 24px;
  margin-bottom: 40px;
}

.stat-card {
  border: none;
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(20px);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.2);
  transition: all 0.4s ease;
  overflow: hidden;
  position: relative;
}

.stat-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(74, 144, 226, 0.05), transparent);
  transition: left 0.6s ease;
}

.stat-card:hover::before {
  left: 100%;
}

.stat-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.12);
  border-color: #4a90e2;
}

.stat-content {
  display: flex;
  align-items: center;
  padding: 24px;
  position: relative;
  z-index: 1;
}

.stat-icon {
  width: 64px;
  height: 64px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20px;
  font-size: 28px;
  color: white;
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.15);
}

.stat-icon.users {
  background: linear-gradient(135deg, #4a90e2 0%, #357abd 100%);
}

.stat-icon.courses {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.stat-icon.schools {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.stat-icon.teachers {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 36px;
  font-weight: 700;
  color: #1d1d1f;
  line-height: 1;
  margin-bottom: 8px;
}

.stat-label {
  font-size: 16px;
  color: #6e6e73;
  font-weight: 500;
}

.details-section {
  margin-bottom: 40px;
}

.detail-card {
  border: none;
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(20px);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.2);
  transition: all 0.4s ease;
  overflow: hidden;
  position: relative;
}

.detail-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(74, 144, 226, 0.05), transparent);
  transition: left 0.6s ease;
}

.detail-card:hover::before {
  left: 100%;
}

.detail-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 16px 40px rgba(0, 0, 0, 0.12);
  border-color: #4a90e2;
}

.card-header {
  display: flex;
  align-items: center;
  font-weight: 600;
  color: #1d1d1f;
  font-size: 18px;
}

.card-header .el-icon {
  margin-right: 12px;
  font-size: 20px;
  color: #4a90e2;
}

.detail-content {
  padding: 16px 0;
  position: relative;
  z-index: 1;
}

.detail-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 0;
  border-bottom: 1px solid rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
}

.detail-item:last-child {
  border-bottom: none;
}

.detail-item:hover {
  background: rgba(74, 144, 226, 0.02);
  padding-left: 8px;
  margin: 0 -8px;
  border-radius: 8px;
}

.detail-item .label {
  font-size: 16px;
  color: #6e6e73;
  font-weight: 500;
}

.detail-item .value {
  font-size: 18px;
  font-weight: 600;
}

.value.success {
  color: #43e97b;
  background: linear-gradient(135deg, #43e97b, #38f9d7);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.value.danger {
  color: #f5576c;
  background: linear-gradient(135deg, #f093fb, #f5576c);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.value.warning {
  color: #e6a23c;
  background: linear-gradient(135deg, #ffeaa7, #fdcb6e);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.value.primary {
  color: #4a90e2;
  background: linear-gradient(135deg, #4a90e2, #357abd);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.value.info {
  color: #6e6e73;
  font-weight: 600;
}

.quick-actions {
  margin-bottom: 24px;
}

.action-card {
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.action-buttons {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.action-buttons .el-button {
  flex: 1;
  min-width: 120px;
}

@media (max-width: 768px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }
  
  .action-buttons {
    flex-direction: column;
  }
  
  .action-buttons .el-button {
    width: 100%;
  }
}
</style>
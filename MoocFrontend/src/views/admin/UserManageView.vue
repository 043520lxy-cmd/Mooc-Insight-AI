<template>
  <div class="user-manage-view">
    <div class="page-header">
      <h2>用户管理</h2>
    </div>
    
    <div class="page-content">
          <!-- 统计信息 -->
          <div class="stats-grid">
            <el-card class="stat-card" v-loading="loading" @click="filterByType('total')">
              <div class="stat-content">
                <div class="stat-icon users">
                  <el-icon><User /></el-icon>
                </div>
                <div class="stat-info">
                  <div class="stat-value">{{ stats.totalUsers }}</div>
                  <div class="stat-label">总用户数</div>
                </div>
              </div>
            </el-card>
            
            <el-card class="stat-card" v-loading="loading" @click="filterByType('inactive')">
              <div class="stat-content">
                <div class="stat-icon inactive">
                  <el-icon><Lock /></el-icon>
                </div>
                <div class="stat-info">
                  <div class="stat-value">{{ stats.inactiveUsers }}</div>
                  <div class="stat-label">禁用用户</div>
                </div>
              </div>
            </el-card>
            
            <el-card class="stat-card" v-loading="loading" @click="filterByType('admin')">
              <div class="stat-content">
                <div class="stat-icon admins">
                  <el-icon><UserFilled /></el-icon>
                </div>
                <div class="stat-info">
                  <div class="stat-value">{{ stats.adminUsers }}</div>
                  <div class="stat-label">管理员数</div>
                </div>
              </div>
            </el-card>
          </div>
          
          <!-- 用户管理面板 -->
          <div class="user-panel">
            <!-- 搜索区域 -->
            <div class="search-section">
              <el-form :model="searchForm" inline>
                <el-form-item label="关键词">
                  <el-input
                    v-model="searchForm.keyword"
                    placeholder="请输入账号或昵称"
                    clearable
                    style="width: 200px"
                  />
                </el-form-item>
                <el-form-item label="角色">
                  <el-select
                    v-model="searchForm.role"
                    placeholder="请选择角色"
                    clearable
                    style="width: 150px"
                  >
                    <el-option label="管理员" value="0" />
                    <el-option label="普通用户" value="1" />
                  </el-select>
                </el-form-item>
                <el-form-item label="状态">
                  <el-select
                    v-model="searchForm.status"
                    placeholder="请选择状态"
                    clearable
                    style="width: 150px"
                  >
                    <el-option label="正常" value="0" />
                    <el-option label="禁用" value="1" />
                  </el-select>
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="handleSearch" :icon="Search">
                    搜索
                  </el-button>
                  <el-button @click="handleReset" :icon="RefreshRight">
                    重置
                  </el-button>
                </el-form-item>
              </el-form>
            </div>
            
            <!-- 分隔线 -->
            <el-divider />
            
            <!-- 用户列表区域 -->
            <div class="table-section">
            <el-table
              :data="userList"
              v-loading="loading"
              stripe
              style="width: 100%"
            >
              <el-table-column prop="userAccount" label="账号" width="120" />
              <el-table-column label="昵称" width="200">
                <template #default="{ row }">
                  <div style="display: flex; align-items: center; gap: 8px;">
                    <el-avatar :src="getAvatarUrl(row.userAvatar)" :size="30" v-if="row.userAvatar && row.userAvatar.trim() !== ''" />
                    <el-avatar :size="30" v-else>
                      <el-icon><User /></el-icon>
                    </el-avatar>
                    <span>{{ row.userName }}</span>
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="userEmail" label="邮箱" width="200" />
              <el-table-column prop="userRole" label="角色" width="100">
                <template #default="{ row }">
                  <el-tag :type="row.userRole === 0 ? 'danger' : 'primary'">
                    {{ row.userRole === 0 ? '管理员' : '普通用户' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="userStatus" label="状态" width="100">
                <template #default="{ row }">
                  <el-tag :type="row.userStatus === 0 ? 'success' : 'danger'">
                    {{ row.userStatus === 0 ? '正常' : '禁用' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="createTime" label="注册时间" width="180">
                <template #default="{ row }">
                  {{ formatDate(row.createTime) }}
                </template>
              </el-table-column>
              <el-table-column prop="updateTime" label="更新时间" width="180">
                <template #default="{ row }">
                  {{ row.updateTime ? formatDate(row.updateTime) : '-' }}
                </template>
              </el-table-column>
              <el-table-column label="操作" width="200" fixed="right">
                <template #default="{ row }">
                  <el-button
                    v-if="row.userStatus === 0"
                    type="warning"
                    size="small"
                    @click="handleUpdateStatus(row, 1)"
                  >
                    禁用
                  </el-button>
                  <el-button
                    v-else
                    type="success"
                    size="small"
                    @click="handleUpdateStatus(row, 0)"
                  >
                    启用
                  </el-button>
                  <el-button
                    type="danger"
                    size="small"
                    @click="handleDelete(row)"
                    :disabled="row.userRole === 0"
                  >
                    删除
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
            
            <!-- 分页 -->
            <div class="pagination-section">
              <el-pagination
                v-model:current-page="pagination.page"
                v-model:page-size="pagination.size"
                :page-sizes="[10, 20, 50, 100]"
                :total="pagination.total"
                layout="total, sizes, prev, pager, next, jumper"
                @size-change="handleSizeChange"
                @current-change="handlePageChange"
              />
            </div>
            </div>
          </div>
          
    </div>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, RefreshRight, Refresh, User, Lock, UserFilled } from '@element-plus/icons-vue'
import { getAllUsers, updateUserStatus, deleteUser } from '../../api/admin'
import request from '../../utils/request'
import { getAvatarUrl as buildAvatarUrl } from '@/utils/apiConfig'

export default {
  name: 'UserManageView',
  components: {
    Search,
    RefreshRight,
    User,
    Lock,
    UserFilled
  },
  setup() {
    const loading = ref(false)
    const userList = ref([])
    
    const searchForm = reactive({
      keyword: '',
      role: '',
      status: ''
    })
    
    const pagination = reactive({
      page: 1,
      size: 20,
      total: 0
    })
    
    const stats = reactive({
      totalUsers: 0,
      activeUsers: 0,
      inactiveUsers: 0,
      adminUsers: 0
    })
    
    // 获取用户列表
    const fetchUserList = async () => {
      loading.value = true
      try {
        const params = {
          page: pagination.page,
          size: pagination.size,
          ...searchForm
        }
        
        const response = await getAllUsers(params)
        if (response.code === 200) {
          let users = response.data // 后端直接返回用户数组
          
          // 管理员排在最上面，其他用户按ID升序排列
          users.sort((a, b) => {
            if (a.userRole === 0 && b.userRole !== 0) return -1
            if (a.userRole !== 0 && b.userRole === 0) return 1
            // 如果都不是管理员，按ID升序排列
            if (a.userRole !== 0 && b.userRole !== 0) {
              return a.userId - b.userId
            }
            return 0
          })
          
          userList.value = users
          pagination.total = users.length // 使用数组长度作为总数
        }
      } catch (error) {
        console.error('获取用户列表失败:', error)
        ElMessage.error('获取用户列表失败')
      } finally {
        loading.value = false
      }
    }
    
    // 搜索
    const handleSearch = () => {
      pagination.page = 1
      fetchUserList()
    }
    
    // 重置
    const handleReset = () => {
      Object.assign(searchForm, {
        keyword: '',
        role: '',
        status: ''
      })
      pagination.page = 1
      fetchUserList()
    }
    
    // 更新用户状态
    const handleUpdateStatus = async (user, status) => {
      try {
        await ElMessageBox.confirm(
          `确定要${status === 0 ? '启用' : '禁用'}用户 ${user.userName} 吗？`,
          '确认操作',
          {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
          }
        )
        
        const response = await updateUserStatus(user.userId, status)
        if (response.code === 200) {
          ElMessage.success('操作成功')
          fetchUserList()
          fetchAllUsersForStats() // 更新统计数据
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('更新用户状态失败:', error)
          ElMessage.error('更新用户状态失败')
        }
      }
    }
    
    // 删除用户
    const handleDelete = async (user) => {
      try {
        await ElMessageBox.confirm(
          `确定要删除用户 ${user.userName} 吗？此操作不可恢复！`,
          '确认删除',
          {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
          }
        )
        
        const response = await deleteUser(user.userId)
          if (response.code === 200) {
            ElMessage.success('删除成功')
            fetchUserList()
            fetchAllUsersForStats() // 更新统计数据
          }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除用户失败:', error)
          ElMessage.error('删除用户失败')
        }
      }
    }
    
    // 分页
    const handleSizeChange = (size) => {
      pagination.size = size
      pagination.page = 1
      fetchUserList()
    }
    
    const handlePageChange = (page) => {
      pagination.page = page
      fetchUserList()
    }
    
    // 刷新数据
    const refreshData = () => {
      fetchUserList()
      ElMessage.success('数据已刷新')
    }
    
    // 获取头像URL
    const getAvatarUrl = (avatar) => buildAvatarUrl(avatar)
    
    // 格式化日期
    const formatDate = (dateString) => {
      if (!dateString) return '-'
      const date = new Date(dateString)
      return date.toLocaleString('zh-CN')
    }
    
    onMounted(() => {
      fetchUserList()
      fetchAllUsersForStats()
    })
    
    // 根据类型筛选用户
    const filterByType = (type) => {
      // 重置搜索条件
      searchForm.keyword = ''
      
      switch (type) {
        case 'total':
          searchForm.role = ''
          searchForm.status = ''
          break
        case 'inactive':
          searchForm.role = ''
          searchForm.status = '1' // 禁用状态
          break
        case 'admin':
          searchForm.role = '0' // 管理员角色
          searchForm.status = ''
          break
      }
      
      pagination.page = 1
      fetchUserList()
    }
    
    // 获取所有用户数据用于统计（不受筛选影响）
    const fetchAllUsersForStats = async () => {
      try {
        const response = await getAllUsers({ page: 1, size: 1000 }) // 获取所有用户
        if (response.code === 200) {
          const allUsers = response.data // 后端直接返回用户数组
          
          // 更新统计信息（基于所有用户数据）
          stats.totalUsers = allUsers.length
          stats.activeUsers = allUsers.filter(u => u.userStatus === 0).length
          stats.inactiveUsers = allUsers.filter(u => u.userStatus === 1).length
          stats.adminUsers = allUsers.filter(u => u.userRole === 0).length
        }
      } catch (error) {
        console.error('获取统计数据失败:', error)
      }
    }

    return {
      loading,
      userList,
      searchForm,
      pagination,
      stats,
      handleSearch,
      handleReset,
      handleUpdateStatus,
      handleDelete,
      handleSizeChange,
      handlePageChange,
      refreshData,
      getAvatarUrl,
      formatDate,
      filterByType,
      fetchAllUsersForStats
    }
  }
}
</script>

<style scoped>
.user-manage-view {
  padding: 0;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 32px;
  flex-wrap: wrap;
  gap: 16px;
}

.page-header h2 {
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

.header-actions {
  display: flex;
  gap: 12px;
}

.page-content {
  padding: 0;
}

.user-panel {
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(20px);
  border-radius: 20px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.2);
  margin-bottom: 24px;
  overflow: hidden;
  transition: all 0.4s ease;
}

.user-panel:hover {
  transform: translateY(-2px);
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.12);
}

.search-section {
  padding: 24px;
  background: rgba(245, 247, 250, 0.5);
  backdrop-filter: blur(10px);
}

.table-section {
  padding: 0 24px;
}

.pagination-section {
  display: flex;
  justify-content: center;
  padding: 24px;
  background: rgba(245, 247, 250, 0.5);
  backdrop-filter: blur(10px);
  border-top: 1px solid rgba(0, 0, 0, 0.05);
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
  cursor: pointer;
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
  gap: 20px;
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
  font-size: 28px;
  color: white;
  flex-shrink: 0;
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.15);
}

.stat-icon.users {
  background: linear-gradient(135deg, #4a90e2 0%, #357abd 100%);
}

.stat-icon.inactive {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.stat-icon.admins {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
}

.stat-info {
  flex: 1;
  text-align: right;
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

.el-table {
  font-size: 14px;
}

.el-button {
  margin-right: 8px;
}

.el-button:last-child {
  margin-right: 0;
}

@media (max-width: 768px) {
  .container {
    padding: 10px;
  }
  
  .header-content {
    padding: 0 10px;
  }
  
  .header h1 {
    font-size: 20px;
  }
}
</style>
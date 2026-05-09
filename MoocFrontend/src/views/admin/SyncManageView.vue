<template>
  <div class="sync-manage-view">
    <div class="sync-header">
      <h2>同步管理</h2>
      <p class="subtitle">管理课程数据同步、评论分析和词云生成</p>
    </div>
    
    <!-- 全局同步操作 -->
    <el-card class="sync-card">
      <template #header>
        <div class="card-header">
          <el-icon><Refresh /></el-icon>
          <span>全局同步操作</span>
        </div>
      </template>
      <div class="global-sync">
        <div class="sync-item">
          <div class="sync-info">
            <h4>同步所有课程数据</h4>
            <p>从数据源同步所有课程的基本信息和评论数据</p>
          </div>
          <el-button 
            type="primary" 
            size="large"
            :loading="syncAllLoading"
            @click="handleSyncAllCourses"
          >
            <el-icon><Download /></el-icon>
            开始同步
          </el-button>
        </div>
      </div>
    </el-card>
    
    <!-- 课程列表和单独操作 -->
    <el-card class="course-card">
      <template #header>
        <div class="card-header">
          <el-icon><Reading /></el-icon>
          <span>课程管理</span>
          <div class="header-actions">
            <el-input
              v-model="searchKeyword"
              placeholder="搜索课程名称或ID"
              style="width: 300px; margin-right: 12px;"
              clearable
              @keyup.enter="handleSearch"
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
            <el-button type="primary" @click="handleSearch">
              <el-icon><Search /></el-icon>
              搜索
            </el-button>
            <el-button @click="refreshCourseList">
              <el-icon><RefreshRight /></el-icon>
              刷新
            </el-button>
          </div>
        </div>
      </template>
      
      <div class="course-content">
        <div class="course-table-container">
          <el-table
            :data="courseList"
            v-loading="courseLoading"
            stripe
            style="width: 100%"
            height="500"
          >
          <el-table-column prop="courseId" label="课程ID" width="100" />
          <el-table-column prop="courseName" label="课程名称" min-width="200" />
          <el-table-column label="学校" width="150">
            <template #default="{ row }">
              {{ row.school?.schoolName || '-' }}
            </template>
          </el-table-column>
          <el-table-column label="教师" width="120">
            <template #default="{ row }">
              {{ row.teacher?.teacherName || '-' }}
            </template>
          </el-table-column>
          <el-table-column label="分类" width="120">
            <template #default="{ row }">
              {{ row.category?.category || '-' }}
            </template>
          </el-table-column>
          <el-table-column prop="commentCount" label="评论数" width="100">
            <template #default="{ row }">
              <el-tag type="info">{{ row.commentCount || 0 }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="同步状态" width="120">
            <template #default="{ row }">
              <el-tag :type="(row.commentCount && row.commentCount > 0) ? 'success' : 'info'">
                {{ (row.commentCount && row.commentCount > 0) ? '已同步' : '未同步' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="300" fixed="right">
            <template #default="{ row }">
              <el-button
                type="primary"
                size="small"
                :loading="syncingCourses.includes(row.courseId)"
                @click="handleSyncCourseComments(row)"
              >
                <el-icon><Download /></el-icon>
                同步评论
              </el-button>
              <el-button
                type="success"
                size="small"
                :loading="generatingWordclouds.includes(row.courseId)"
                @click="handleGenerateWordcloud(row)"
                :disabled="!row.commentCount"
              >
                <el-icon><PictureRounded /></el-icon>
                生成词云
              </el-button>
              <el-button
                type="warning"
                size="small"
                :loading="analyzingSentiments.includes(row.courseId)"
                @click="handleAnalyzeSentiment(row)"
                :disabled="!row.commentCount"
              >
                <el-icon><DataAnalysis /></el-icon>
                情感分析
              </el-button>
            </template>
          </el-table-column>
          </el-table>
        </div>
        
        <!-- 分页 -->
        <div class="pagination-panel">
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
    </el-card>
    

  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Refresh, 
  Download, 
  Reading, 
  Search, 
  RefreshRight, 
  PictureRounded, 
  DataAnalysis
} from '@element-plus/icons-vue'
import request from '../../utils/request'
import { syncAllCourses, syncCourseComments, generateWordcloud, analyzeSentiment } from '../../api/admin'

export default {
  name: 'SyncManageView',
  components: {
    Refresh,
    Download,
    Reading,
    Search,
    RefreshRight,
    PictureRounded,
    DataAnalysis
  },
  setup() {
    const syncAllLoading = ref(false)
    const courseLoading = ref(false)
    const searchKeyword = ref('')
    const courseList = ref([])
    const syncingCourses = ref([])
    const generatingWordclouds = ref([])
    const analyzingSentiments = ref([])
    
    const pagination = reactive({
      page: 1,
      size: 20,
      total: 0
    })
    
    // 获取课程列表
    const fetchCourseList = async () => {
      courseLoading.value = true
      try {
        const params = {
          page: pagination.page,
          size: pagination.size,
          keyword: searchKeyword.value
        }
        
        const response = await request.get('/admin/courses', { params })
        if (response.code === 200) {
          courseList.value = response.data.list
          pagination.total = response.data.total
        }
      } catch (error) {
        console.error('获取课程列表失败:', error)
        ElMessage.error('获取课程列表失败')
      } finally {
        courseLoading.value = false
      }
    }
    
    // 同步所有课程
    const handleSyncAllCourses = async () => {
      try {
        await ElMessageBox.confirm(
          '确定要同步所有课程数据吗？此操作可能需要较长时间。',
          '确认同步',
          {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
          }
        )
        
        syncAllLoading.value = true
        
        await syncAllCourses()
        
        ElMessage.success('所有课程数据同步成功')
        fetchCourseList()
      } catch (error) {
        if (error !== 'cancel') {
          console.error('同步所有课程失败:', error)
          ElMessage.error('同步所有课程失败')
        }
      } finally {
        syncAllLoading.value = false
      }
    }
    
    // 同步单门课程评论
    const handleSyncCourseComments = async (course) => {
      try {
        syncingCourses.value.push(course.courseId)
        
        await syncCourseComments(course.courseId)
        
        ElMessage.success(`课程 "${course.courseName}" 评论数据同步成功`)
        fetchCourseList()
      } catch (error) {
        console.error('同步课程评论失败:', error)
        ElMessage.error('同步课程评论失败')
      } finally {
        syncingCourses.value = syncingCourses.value.filter(id => id !== course.courseId)
      }
    }
    
    // 生成词云
    const handleGenerateWordcloud = async (course) => {
      try {
        generatingWordclouds.value.push(course.courseId)
        
        await generateWordcloud(course.courseId)
        
        ElMessage.success(`课程 "${course.courseName}" 词云图生成成功`)
      } catch (error) {
        console.error('生成词云失败:', error)
        ElMessage.error('生成词云失败')
      } finally {
        generatingWordclouds.value = generatingWordclouds.value.filter(id => id !== course.courseId)
      }
    }
    
    // 情感分析
    const handleAnalyzeSentiment = async (course) => {
      try {
        analyzingSentiments.value.push(course.courseId)
        
        await analyzeSentiment(course.courseId)
        
        ElMessage.success(`课程 "${course.courseName}" 情感分析完成`)
      } catch (error) {
        console.error('情感分析失败:', error)
        ElMessage.error('情感分析失败')
      } finally {
        analyzingSentiments.value = analyzingSentiments.value.filter(id => id !== course.courseId)
      }
    }
    
    // 搜索
    const handleSearch = () => {
      pagination.page = 1
      fetchCourseList()
    }
    
    // 刷新课程列表
    const refreshCourseList = () => {
      fetchCourseList()
      ElMessage.success('课程列表已刷新')
    }
    
    // 分页
    const handleSizeChange = (size) => {
      pagination.size = size
      pagination.page = 1
      fetchCourseList()
    }
    
    const handlePageChange = (page) => {
      pagination.page = page
      fetchCourseList()
    }
    
    // 处理图片错误
    const handleImageError = (event) => {
      // 隐藏图片，使用CSS占位符
      event.target.style.display = 'none'
    }
    
    onMounted(() => {
      fetchCourseList()
    })
    
    return {
      syncAllLoading,
      courseLoading,
      searchKeyword,
      courseList,
      syncingCourses,
      generatingWordclouds,
      analyzingSentiments,
      pagination,
      handleSyncAllCourses,
      handleSyncCourseComments,
      handleGenerateWordcloud,
      handleAnalyzeSentiment,
      handleSearch,
      refreshCourseList,
      handleSizeChange,
      handlePageChange,
      handleImageError
    }
  }
}
</script>

<style scoped>
.sync-manage-view {
  padding: 0;
}

.sync-header {
  margin-bottom: 40px;
}

.sync-header h2 {
  margin: 0 0 12px 0;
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

.sync-card,
.course-card,
.log-card {
  margin-bottom: 30px;
  border: none;
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(20px);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.2);
  transition: all 0.4s ease;
  position: relative;
  overflow: hidden;
}

.sync-card::before,
.course-card::before,
.log-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(74, 144, 226, 0.05), transparent);
  transition: left 0.6s ease;
}

.sync-card:hover::before,
.course-card:hover::before,
.log-card:hover::before {
  left: 100%;
}

.sync-card:hover,
.course-card:hover,
.log-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 16px 40px rgba(0, 0, 0, 0.12);
  border-color: #4a90e2;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-weight: 600;
  color: #1d1d1f;
  position: relative;
  z-index: 1;
}

.card-header .el-icon {
  margin-right: 12px;
  font-size: 20px;
  color: #4a90e2;
}

.header-actions {
  display: flex;
  align-items: center;
}

.global-sync {
  padding: 24px 0;
  position: relative;
  z-index: 1;
}

.sync-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 30px;
  background: rgba(244, 249, 255, 0.8);
  backdrop-filter: blur(10px);
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.3);
  transition: all 0.3s ease;
}

.sync-item:hover {
  background: rgba(244, 249, 255, 0.9);
  transform: translateY(-2px);
}

.sync-info h4 {
  margin: 0 0 12px 0;
  font-size: 20px;
  color: #1d1d1f;
  font-weight: 600;
}

.sync-info p {
  margin: 0;
  color: #6e6e73;
  font-size: 16px;
  line-height: 1.5;
}

.course-content {
  padding: 24px 0;
  position: relative;
  z-index: 1;
}

.course-table-container {
  max-height: 600px;
  overflow-y: auto;
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 16px;
  margin-bottom: 24px;
  background: rgba(255, 255, 255, 0.5);
  backdrop-filter: blur(10px);
}

.course-table-container::-webkit-scrollbar {
  width: 6px;
}

.course-table-container::-webkit-scrollbar-track {
  background: rgba(255, 255, 255, 0.1);
  border-radius: 3px;
}

.course-table-container::-webkit-scrollbar-thumb {
  background: rgba(74, 144, 226, 0.3);
  border-radius: 3px;
  transition: background 0.3s ease;
}

.course-table-container::-webkit-scrollbar-thumb:hover {
  background: rgba(74, 144, 226, 0.5);
}

.course-name {
  display: flex;
  align-items: center;
}

.course-image {
  width: 48px;
  height: 36px;
  object-fit: cover;
  border-radius: 8px;
  margin-right: 16px;
  border: 2px solid rgba(255, 255, 255, 0.3);
  transition: all 0.3s ease;
}

.course-image:hover {
  transform: scale(1.05);
  border-color: #4a90e2;
}

.pagination-panel {
  display: flex;
  justify-content: center;
  margin-top: 30px;
  padding: 20px;
  background: rgba(255, 255, 255, 0.6);
  backdrop-filter: blur(10px);
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.2);
}



@media (max-width: 768px) {
  .sync-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }
  
  .header-actions {
    flex-direction: column;
    gap: 8px;
    align-items: stretch;
  }
  
  .header-actions .el-input {
    width: 100% !important;
    margin-right: 0 !important;
  }
}
</style>
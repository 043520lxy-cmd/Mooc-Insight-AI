<template>
  <div class="comments-view">

    <el-container>
      <el-main>
        <div class="container">
          <!-- 面包屑导航 -->
          <div class="breadcrumb">
            <router-link to="/user" class="breadcrumb-item">首页</router-link>
            <span class="breadcrumb-separator">></span>
            <router-link to="/user/mooc" class="breadcrumb-item">课程分类</router-link>
            <span class="breadcrumb-separator">></span>
            <router-link v-if="course.category" :to="`/user/category/${course.category.id}`" class="breadcrumb-item">{{ course.category.category }}</router-link>
            <span v-if="course.category" class="breadcrumb-separator">></span>
            <router-link :to="`/user/course/${courseId}`" class="breadcrumb-item">课程详情</router-link>
            <span class="breadcrumb-separator">></span>
            <span class="breadcrumb-current">评论数据</span>
          </div>
          
          <div class="comments-content">
            <div class="comments-header">
              <h2>评论列表</h2>
              <div class="course-info">
                <el-tag type="info">总评论数: {{ total }}</el-tag>
              </div>
            </div>
            
            <!-- 评论列表 -->
            <div class="comments-list" v-loading="loading">
              <div v-if="comments.length === 0 && !loading" class="no-comments">
                <el-empty description="暂无评论数据" />
              </div>
              
              <div v-for="(comment, index) in comments" :key="index" class="comment-item">
                <div class="comment-header">
                  <div class="user-info">
                    <span class="user-name">{{ comment.userNickName }}</span>
                    <div class="rating-stars">
                      <el-rate
                        v-model="comment.mark"
                        disabled
                        show-score
                        text-color="#ff9900"
                        score-template="{value} 分"
                      />
                    </div>
                  </div>
                  <div class="comment-time">
                    {{ formatDate(comment.commentTime) }}
                  </div>
                </div>
                
                <div class="comment-body">
                  <p class="comment-text">{{ comment.context }}</p>
                </div>
                
                <div class="comment-footer">
                  <div class="comment-likes">
                    <el-icon><Pointer /></el-icon>
                    <span>{{ comment.agreeCount || 0 }} 赞同</span>
                  </div>
                </div>
              </div>
            </div>
            
            <!-- 分页 -->
            <div class="pagination-container" v-if="total > 0">
              <el-pagination
                v-model:current-page="currentPage"
                v-model:page-size="pageSize"
                :page-sizes="[10, 20, 50, 100]"
                :small="false"
                :disabled="false"
                :background="true"
                layout="total, sizes, prev, pager, next, jumper"
                :total="total"
                @size-change="handleSizeChange"
                @current-change="handleCurrentChange"
              />
            </div>
          </div>
        </div>
      </el-main>

    </el-container>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getCourseById } from '@/api/course'
import { getCommentsByCourseId } from '@/api/comment'
import { ElMessage } from 'element-plus'
import { Pointer } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const courseId = ref(0)
const course = ref({})
const allComments = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const loading = ref(false)

// 分页后的评论数据
const comments = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return allComments.value.slice(start, end)
})

// 评论总数
const total = computed(() => allComments.value.length)

// 格式化日期函数
const formatDate = (dateString) => {
  if (!dateString) return ''
  
  // 如果包含T字符，替换为空格
  if (dateString.includes('T')) {
    return dateString.replace('T', ' ')
  }
  
  // 如果日期字符串已经是格式化的，直接返回
  if (dateString.includes('-')) {
    return dateString
  }
  
  // 如果是时间戳，转换为日期
  const date = new Date(dateString)
  if (!isNaN(date.getTime())) {
    return date.toLocaleString('zh-CN', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
      hour: '2-digit',
      minute: '2-digit'
    })
  }
  
  return dateString
}

// 获取课程信息
const fetchCourse = async () => {
  try {
    const response = await getCourseById(courseId.value)
    if (response.code === 200) {
      course.value = response.data
      console.log('课程信息:', course.value)
    } else {
      ElMessage.error('获取课程信息失败: ' + response.message)
    }
  } catch (error) {
    console.error('获取课程信息失败:', error)
    ElMessage.error('获取课程信息失败')
  }
}

// 获取评论数据
const fetchComments = async () => {
  loading.value = true
  try {
    console.log('获取评论数据，课程ID:', courseId.value)
    const response = await getCommentsByCourseId(courseId.value)
    console.log('评论API响应:', response)
    
    if (response.code === 200) {
      allComments.value = response.data || []
      console.log('评论数据:', allComments.value)
    } else {
      ElMessage.error('获取评论失败: ' + response.message)
    }
  } catch (error) {
    console.error('获取评论失败:', error)
    ElMessage.error('获取评论失败')
  } finally {
    loading.value = false
  }
}

// 分页处理
const handleSizeChange = (val) => {
  pageSize.value = val
  currentPage.value = 1
}

const handleCurrentChange = (val) => {
  currentPage.value = val
}

// 返回上一页
const goBack = () => {
  router.push({
    name: 'user-course',
    params: { id: courseId.value.toString() }
  })
}

onMounted(() => {
  // 尝试从URL路径中提取ID
  let id = route.params.id
  
  if (id) {
    courseId.value = parseInt(id)
    console.log('用户评论页面加载，课程ID:', courseId.value)
    fetchCourse()
    fetchComments()
  } else {
    ElMessage.error('无效的课程ID')
    setTimeout(() => {
      router.push('/user')
    }, 2000)
  }
})

// 监听路由参数变化
watch(() => route.params.id, (newId) => {
  if (newId && newId !== courseId.value.toString()) {
    courseId.value = parseInt(newId)
    console.log('课程ID变更:', courseId.value)
    fetchCourse()
    fetchComments()
  }
})
</script>

<style scoped>
.comments-view {
  height: 100%;
  padding-top: 64px;
}

.el-container {
  height: 100%;
}

/* 导航栏样式 */
/* 顶部标题样式 */










/* 面包屑样式 */
.breadcrumb {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
  padding: 12px 0;
  font-size: 14px;
}

.breadcrumb-item {
  color: #409eff;
  text-decoration: none;
  transition: color 0.3s;
}

.breadcrumb-item:hover {
  color: #66b1ff;
}

.breadcrumb-separator {
  margin: 0 8px;
  color: #c0c4cc;
}

.breadcrumb-current {
  color: #606266;
  font-weight: 500;
}

.header {
  background-color: #409eff;
  color: white;
  line-height: 60px;
  text-align: center;
}

.footer {
  background-color: #f5f7fa;
  color: #606266;
  text-align: center;
  line-height: 60px;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.comments-content {
  margin-top: 20px;
}

.comments-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.course-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

/* 评论列表样式 */
.comments-list {
  margin-bottom: 20px;
}

.no-comments {
  padding: 30px 0;
  background-color: #fafafa;
  border-radius: 8px;
}

.comment-item {
  padding: 20px;
  margin-bottom: 16px;
  border-radius: 8px;
  background-color: #fff;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
  transition: transform 0.2s ease;
}

.comment-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 16px 0 rgba(0, 0, 0, 0.1);
}

.comment-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.user-info {
  display: flex;
  flex-direction: column;
}

.user-name {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 4px;
  color: #303133;
}

.rating-stars {
  margin-top: 2px;
}

.comment-body {
  margin: 12px 0;
}

.comment-text {
  margin: 0;
  font-size: 14px;
  line-height: 1.6;
  white-space: pre-wrap;
  word-break: break-word;
  color: #606266;
}

.comment-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 12px;
  color: #909399;
  font-size: 13px;
}

.comment-likes {
  display: flex;
  align-items: center;
}

.comment-likes .el-icon {
  margin-right: 4px;
  font-size: 14px;
}

.comment-time {
  color: #909399;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .container {
    padding: 10px;
  }
  
  .comments-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .comment-item {
    padding: 15px;
  }
  
  .comment-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }
}
</style>
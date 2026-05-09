<template>
  <div class="course-view">

    <el-container>
      <el-main class="main-content">
        <div class="container">
          <!-- 面包屑导航 -->
          <div class="breadcrumb">
            <router-link to="/user" class="breadcrumb-item">首页</router-link>
            <span class="breadcrumb-separator">></span>
            <router-link to="/user/mooc" class="breadcrumb-item">课程分类</router-link>
            <span class="breadcrumb-separator">></span>
            <router-link v-if="course.category" :to="`/user/category/${course.category.id}`" class="breadcrumb-item">{{ course.category.category }}</router-link>
            <span v-if="course.category" class="breadcrumb-separator">></span>
            <span class="breadcrumb-current">课程详情</span>
          </div>
          
          <div v-if="course.courseId" class="course-detail">
            <!-- 课程基本信息卡片 -->
            <el-card class="info-card" shadow="hover">
              <el-row :gutter="30">
                <el-col :md="8" :sm="24">
                  <div class="course-image-container">
                    <img 
                      v-if="course.imageUrl"
                      :src="course.imageUrl" 
                      class="course-image"
                      @error="handleImageError"
                      alt="课程图片"
                    />
                    <div v-else class="placeholder-image">
                      <span>课程图片</span>
                    </div>
                    <div class="course-badge" v-if="course.enrollmentCount > 10000">
                      <el-tag type="success" size="large" effect="dark">热门</el-tag>
                    </div>
                  </div>
                </el-col>
                <el-col :md="16" :sm="24">
                  <div class="course-info">
                    <h2 class="course-title">{{ course.courseName }}</h2>
                    
                    <div class="info-grid">
                      <div class="info-item">
                        <el-icon color="#409EFF"><Folder /></el-icon>
                        <span class="label">类别:</span>
                        <span class="value">{{ course.category?.category }}</span>
                      </div>
                      <div class="info-item school-item" @click="gotoSchoolDetail(course.school?.schoolName)">
                        <el-icon color="#409EFF"><School /></el-icon>
                        <span class="label">学校:</span>
                        <span class="value">{{ course.school?.schoolName }}</span>
                      </div>
                      <div class="info-item teacher-item" @click="gotoTeacherDetail(course.teacher?.teacherUrl)">
                        <el-icon color="#409EFF"><User /></el-icon>
                        <span class="label">教师:</span>
                        <span class="value">{{ course.teacher?.teacherName }}</span>
                      </div>
                      <div class="info-item">
                        <el-icon color="#409EFF"><UserFilled /></el-icon>
                        <span class="label">参与人数:</span>
                        <span class="value highlight">{{ formatNumber(course.enrollmentCount) }}</span>
                      </div>
                    </div>
                    
                    <div class="course-actions">
                      <el-button type="primary" @click="openCourseUrl(course.courseUrl)" size="large" class="action-button">
                        <el-icon><Link /></el-icon> 进入课程
                      </el-button>
                    </div>
                  </div>
                </el-col>
              </el-row>
            </el-card>
            
            <!-- 评论与分析部分 -->
            <div class="comments-section">
              <h3>评论与分析</h3>
              <p class="section-desc">探索学习者对本课程的评价和数据分析</p>
              
              <el-row :gutter="30">
                <el-col :lg="12" :md="24">
                  <el-card 
                    class="action-card" 
                    shadow="hover" 
                    :class="{ 'is-clicked': clickedSection === 'comments' }"
                    @click="gotoCommentsPage"
                  >
                    <div class="action-content">
                      <div class="action-icon">
                        <el-icon :size="50"><ChatDotRound /></el-icon>
                      </div>
                      <div class="action-text">
                        <h4>评论信息</h4>
                        <p>查看该课程的所有学习者评论与评分</p>
                        <el-button text type="primary" class="action-link">
                          查看评论 <el-icon><ArrowRight /></el-icon>
                        </el-button>
                      </div>
                    </div>
                  </el-card>
                </el-col>
                <el-col :lg="12" :md="24">
                  <el-card 
                    class="action-card" 
                    shadow="hover" 
                    :class="{ 'is-clicked': clickedSection === 'analysis' }"
                    @click="gotoAnalysis"
                  >
                    <div class="action-content">
                      <div class="action-icon">
                        <el-icon :size="50"><DataAnalysis /></el-icon>
                      </div>
                      <div class="action-text">
                        <h4>评论分析</h4>
                        <p>查看评论数据的可视化分析与见解</p>
                        <el-button text type="primary" class="action-link">
                          查看分析 <el-icon><ArrowRight /></el-icon>
                        </el-button>
                      </div>
                    </div>
                  </el-card>
                </el-col>
              </el-row>
            </div>
          </div>
          <div v-else class="loading-container">
            <el-empty description="正在加载课程数据..." />
          </div>
        </div>
      </el-main>

    </el-container>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getCourseById } from '@/api/course'
import { ElLoading, ElMessage } from 'element-plus'
import { ChatDotRound, DataAnalysis, Folder, School, User, UserFilled, Link, ArrowRight } from '@element-plus/icons-vue'
const route = useRoute()
const router = useRouter()
const courseId = ref(0)
const course = ref({})
const clickedSection = ref(null) // 保存被点击的版块
const isNavigating = ref(false) // 添加导航状态变量，防止重复点击

// 格式化数字，添加千位分隔符
const formatNumber = (num) => {
  if (!num) return '0';
  return num.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ",");
}

const fetchCourse = async () => {
  const loading = ElLoading.service({
    lock: true,
    text: '加载课程数据中...',
    background: 'rgba(255, 255, 255, 0.7)'
  })
  
  try {
    const res = await getCourseById(courseId.value)
    if (res.code === 200) {
      course.value = res.data
      
      // 处理图片URL
      if (course.value.imageUrl) {
        // 保存原始URL作为备份
        course.value.originalImageUrl = course.value.imageUrl
        
        // 使用本地图片路径
        const localImageUrl = `/api/images/course/${course.value.courseId}`
        course.value.imageUrl = localImageUrl + '?t=' + new Date().getTime()
        console.log('使用本地图片路径:', course.value.imageUrl)
      }
    } else {
      ElMessage.error('获取课程数据失败: ' + res.message)
    }
  } catch (error) {
    ElMessage.error('获取课程数据失败')
    console.error('获取课程数据失败:', error)
  } finally {
    loading.close()
  }
}

const goBack = () => {
  router.go(-1)
}

const openCourseUrl = (url) => {
  window.open(url, '_blank')
}

const gotoCommentsPage = () => {
  if (isNavigating.value) return // 防止重复点击
  
  isNavigating.value = true
  clickedSection.value = 'comments'
  
  console.log('跳转到评论页面，课程ID:', courseId.value)
  
  // 保存页面状态
  sessionStorage.setItem('courseViewScrollPosition', window.scrollY.toString())
  
  // 添加延迟以展示点击效果
  setTimeout(() => {
    // 使用router而不是window.location，保持单页应用体验
    router.push({
      name: 'user-comments',
      params: { id: courseId.value.toString() }
    })
    
    // 重置状态（如果导航被取消，可能不会执行）
    setTimeout(() => {
      clickedSection.value = null
      isNavigating.value = false
    }, 300)
  }, 80) // 80毫秒的延迟是个良好的平衡点
}

const gotoComments = gotoCommentsPage; // 兼容旧名称

const gotoAnalysis = () => {
  if (isNavigating.value) return // 防止重复点击
  
  isNavigating.value = true
  clickedSection.value = 'analysis'
  
  console.log('跳转到分析页面，课程ID:', courseId.value)
  
  // 保存页面状态
  sessionStorage.setItem('courseViewScrollPosition', window.scrollY.toString())
  
  // 添加延迟以展示点击效果
  setTimeout(() => {
    router.push({
      name: 'user-analysis',
      params: { id: courseId.value.toString() }
    })
    
    // 重置状态（如果导航被取消，可能不会执行）
    setTimeout(() => {
      clickedSection.value = null
      isNavigating.value = false
    }, 300)
  }, 80)
}

const gotoSchoolDetail = async (schoolName) => {
  if (!schoolName || isNavigating.value) return
  
  isNavigating.value = true
  
  try {
    console.log('查找学校详情，学校名称:', schoolName)
    
    // 调用API根据学校名称获取学校详情
    const response = await fetch(`/api/school/name/${encodeURIComponent(schoolName)}`)
    const result = await response.json()
    
    if (result.code === 200 && result.data) {
      const schoolId = result.data.id
      console.log('找到学校ID:', schoolId)
      
      // 跳转到学校详情页
      router.push({
        name: 'school-detail',
        params: { id: schoolId.toString() }
      })
    } else {
      ElMessage.warning('未找到该学校的详情信息')
      console.warn('未找到学校:', schoolName)
    }
  } catch (error) {
    ElMessage.error('获取学校信息失败')
    console.error('获取学校信息失败:', error)
  } finally {
    isNavigating.value = false
  }
}

// 跳转到教师介绍页
const gotoTeacherDetail = (teacherUrl) => {
  if (!teacherUrl) {
    ElMessage.warning('该教师暂无介绍页面')
    return
  }
  
  // 直接打开教师介绍页URL
  window.open(teacherUrl, '_blank')
}

const handleImageError = (e) => {
  console.error('图片加载失败', course.value?.imageUrl)
  
  // 如果有原始URL且未尝试过，则尝试使用原始URL
  if (course.value?.originalImageUrl && !course.value.usedOriginal) {
    console.log('尝试使用原始图片URL:', course.value.originalImageUrl)
    e.target.src = course.value.originalImageUrl
    
    // 设置标记避免无限循环
    course.value.usedOriginal = true
    return
  }
  
  // 如果原始URL也失败，将imageUrl设为null使用CSS占位符
  course.value.imageUrl = null
}

onMounted(() => {
  courseId.value = parseInt(route.params.id)
  fetchCourse()
  
  // 恢复滚动位置
  const savedPosition = sessionStorage.getItem('courseViewScrollPosition')
  if (savedPosition) {
    setTimeout(() => {
      window.scrollTo(0, parseInt(savedPosition))
      sessionStorage.removeItem('courseViewScrollPosition')
    }, 100)
  }
})
</script>

<style scoped>
.course-view {
  height: 100%;
  min-height: 100vh;
  padding-top: 64px;
}

.el-container {
  height: 100%;
}

/* 导航栏样式 */










/* 面包屑样式 */
.breadcrumb {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 24px;
  padding: 12px 0;
  font-size: 14px;
}

.breadcrumb-item {
  color: #409eff;
  text-decoration: none;
  transition: color 0.3s ease;
}

.breadcrumb-item:hover {
  color: #66b1ff;
}

.breadcrumb-separator {
  color: #c0c4cc;
  margin: 0 4px;
}

.breadcrumb-current {
  color: #606266;
  font-weight: 500;
}

.main-content {
  background-color: #f5f7fa;
  padding-top: 20px;
  padding-bottom: 40px;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.page-header {
  margin-bottom: 20px;
  background: white;
  padding: 15px;
  border-radius: 4px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
}

/* 课程详情卡片 */
.info-card {
  margin-bottom: 30px;
  border-radius: 8px;
  overflow: hidden;
}

.info-card :deep(.el-card__body) {
  padding: 25px;
}

.course-image-container {
  position: relative;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  margin-bottom: 20px;
  height: 0;
  padding-bottom: 56.25%; /* 16:9 比例 */
}

.course-image {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.course-badge {
  position: absolute;
  top: 10px;
  right: 10px;
  z-index: 2;
}

.course-title {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 20px;
  color: #303133;
  border-left: 4px solid #409eff;
  padding-left: 10px;
}

/* 信息网格布局 */
.info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  gap: 15px;
  margin-bottom: 25px;
}

.info-item {
  display: flex;
  align-items: center;
  padding: 10px;
  background-color: #f8f9fa;
  border-radius: 6px;
  transition: all 0.3s ease;
}

.info-item:hover {
  background-color: #ecf5ff;
}

.info-item .el-icon {
  margin-right: 8px;
  font-size: 18px;
}

.label {
  font-weight: 500;
  margin-right: 5px;
  color: #606266;
}

.value {
  color: #303133;
}

.value.highlight {
  color: #f56c6c;
  font-weight: bold;
}

.info-item.school-item {
  cursor: pointer;
  transition: all 0.3s ease;
  border: 1px solid transparent;
}

.info-item.school-item:hover {
  background-color: #e6f7ff;
  border-color: #409eff;
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.2);
}

.info-item.school-item:hover .value {
  color: #409eff;
  font-weight: 500;
}

.info-item.teacher-item {
  cursor: pointer;
  transition: all 0.3s ease;
  border: 1px solid transparent;
}

.info-item.teacher-item:hover {
  background-color: #f0f9ff;
  border-color: #67c23a;
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(103, 194, 58, 0.2);
}

.info-item.teacher-item:hover .value {
  color: #67c23a;
  font-weight: 500;
}

.course-actions {
  margin-top: 20px;
  display: flex;
  justify-content: flex-start;
}

.action-button {
  padding: 12px 24px;
  font-size: 16px;
}

/* 评论与分析部分 */
.comments-section {
  margin-top: 30px;
}

.comments-section h3 {
  font-size: 22px;
  margin-bottom: 5px;
  color: #303133;
  font-weight: bold;
}

.section-desc {
  color: #909399;
  margin-bottom: 20px;
  font-size: 14px;
}

.action-card {
  height: 160px;
  cursor: pointer;
  margin-bottom: 20px;
  transition: all 0.15s ease;
  border-radius: 8px;
  overflow: hidden;
}

.action-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 20px rgba(64, 158, 255, 0.2) !important;
}

/* 点击效果 */
.action-card.is-clicked {
  transform: scale(0.98);
  opacity: 0.8;
  box-shadow: 0 2px 4px rgba(64, 158, 255, 0.4) !important;
}

.action-content {
  height: 100%;
  display: flex;
  align-items: center;
  padding: 0 20px;
}

.action-icon {
  background-color: rgba(64, 158, 255, 0.1);
  width: 80px;
  height: 80px;
  border-radius: 50%;
  display: flex;
  justify-content: center;
  align-items: center;
  color: #409eff;
  margin-right: 20px;
}

.action-text {
  flex: 1;
}

.action-text h4 {
  font-size: 20px;
  margin-bottom: 8px;
  color: #303133;
}

.action-text p {
  color: #909399;
  margin-bottom: 12px;
}

.action-link {
  display: flex;
  align-items: center;
  font-size: 14px;
}

.action-link .el-icon {
  margin-left: 5px;
  transition: transform 0.3s ease;
}

.action-card:hover .action-link .el-icon {
  transform: translateX(5px);
}

.footer {
  background-color: #f5f7fa;
  color: #606266;
  text-align: center;
  line-height: 60px;
  box-shadow: 0 -2px 8px rgba(0, 0, 0, 0.05);
}

.loading-container {
  height: 400px;
  display: flex;
  justify-content: center;
  align-items: center;
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
}

/* 响应式布局调整 */
@media (max-width: 768px) {
  .course-title {
    font-size: 20px;
  }
  
  .action-card {
    height: 140px;
  }
  
  .action-icon {
    width: 60px;
    height: 60px;
  }
  
  .action-text h4 {
    font-size: 18px;
  }
  
  .info-grid {
    grid-template-columns: 1fr;
  }
}
</style>
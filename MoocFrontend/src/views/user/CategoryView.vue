<template>
  <div class="category-view">

    <el-container>
      <el-main>
        <div class="container">
          <!-- 面包屑导航 -->
          <div class="breadcrumb">
            <router-link to="/user" class="breadcrumb-item">首页</router-link>
            <span class="breadcrumb-separator">></span>
            <router-link to="/user/mooc" class="breadcrumb-item">课程分类</router-link>
            <span class="breadcrumb-separator">></span>
            <span class="breadcrumb-current">{{ categoryInfo.category || '课程分类' }}</span>
          </div>
          
          <div class="title-search-container">
            <h2 class="page-title">{{ categoryInfo.category }} - {{ categoryInfo.description }}</h2>
            
            <!-- 搜索框 -->
            <div class="search-container">
              <el-input
                v-model="searchKeyword"
                placeholder="搜索课程名称、教师姓名或学校名称"
                class="search-input"
                clearable
                @input="handleSearch"
              >
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
            </div>
          </div>
          
          <!-- 搜索结果提示 -->
          <div class="search-results-info" v-if="searchKeyword && searchKeyword.trim() !== ''">
            找到 <span class="highlight">{{ totalCourses }}</span> 个与 "<span class="highlight">{{ searchKeyword }}</span>" 相关的课程
          </div>
          
          <el-divider />
          
          <!-- 课程列表 -->
          <div class="courses-container" :class="{ 'page-changing': isChangingPage }">
            <div v-if="paginatedCourses.length === 0 && searchKeyword.trim() !== ''" class="no-results">
              <el-empty description="没有找到匹配的课程" />
            </div>
            <el-row v-else :gutter="20">
              <el-col v-for="(course, index) in paginatedCourses" :key="course.courseId" :xs="24" :sm="12" :md="8">
                <div 
                  class="course-card-wrapper animated-card" 
                  @mouseenter="hoveredCourse = course.courseId" 
                  @mouseleave="hoveredCourse = null"
                  :style="{ animationDelay: `${index % 9 * 0.05}s` }"
                >
                  <el-card 
                    class="course-card" 
                    :class="{
                      'is-hovered': hoveredCourse === course.courseId,
                      'is-clicked': clickedCourseId === course.courseId
                    }" 
                    shadow="hover"
                  >
                    <div class="course-card-header">
                      <div class="image-skeleton" v-if="!course.imageLoaded"></div>
                      <div class="course-image-container">
                        <img 
                          v-if="course.imageUrl"
                          :src="course.imageUrl" 
                          class="course-image"
                          :class="{'image-loaded': course.imageLoaded}"
                          @load="handleImageLoaded(course)"
                          @error="(e) => handleImageError(e, course)"
                          alt="课程图片"
                        />
                        <div v-else class="placeholder-image">
                          <span>课程图片</span>
                        </div>
                      </div>
                      <div class="course-overlay" v-if="hoveredCourse === course.courseId">
                        <el-button type="primary" @click="gotoCourse(course.courseId)" class="overlay-button">查看详情</el-button>
                      </div>
                    </div>
                    <div class="course-card-body">
                      <h3 class="course-title">{{ course.courseName }}</h3>
                      <div class="course-meta">
                        <div class="meta-item">
                          <el-icon><School /></el-icon>
                          <span>{{ course.school?.schoolName }}</span>
                        </div>
                        <div class="meta-item">
                          <el-icon><User /></el-icon>
                          <span>{{ course.teacher?.teacherName }}</span>
                        </div>
                        <div class="meta-item">
                          <el-icon><User /></el-icon>
                          <span>参与人数: {{ course.enrollmentCount }}</span>
                        </div>
                      </div>
                      <div class="course-actions">
                        <el-button type="text" @click="openCourseUrl(course.courseUrl)" class="visit-link">
                          <el-icon><Link /></el-icon> 访问课程
                        </el-button>
                      </div>
                    </div>
                  </el-card>
                </div>
              </el-col>
            </el-row>
          </div>
          
          <!-- 分页控件 -->
          <div class="pagination-container" v-if="totalPages > 1">
            <el-pagination
              v-model:current-page="currentPage"
              :page-size="pageSize"
              :pager-count="5"
              :disabled="isChangingPage"
              layout="prev, pager, next, jumper"
              :total="totalCourses"
              @current-change="handlePageChange"
              background
            />
          </div>
        </div>
      </el-main>

    </el-container>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getCategoryById } from '@/api/category'
import { getCoursesByCategoryId } from '@/api/course'
import { ElLoading, ElMessage } from 'element-plus'
import { School, User, Link, Search } from '@element-plus/icons-vue'
const route = useRoute()
const router = useRouter()
const categoryId = ref(0)
const categoryInfo = ref({})
const courses = ref([])
const filteredCourses = ref([])
const hoveredCourse = ref(null)
const clickedCourseId = ref(null)
const isChangingPage = ref(false)
const searchKeyword = ref('')

// 分页相关状态
const currentPage = ref(1)
const pageSize = ref(9)
const totalCourses = computed(() => filteredCourses.value.length)
const totalPages = computed(() => Math.ceil(totalCourses.value / pageSize.value))

// 获取当前页的课程
const paginatedCourses = computed(() => {
  const startIndex = (currentPage.value - 1) * pageSize.value
  const endIndex = startIndex + pageSize.value
  return filteredCourses.value.slice(startIndex, endIndex)
})

// 处理页码变化
const handlePageChange = async (page) => {
  if (isChangingPage.value) return
  
  // 设置为页面切换状态
  isChangingPage.value = true
  
  // 让页面有淡出效果
  await new Promise(resolve => setTimeout(resolve, 200))
  
  // 重置悬停状态
  hoveredCourse.value = null
  
  // 如果滚动位置不合适，平滑滚动到课程容器位置
  const container = document.querySelector('.courses-container')
  if (container) {
    const rect = container.getBoundingClientRect()
    // 如果课程容器顶部不在视口内，则滚动
    if (rect.top < 20 || rect.top > window.innerHeight * 0.3) {
      const header = document.querySelector('.page-title')
      if (header) {
        header.scrollIntoView({ behavior: 'smooth', block: 'start' })
      }
    }
  }
  
  // 延迟后恢复正常状态，让新内容有淡入效果
  setTimeout(() => {
    isChangingPage.value = false
  }, 300)
}

// 查看课程详情，添加视觉反馈和状态保存
const gotoCourse = (courseId) => {
  // 防止重复点击
  if (clickedCourseId.value === courseId) return
  
  // 设置点击状态，触发视觉反馈
  clickedCourseId.value = courseId
  
  // 保存当前页面状态，用于返回时恢复
  try {
    sessionStorage.setItem('category_scroll_position', window.scrollY.toString())
    sessionStorage.setItem('category_page', currentPage.value.toString())
    sessionStorage.setItem('category_id', categoryId.value.toString())
  } catch (e) {
    console.error('保存状态失败:', e)
  }
  
  // 短暂延迟以显示点击反馈，然后跳转
  // 80ms足够让用户感知到点击效果，又不会让人觉得卡顿
  setTimeout(() => {
    router.push(`/user/course/${courseId}`)
    
    // 300ms后重置点击状态 (防止返回时状态保留)
    setTimeout(() => {
      clickedCourseId.value = null
    }, 300)
  }, 80)
}

const handleSearch = () => {
  if (!searchKeyword.value) {
    // 如果搜索框为空，显示所有课程
    filteredCourses.value = courses.value;
  } else {
    const keyword = searchKeyword.value.toLowerCase().trim();
    
    // 根据课程名称、教师姓名或学校名进行筛选
    filteredCourses.value = courses.value.filter(course => {
      const nameMatch = course.courseName && course.courseName.toLowerCase().includes(keyword);
      const teacherMatch = course.teacher?.teacherName && course.teacher.teacherName.toLowerCase().includes(keyword);
      const schoolMatch = course.school?.schoolName && course.school.schoolName.toLowerCase().includes(keyword);
      
      return nameMatch || teacherMatch || schoolMatch;
    });
  }
  
  // 重置分页到第一页
  currentPage.value = 1;
}

const fetchData = async () => {
  const loading = ElLoading.service({
    lock: true,
    text: '加载数据中...',
    background: 'rgba(255, 255, 255, 0.7)'
  })
  
  try {
    // 获取分类信息
    const categoryRes = await getCategoryById(categoryId.value)
    if (categoryRes.code === 200) {
      categoryInfo.value = categoryRes.data
    } else {
      ElMessage.error('获取分类信息失败: ' + categoryRes.message)
      return
    }
    
    // 获取该分类下的课程
    const coursesRes = await getCoursesByCategoryId(categoryId.value)
    if (coursesRes.code === 200) {
      courses.value = coursesRes.data.map(course => ({
        ...course,
        imageLoaded: false,
        imageUrl: course.imageUrl ? `/api/images/course/${course.courseId}?t=${new Date().getTime()}` : null
      }))
      
      // 初始化过滤后的课程列表
      filteredCourses.value = [...courses.value]
      
      // 重置分页状态
      currentPage.value = 1
      
      // 图片URL处理
      courses.value.forEach(course => {
        if (course.imageUrl) {
          // 使用本地图片路径 - 已在后端下载和处理
          const localImageUrl = `/api/images/course/${course.courseId}`
          
          // 保存原始URL作为备用
          course.originalImageUrl = course.imageUrl
          
          // 使用本地路径，添加时间戳防止缓存问题
          course.imageUrl = localImageUrl + '?t=' + new Date().getTime()
        } else {
          // 没有图片时设为null，使用CSS占位符
          course.imageUrl = null
        }
      })
    } else {
      ElMessage.error('获取课程列表失败: ' + coursesRes.message)
    }
  } catch (error) {
    ElMessage.error('加载数据失败')
    console.error('加载数据失败:', error)
  } finally {
    loading.close()
    
    // 尝试恢复上次的滚动位置和页码
    try {
      const savedCategoryId = sessionStorage.getItem('category_id')
      // 只在同一分类下恢复状态
      if (savedCategoryId && parseInt(savedCategoryId) === categoryId.value) {
        const savedPage = sessionStorage.getItem('category_page')
        if (savedPage && parseInt(savedPage) > 0) {
          currentPage.value = parseInt(savedPage)
          
          // 延迟执行滚动位置恢复，确保内容渲染
          setTimeout(() => {
            const savedPos = sessionStorage.getItem('category_scroll_position')
            if (savedPos) {
              window.scrollTo({
                top: parseInt(savedPos),
                behavior: 'auto'
              })
            }
          }, 100)
        }
      }
      
      // 清除会话存储
      sessionStorage.removeItem('category_scroll_position')
      sessionStorage.removeItem('category_page')
      sessionStorage.removeItem('category_id')
    } catch (e) {
      console.error('恢复状态失败:', e)
    }
  }
}

const handleImageLoaded = (course) => {
  course.imageLoaded = true
}

const handleImageError = (e, course) => {
  console.error('图片加载失败:', course.imageUrl)
  
  // 如果本地图片加载失败，尝试使用原始URL
  if (course.originalImageUrl && !course.usedOriginal) {
    console.log('尝试使用原始图片URL:', course.originalImageUrl)
    e.target.src = course.originalImageUrl
    
    // 设置一个标记，避免无限循环
    course.usedOriginal = true
    return
  }
  
  // 如果原始URL也失败，使用内联的CSS占位背景
  course.imageUrl = null
  course.imageLoaded = true
}

const goBack = () => {
  router.push('/')
}

const openCourseUrl = (url) => {
  window.open(url, '_blank')
}

onMounted(() => {
  categoryId.value = parseInt(route.params.id)
  fetchData()
})
</script>

<style scoped>
.category-view {
  height: 100%;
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

.footer {
  background-color: #f5f7fa;
  color: #606266;
  text-align: center;
  line-height: 60px;
}

.title-search-container {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  margin: 20px 0;
}

.page-title {
  margin: 0;
  border-left: 4px solid #409eff;
  padding-left: 10px;
  flex: 1;
  min-width: 300px;
}

/* 课程容器 */
.courses-container {
  min-height: 400px;
  transition: opacity 0.4s ease;
}

.courses-container.page-changing {
  opacity: 0.5;
}

/* 卡片入场动画 */
.animated-card {
  animation: cardFadeIn 0.6s ease forwards;
  opacity: 0;
  transform: translateY(20px);
}

@keyframes cardFadeIn {
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.course-card-wrapper {
  margin-bottom: 20px;
  transition: transform 0.3s ease;
}

.course-card {
  height: 400px;
  display: flex;
  flex-direction: column;
  transition: all 0.15s ease;
  overflow: hidden;
  border: none;
}

.course-card.is-hovered {
  transform: translateY(-5px);
  box-shadow: 0 15px 30px rgba(0, 0, 0, 0.1);
}

/* 点击效果 */
.course-card.is-clicked {
  transform: scale(0.98);
  opacity: 0.8;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.05);
  transition: all 0.1s ease;
}

.course-card-header {
  height: 200px;
  overflow: hidden;
  position: relative;
  background-color: #f5f7fa;
}

.image-skeleton {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, #f0f0f0 25%, #f8f8f8 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: loading 1.5s infinite;
  z-index: 1;
}

@keyframes loading {
  0% {
    background-position: 200% 0;
  }
  100% {
    background-position: -200% 0;
  }
}

.course-image-container {
  width: 100%;
  height: 100%;
  position: relative;
}

.course-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: all 0.5s ease;
  opacity: 0;
  transform: scale(1.05);
}

.course-image.image-loaded {
  opacity: 1;
  transform: scale(1);
}

.placeholder-image {
  width: 100%;
  height: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  background-color: #f5f7fa;
}

.course-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  opacity: 0;
  transition: opacity 0.3s ease;
  animation: fadeIn 0.3s forwards;
}

@keyframes fadeIn {
  to {
    opacity: 1;
  }
}

.overlay-button {
  transform: translateY(20px);
  animation: slideUp 0.3s forwards;
}

@keyframes slideUp {
  to {
    transform: translateY(0);
  }
}

.course-card-body {
  padding: 15px;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.course-title {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 15px;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  /* 限制文本显示行数为2行 */
  -webkit-line-clamp: 2;
  line-clamp: 2;
  -webkit-box-orient: vertical;
}

.course-meta {
  flex: 1;
}

.meta-item {
  display: flex;
  align-items: center;
  margin-bottom: 8px;
  color: #606266;
  font-size: 14px;
}

.meta-item .el-icon {
  margin-right: 5px;
  font-size: 16px;
  color: #909399;
}

.course-actions {
  margin-top: auto;
  display: flex;
  justify-content: flex-end;
  border-top: 1px solid #ebeef5;
  padding-top: 10px;
}

.visit-link {
  color: #409eff;
  display: flex;
  align-items: center;
}

.visit-link .el-icon {
  margin-right: 4px;
}

/* 分页容器样式 */
.pagination-container {
  margin: 30px 0;
  display: flex;
  justify-content: center;
}

.action-bar {
  display: none;
}

/* 搜索框样式 */
.search-container {
  position: relative;
  margin-left: 20px;
}

.search-input {
  width: 300px;
}

.search-input :deep(.el-input__inner) {
  border-radius: 20px;
}

.search-input :deep(.el-input__prefix) {
  left: 10px;
}

.search-results-info {
  margin: 10px 0;
  color: #606266;
  font-size: 14px;
  background-color: #f0f9ff;
  padding: 8px 15px;
  border-radius: 4px;
  border-left: 3px solid #409eff;
}

.highlight {
  color: #409eff;
  font-weight: bold;
}

.no-results {
  padding: 30px;
  text-align: center;
  background-color: #fff;
  border-radius: 4px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}
</style>
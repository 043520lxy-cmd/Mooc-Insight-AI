<template>
  <div class="home">

    <el-container>

      

      
      <el-main>
        <!-- 右上角课程分类导航栏 -->
        <div class="category-nav-sidebar">
          <div class="MuiStack-root mui-99yc2j">
            <div 
              v-for="category in categories" 
              :key="category.id" 
              class="MuiStack-root mui-1821gv5"
            >
              <div 
                class="MuiBox-root mui-d2gqnv"
                :class="{ 'mui-8ykmp9': activeCategoryId === category.id }"
                @click="scrollToCategory(category.id)"
                @mouseenter="setHoverCategory(category.id)"
                @mouseleave="setHoverCategory(null)"
              >
                {{ category.category }}
              </div>
            </div>
          </div>
        </div>
        
        <div class="container">
          <!-- 面包屑导航 -->
          <div class="breadcrumb">
            <router-link to="/user" class="breadcrumb-item">首页</router-link>
            <span class="breadcrumb-separator">></span>
            <span class="breadcrumb-current">课程分类</span>
          </div>
          
          <h2 class="page-title">课程分类</h2>
          <el-row :gutter="20">
            <el-col v-for="category in categories" :key="category.id" :xs="24" :sm="24" :md="24" :lg="24">
              <div class="category-section" :id="`category-${category.id}`">
                <div 
                  class="category-header" 
                  @click="gotoCategory(category.id)"
                  @mouseenter="setHoverCategory(category.id)" 
                  @mouseleave="setHoverCategory(null)"
                  :class="{ 
                    'hovered': hoverCategoryId === category.id, 
                    'clicked': clickedCategoryId === category.id
                  }"
                >
                  <h3>{{ category.category }}</h3>
                  <p>{{ category.description }}</p>
                  
                  <!-- 点击加载动画 -->
                  <div class="loader-container" v-if="clickedCategoryId === category.id">
                    <div class="loader">
                      <div class="loading-dots">
                        <div class="dot"></div>
                        <div class="dot"></div>
                        <div class="dot"></div>
                      </div>
                    </div>
                  </div>
                </div>
                
                <!-- 课程列表 -->
                <div class="courses-list" v-if="categoryCourses[category.id] && categoryCourses[category.id].length > 0">
                  <div class="courses-row">
                    <div v-for="course in categoryCourses[category.id]" :key="course.courseId" class="course-wrapper">
                      <div class="course-item" @click="gotoCourse(course.courseId)">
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
                        <div class="course-info">
                          <div class="course-title">{{ course.courseName }}</div>
                          <div class="course-school">{{ course.school?.schoolName }}</div>
                          <div class="course-teacher">{{ course.teacher?.teacherName }}</div>
                          <span class="enroll-count">{{ course.enrollmentCount || Math.floor(Math.random() * 5000) }}人参加</span>
                        </div>
                      </div>
                    </div>
                  </div>
                  <div class="view-more">
                    <el-button type="text" @click="gotoCategory(category.id)">查看更多 <el-icon><ArrowRight /></el-icon></el-button>
                  </div>
                </div>
                
                <!-- 加载中或无数据 -->
                <div class="no-courses" v-else-if="loadedCategories[category.id] && (!categoryCourses[category.id] || categoryCourses[category.id].length === 0)">
                  <el-empty description="暂无课程数据" />
                </div>
                <div class="courses-loading" v-else-if="loadingCategories[category.id]">
                  <el-skeleton :rows="1" animated />
                  <div class="loading-text">正在加载课程数据...</div>
                </div>
                <div class="courses-placeholder" v-else>
                  <div class="placeholder-content">
                    <el-icon class="placeholder-icon"><View /></el-icon>
                    <p>滚动到此处自动加载课程</p>
                  </div>
                </div>
              </div>
            </el-col>
          </el-row>
        </div>
      </el-main>

    </el-container>
    
    <!-- 全局过渡效果，用于页面切换时的动画 -->
    <div class="page-transition" v-if="isNavigating"></div>
    
    <!-- 页面初始化加载状态 -->
    <div class="page-loading-overlay" v-if="isPageLoading">
      <div class="page-loading-content">
        <div class="loading-dots">
          <div class="dot"></div>
          <div class="dot"></div>
          <div class="dot"></div>
        </div>
        <p class="page-loading-text">正在加载课程数据...</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { getAllCategories } from '@/api/category'
import { getCoursesByCategoryId } from '@/api/course'
import { ElLoading, ElMessage, ElSkeleton, ElEmpty, ElMessageBox } from 'element-plus'
import { ArrowRight, User, School } from '@element-plus/icons-vue'
const router = useRouter()
const categories = ref([])
const categoryCourses = reactive({}) // 存储每个分类下的课程
const isLoading = ref(false)
const isPageLoading = ref(true) // 页面初始化加载状态
const loadingCategories = reactive({}) // 存储每个分类的加载状态
const loadedCategories = reactive({}) // 存储已加载的分类

// 添加悬停状态变量
const hoverCategoryId = ref(null)
// 添加点击状态变量，用于控制点击动画
const clickedCategoryId = ref(null)
// 添加加载状态变量
const isNavigating = ref(false)
// 添加当前活跃分类变量
const activeCategoryId = ref(null)

// 设置当前悬停的分类ID
const setHoverCategory = (categoryId) => {
  if (!isNavigating.value) {
    hoverCategoryId.value = categoryId
  }
}

const fetchCategories = async () => {
  const loading = ElLoading.service({
    lock: true,
    text: '加载分类数据中...',
    background: 'rgba(255, 255, 255, 0.7)'
  })
  
  try {
    const res = await getAllCategories()
    if (res.code === 200) {
      categories.value = res.data
      
      // 设置第一个分类为活跃状态
      if (categories.value.length > 0) {
        activeCategoryId.value = categories.value[0].id
      }
      
      // 初始化加载状态
      categories.value.forEach(category => {
        loadingCategories[category.id] = false
        loadedCategories[category.id] = false
      })
    } else {
      ElMessage.error('获取分类数据失败: ' + res.message)
    }
  } catch (error) {
    ElMessage.error('获取分类数据失败')
    console.error('获取分类数据失败:', error)
  } finally {
    loading.close()
  }
}

// 获取单个分类下的课程
const fetchCategoryCourses = async (categoryId) => {
  // 如果已经加载过或正在加载，则跳过
  if (loadedCategories[categoryId] || loadingCategories[categoryId]) {
    return
  }
  
  loadingCategories[categoryId] = true
  
  try {
    const res = await getCoursesByCategoryId(categoryId)
    if (res.code === 200) {
      // 只取前5门课程
      categoryCourses[categoryId] = res.data.slice(0, 5).map(course => ({
        ...course,
        imageLoaded: false,
        // 只有当imageUrl不为空或null时才设置，否则为null
        imageUrl: course.imageUrl ? `/api/images/course/${course.courseId}?t=${new Date().getTime()}` : null
      }))
      loadedCategories[categoryId] = true
    } else {
      console.error(`获取分类 ${categoryId} 的课程失败:`, res.message)
      categoryCourses[categoryId] = []
    }
  } catch (err) {
    console.error(`获取分类 ${categoryId} 的课程失败:`, err)
    categoryCourses[categoryId] = []
  } finally {
    loadingCategories[categoryId] = false
  }
}

// 图片加载成功处理
const handleImageLoaded = (course) => {
  course.imageLoaded = true
}

// 图片加载失败处理
const handleImageError = (event, course) => {
  console.log(`图片加载失败: ${course.courseId}`, event)
  // 隐藏图片，使用CSS占位符
  course.imageUrl = null
  course.imageLoaded = true
}



// 跳转到分类页面
const gotoCategory = (categoryId) => {
  // 防止重复点击
  if (isNavigating.value) return
  
  // 设置状态
  isNavigating.value = true
  clickedCategoryId.value = categoryId
  
  try {
    // 跳转到分类页面
    router.push(`/user/category/${categoryId}`)
  } catch (error) {
    console.error('跳转到分类页面失败:', error)
  } finally {
    // 重置状态
    setTimeout(() => {
      isNavigating.value = false
      clickedCategoryId.value = null
    }, 200)
  }
}

// 滚动到指定分类
const scrollToCategory = (categoryId) => {
  const element = document.getElementById(`category-${categoryId}`)
  if (element) {
    element.scrollIntoView({
      behavior: 'smooth',
      block: 'start'
    })
    // 设置活跃分类
    activeCategoryId.value = categoryId
  }
}

// 跳转到课程详情页
const gotoCourse = (courseId) => {
  router.push(`/user/course/${courseId}`)
}

// 跳转到学校列表页
const gotoSchools = () => {
  router.push('/user/schools')
}

// Intersection Observer 实例
let intersectionObserver = null
let activeObserver = null // 用于检测活跃分类的观察器

// 初始化 Intersection Observer
const initIntersectionObserver = () => {
  // 清理现有观察器
  if (intersectionObserver) {
    intersectionObserver.disconnect()
  }
  if (activeObserver) {
    activeObserver.disconnect()
  }
  
  // 配置动态加载观察器选项
  const loadingOptions = {
    root: null,
    rootMargin: '200px 0px 200px 0px', // 提前200px开始加载
    threshold: [0.1] // 进入视口就触发
  }
  
  // 配置活跃状态观察器选项
  const activeOptions = {
    root: null,
    rootMargin: '-146px 0px -50% 0px', // 用于活跃状态检测
    threshold: [0, 0.1, 0.5, 1]
  }
  
  // 创建动态加载观察器
  intersectionObserver = new IntersectionObserver((entries) => {
    entries.forEach(entry => {
      if (entry.isIntersecting) {
        const categoryId = parseInt(entry.target.id.replace('category-', ''))
        
        // 动态加载课程数据
        if (categoryId && !loadedCategories[categoryId] && !loadingCategories[categoryId]) {
          fetchCategoryCourses(categoryId)
        }
      }
    })
  }, loadingOptions)
  
  // 创建活跃状态观察器
  activeObserver = new IntersectionObserver((entries) => {
    let bestEntry = null
    let maxIntersectionRatio = 0
    
    entries.forEach(entry => {
      if (entry.isIntersecting) {
        // 优先选择交集比例最大的元素
        if (entry.intersectionRatio > maxIntersectionRatio) {
          maxIntersectionRatio = entry.intersectionRatio
          bestEntry = entry
        }
        // 如果交集比例相同，选择更靠上的元素
        else if (entry.intersectionRatio === maxIntersectionRatio && bestEntry) {
          const currentTop = entry.boundingClientRect.top
          const bestTop = bestEntry.boundingClientRect.top
          if (currentTop < bestTop) {
            bestEntry = entry
          }
        }
      }
    })
    
    // 更新活跃分类
    if (bestEntry) {
      const categoryId = bestEntry.target.id.replace('category-', '')
      if (categoryId && categoryId !== activeCategoryId.value) {
        activeCategoryId.value = parseInt(categoryId)
      }
    }
  }, activeOptions)
  
  // 观察所有分类元素
  categories.value.forEach(category => {
    const element = document.getElementById(`category-${category.id}`)
    if (element) {
      intersectionObserver.observe(element)
      activeObserver.observe(element)
    }
  })
}

// 滚动监听函数（保留作为备用方案）
const handleScroll = () => {
  if (categories.value.length === 0) return
  
  let currentActiveId = null
  const navbarHeight = 64 // 顶部导航栏高度
  const sidebarTop = 210 // 右侧导航栏top位置
  const triggerOffset = sidebarTop - navbarHeight // 实际触发偏移量 = 146px
  
  // 遍历所有分类，找到当前应该高亮的分类
  for (let i = 0; i < categories.value.length; i++) {
    const category = categories.value[i]
    const element = document.getElementById(`category-${category.id}`)
    
    if (element) {
      const rect = element.getBoundingClientRect()
      
      // 分类区域顶部相对于视口的位置
      const elementTop = rect.top
      const elementBottom = rect.bottom
      
      // 检查分类是否应该被激活
      // 条件：分类顶部已经到达或超过触发线，且分类底部还在触发线下方
      if (elementTop <= triggerOffset && elementBottom > triggerOffset) {
        currentActiveId = category.id
        break // 找到第一个符合条件的就停止
      }
      
      // 特殊处理：如果是最后一个分类且已经进入视口
      if (i === categories.value.length - 1 && elementTop <= triggerOffset) {
        currentActiveId = category.id
        break
      }
    }
  }
  
  // 如果没有找到符合条件的分类，使用第一个可见的分类
  if (!currentActiveId) {
    for (const category of categories.value) {
      const element = document.getElementById(`category-${category.id}`)
      if (element) {
        const rect = element.getBoundingClientRect()
        // 分类在视口中可见
        if (rect.bottom > navbarHeight && rect.top < window.innerHeight) {
          currentActiveId = category.id
          break
        }
      }
    }
  }
  
  // 更新活跃分类
  if (currentActiveId && currentActiveId !== activeCategoryId.value) {
    activeCategoryId.value = currentActiveId
  }
}

onMounted(async () => {
  await fetchCategories()
  // 初始化 Intersection Observer
  setTimeout(async () => {
    initIntersectionObserver()
    // 备用：添加滚动监听
    window.addEventListener('scroll', handleScroll, { passive: true })
    // 初始化时检查一次
    handleScroll()
    
    // 预加载第一个分类的课程数据
    if (categories.value.length > 0) {
      const firstCategoryId = categories.value[0].id
      
      // 等待第一个分类加载完成后关闭页面加载状态
      try {
        await fetchCategoryCourses(firstCategoryId)
        // 延迟一点时间让用户看到加载完成的效果
        setTimeout(() => {
          isPageLoading.value = false
        }, 300)
      } catch (error) {
        console.error('预加载课程数据失败:', error)
        // 即使失败也要关闭加载状态
        isPageLoading.value = false
      }
    } else {
      // 如果没有分类数据，直接关闭加载状态
      isPageLoading.value = false
    }
  }, 500)
})

onUnmounted(() => {
  // 清理 Intersection Observer
  if (intersectionObserver) {
    intersectionObserver.disconnect()
    intersectionObserver = null
  }
  if (activeObserver) {
    activeObserver.disconnect()
    activeObserver = null
  }
  // 移除滚动监听
  window.removeEventListener('scroll', handleScroll)
})
</script>

<style scoped>
/* 重置样式，确保没有默认边距影响布局 */
* {
  box-sizing: border-box;
}

.home {
  min-height: 100vh;
  background: #ffffff;
}

/* 导航栏样式 */




















.el-container {
  height: 100%;
  position: relative;
}

.el-main {
  padding-top: 64px;
}





.footer {
  background-color: #f5f7fa;
  color: #606266;
  text-align: center;
  line-height: 60px;
}

.page-title {
  margin-bottom: 20px;
  border-left: 4px solid #409eff;
  padding-left: 10px;
}

/* 分类板块样式 */
.category-section {
  margin-bottom: 30px;
  border-radius: 8px;
  background-color: #FFFFFF;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

/* 分类头部样式 */
.category-header {
  padding: 20px;
  cursor: pointer;
  border-bottom: 1px solid #ebeef5;
  transition: all 0.6s ease;
  background-color: #FFFFFF;
  border-left: 3px solid transparent;
  position: relative;
}

.category-header h3 {
  margin-bottom: 10px;
  color: #303133;
  transition: color 0.6s ease;
}

.category-header p {
  color: #606266;
  font-size: 14px;
  transition: color 0.6s ease;
}

/* 悬停状态样式 */
.category-header.hovered {
  background-color: rgba(64, 158, 255, 0.1);
  border-left: 3px solid #409eff;
}

.category-header.hovered h3 {
  color: #409eff;
}

.category-header.clicked {
  background-color: rgba(64, 158, 255, 0.2);
  border-left: 3px solid #409eff;
  transition: all 0.3s ease;
}

/* 课程列表样式 */
.courses-list {
  padding: 15px 15px 25px 15px;
}

.courses-row {
  display: flex;
  justify-content: space-between;
  gap: 10px;
  width: 100%;
}

.course-wrapper {
  flex: 0 0 19.2%;
  position: relative;
}

.course-item {
  cursor: pointer;
  border-radius: 4px;
  overflow: hidden;
  transition: all 0.3s ease;
  margin-bottom: 0;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  background-color: #fff;
  height: 100%;
  display: flex;
  flex-direction: column;
  max-height: 240px; /* 保持窄长形状 */
  position: relative;
}

.course-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.15);
}

.course-image-container {
  width: 100%;
  height: 0;
  padding-bottom: 70%; /* 改为更窄更长的比例 */
  position: relative;
  overflow: hidden;
  background-color: #f5f7fa;
}

.course-image {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: opacity 0.3s ease, transform 0.3s ease;
}

.course-image:not(.image-loaded) {
  opacity: 0;
}

.course-image.image-loaded {
  opacity: 1;
}

.course-item:hover .course-image {
  transform: scale(1.05);
}

.course-info {
  padding: 8px 10px;
  display: flex;
  flex-direction: column;
  flex-grow: 1;
}

.course-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 5px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  line-clamp: 2; /* 标准属性，提供更好的浏览器兼容性 */
  -webkit-box-orient: vertical;
  line-height: 1.3;
  min-height: 2.6em;
}

.course-school, .course-teacher {
  font-size: 12px;
  margin-bottom: 2px;
  line-height: 1.2;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  color: #606266;
  padding-right: 10px; /* 为参与人数腾出空间 */
}

.course-teacher {
  color: #909399;
  margin-bottom: 24px; /* 为参与人数腾出空间 */
}

.enroll-count {
  position: absolute;
  bottom: 8px;
  right: 10px;
  background-color: rgba(64, 158, 255, 0.1);
  color: #409eff;
  padding: 2px 8px;
  border-radius: 10px;
  font-size: 12px;
  font-weight: 500;
}

.view-more {
  text-align: right;
  margin-top: 8px;
  padding-right: 5px;
}

.no-courses {
  padding: 30px;
  display: flex;
  justify-content: center;
}

.courses-loading {
  padding: 20px;
}

.loading-text {
  text-align: center;
  color: #909399;
  font-size: 14px;
  margin-top: 10px;
}

.courses-placeholder {
  padding: 40px 20px;
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 120px;
}

.placeholder-content {
  text-align: center;
  color: #c0c4cc;
}

.placeholder-icon {
  font-size: 32px;
  margin-bottom: 10px;
  color: #e4e7ed;
}

.placeholder-content p {
  margin: 0;
  font-size: 14px;
  color: #909399;
}

/* 新的页面过渡效果 */
.page-transition {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(255, 255, 255, 0.4);
  backdrop-filter: blur(2px);
  z-index: 99;
  animation: fadeIn 0.3s ease-in-out;
  pointer-events: none;
}

/* 页面初始化加载覆盖层 */
.page-loading-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(255, 255, 255, 0.4);
  backdrop-filter: blur(2px);
  z-index: 99;
  display: flex;
  justify-content: center;
  align-items: center;
  animation: fadeIn 0.3s ease-in-out;
  pointer-events: none;
}

@keyframes fadeIn {
  from { 
    opacity: 0; 
  }
  to { 
    opacity: 1; 
  }
}

.page-loading-content {
  text-align: center;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.loading-dots {
  display: flex;
  justify-content: center;
  align-items: center;
  margin-bottom: 16px;
}

.dot {
  width: 8px;
  height: 8px;
  margin: 0 4px;
  border-radius: 50%;
  background-color: #409eff;
  animation: dot-bounce 1.4s infinite ease-in-out both;
}

.dot:nth-child(1) {
  animation-delay: -0.32s;
}

.dot:nth-child(2) {
  animation-delay: -0.16s;
}

@keyframes dot-bounce {
  0%, 80%, 100% {
    transform: scale(0);
    opacity: 0.8;
  }
  40% {
    transform: scale(1);
    opacity: 1;
  }
}

.page-loading-text {
  color: #606266;
  font-size: 14px;
  margin: 0;
  font-weight: 500;
}

@keyframes rotate {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

@keyframes spin {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

@keyframes fadeIn {
  from { 
    opacity: 0; 
  }
  to { 
    opacity: 1; 
  }
}

/* 加载动画容器 */
.loader-container {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  justify-content: center;
  align-items: center;
  background-color: rgba(255, 255, 255, 0.7);
  z-index: 5;
}

.loader {
  display: flex;
  justify-content: center;
  align-items: center;
}

.loading-dots {
  display: flex;
  justify-content: center;
  align-items: center;
}

.dot {
  width: 8px;
  height: 8px;
  margin: 0 4px;
  border-radius: 50%;
  background-color: #409eff;
  animation: dot-bounce 1.4s infinite ease-in-out both;
}

.dot:nth-child(1) {
  animation-delay: -0.32s;
}

.dot:nth-child(2) {
  animation-delay: -0.16s;
}

@keyframes dot-bounce {
  0%, 80%, 100% {
    transform: scale(0);
    opacity: 0.8;
  }
  40% {
    transform: scale(1);
    opacity: 1;
  }
}

/* 面包屑导航样式 */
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
  transition: color 0.3s ease;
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

/* 容器样式 */
.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

/* 响应式设计 */
@media (max-width: 1024px) {
  
  
  
  
  .courses-row {
    gap: 8px;
  }
  
  .course-wrapper {
    flex: 0 0 19%;
  }
}

@media (max-width: 768px) {
  
  
  
  
  
  
  
  
  .container {
    padding: 15px;
  }
  
  .courses-row {
    flex-wrap: wrap;
    gap: 10px;
  }
  
  .course-wrapper {
    flex: 0 0 48%;
  }
  
  .category-header {
    padding: 15px;
  }
  
  .courses-list {
    padding: 10px;
  }
}

@media (max-width: 480px) {
  
  
  
  
  .container {
    padding: 10px;
  }
  
  .course-wrapper {
    flex: 0 0 100%;
  }
  
  .header-content h1 {
    font-size: 20px;
  }
  
  .page-title {
    font-size: 18px;
  }
}

/* 右上角课程分类导航栏样式 - Material-UI风格 */
.category-nav-sidebar {
  position: fixed;
  top: 210px;
  right: 20px;
  width: 200px;
  z-index: 100;
}

.MuiStack-root.mui-99yc2j {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.MuiStack-root.mui-1821gv5 {
  display: flex;
  flex-direction: column;
}

.MuiBox-root.mui-d2gqnv {
  padding: 6px 16px;
  font-size: 12px;
  font-weight: 400;
  color: #666;
  cursor: pointer;
  border-radius: 4px;
  transition: all 0.2s ease;
  text-decoration: none;
  background-color: transparent;
}

.MuiBox-root.mui-d2gqnv:hover {
  color: #1976d2;
}

.MuiBox-root.mui-8ykmp9 {
  padding: 6px 16px;
  font-size: 12px;
  font-weight: 500;
  color: #1976d2;
  cursor: pointer;
  border-radius: 4px;
  background-color: transparent;
  text-decoration: none;
}

/* 响应式设计 */
@media (max-width: 1024px) {
  .category-nav-sidebar {
    display: none;
  }
}
</style>
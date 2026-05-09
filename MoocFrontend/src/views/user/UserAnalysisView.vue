<template>
  <div class="analysis-view">
    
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
            <span class="breadcrumb-current">评论分析</span>
          </div>
          
          
          
          <!-- 分析工具按钮已移除，用户只能查看现有分析结果 -->
          
          <div class="analysis-content" v-loading="loading">
            <template v-if="!loading && hasData">
              <!-- Tab导航栏 -->
              <el-tabs v-model="activeTab" @tab-click="handleTabClick" class="analysis-tabs">
                <!-- 评论数据总览 Tab -->
                <el-tab-pane label="评论数据总览" name="overview">
                  <div class="chart-container">
                <el-row :gutter="20">
                  <el-col :span="24">
                    <h3 class="chart-title">评论数据总览</h3>
                    <div class="stats-panel">
                      <div class="stat-item">
                        <span class="stat-label">总评论数</span>
                        <span class="stat-value highlight">{{ totalComments }}</span>
                      </div>
                      <div class="stat-item">
                        <span class="stat-label">评论平均分</span>
                        <span class="stat-value highlight">{{ avgRating }}</span>
                      </div>
                      <div class="stat-item">
                        <span class="stat-label">高峰活跃时段</span>
                        <span class="stat-value highlight">{{ getPeakHour() }}</span>
                      </div>
                    </div>
                  </el-col>
                  
                  <el-col :span="24">
                    <div class="chart-box">
                      <div class="chart-header">
                        <h3 class="chart-title">评论时段分布</h3>
                        <div class="chart-tools">
                          <el-button 
                            type="text" 
                            size="small" 
                            @click="downloadImage"
                            title="下载图片"
                          >
                            <el-icon><Download /></el-icon>
                          </el-button>
                        </div>
                      </div>
                      <div class="chart" ref="hourlyChartRef"></div>
                    </div>
                  </el-col>
                </el-row>
              </div>
            </el-tab-pane>
            
            <!-- 评论词云 Tab -->
            <el-tab-pane label="评论词云" name="wordcloud">
              <div class="chart-container">
                <el-row :gutter="20">
                  <!-- 词云显示区域 -->
                  <el-col :span="24">
                    <div class="chart-box">
                      <div class="chart-header">
                        <h3 class="chart-title">评论词云</h3>
                        <!-- 词云生成按钮已移除，用户只能查看现有词云 -->
                      </div>
                      <div class="wordcloud-container">
                        <div v-if="hasWordcloud" class="wordcloud-content">
                          <div class="wordcloud-image">
                            <img 
                              :src="wordcloudData.imageUrl" 
                              alt="评论词云" 
                              @load="handleImageLoad"
                              @error="handleImageError"
                              style="max-width: 100%; height: auto;"
                            />
                          </div>
                          <div class="wordcloud-stats">
                            <h4>高频词汇</h4>
                            <ul class="wordcloud-words">
                              <li v-for="(item, index) in wordcloudData.topWords" :key="index" class="wordcloud-word-item">
                                <span class="word">{{ item.word }}</span>
                                <span class="count">{{ item.count }}</span>
                              </li>
                            </ul>
                          </div>
                        </div>
                        <el-empty v-else description='暂无词云数据' />
                      </div>
                    </div>
                  </el-col>
                </el-row>
              </div>
            </el-tab-pane>
            
            <!-- 评论情感分析 Tab -->
            <el-tab-pane label="评论情感分析" name="sentiment">
              <div class="chart-container">
                <el-row :gutter="20">
                  <el-col :span="24">
                    <div class="chart-box modern-box">
                      <div class="chart-header">
                        <h3 class="chart-title">评论情感分析</h3>
                      </div>
                      
                      <!-- 情感分析数据总览 -->
                      <div v-if="hasSentimentData" class="sentiment-analysis-content modern-sentiment">
                        <!-- 顶层指标卡片 -->
                        <el-row :gutter="20" class="mb-20">
                          <el-col :span="6">
                            <el-card shadow="hover" class="stat-card modern-stat">
                              <div class="stat-icon"><el-icon><DataLine /></el-icon></div>
                              <div class="stat-info">
                                <div class="stat-label">分析评论数</div>
                                <div class="stat-value highlight">{{ sentimentData.positive + sentimentData.neutral + sentimentData.negative }}<span class="sub-text">/{{ sentimentData.total_comments }}</span></div>
                              </div>
                            </el-card>
                          </el-col>
                          <el-col :span="6">
                            <el-card shadow="hover" class="stat-card modern-stat">
                              <div class="stat-icon"><el-icon><PieChart /></el-icon></div>
                              <div class="stat-info">
                                <div class="stat-label">平均情感得分</div>
                                <div class="stat-value highlight">{{ formatSentimentScore(sentimentData.avg_sentiment_score) }}</div>
                              </div>
                            </el-card>
                          </el-col>
                          <el-col :span="6">
                            <el-card shadow="hover" class="stat-card modern-stat">
                              <div class="stat-icon"><el-icon><TrendCharts /></el-icon></div>
                              <div class="stat-info">
                                <div class="stat-label">整体情感倾向</div>
                                <div class="stat-value" :class="getSentimentClass(sentimentData.avg_sentiment_score)">
                                  {{ getSentimentLabel(sentimentData.avg_sentiment_score) }}
                                </div>
                              </div>
                            </el-card>
                          </el-col>
                          <el-col :span="6">
                            <el-card shadow="hover" class="stat-card modern-stat">
                              <div class="stat-icon filtered-icon"><el-icon><Filter /></el-icon></div>
                              <div class="stat-info">
                                <div class="stat-label">过滤无意义评论</div>
                                <div class="stat-value filtered">{{ getFilteredCommentsCount() }}<span class="sub-text">条</span></div>
                              </div>
                            </el-card>
                          </el-col>
                        </el-row>
                        
                        <!-- 下方图表和评论区域 -->
                        <el-row :gutter="20">
                          <!-- 情感极性环形图 -->
                          <el-col :span="10">
                            <el-card shadow="hover" class="chart-card modern-card">
                              <template #header>
                                <div class="card-header">
                                  <span>情感极性分布</span>
                                </div>
                              </template>
                              <div class="sentiment-chart-wrapper">
                                <div class="sentiment-chart" ref="sentimentChartRef"></div>
                              </div>
                            </el-card>
                          </el-col>
                          
                          <!-- 典型评论展示 -->
                          <el-col :span="14">
                            <el-card shadow="hover" class="comments-card modern-card">
                              <template #header>
                                <div class="card-header comment-card-header">
                                  <span>典型评论展示</span>
                                  <div class="comment-toggle">
                                    <el-radio-group v-model="typicalCommentType" size="small">
                                      <el-radio-button label="positive">正向评论</el-radio-button>
                                      <el-radio-button label="negative">负向评论</el-radio-button>
                                    </el-radio-group>
                                  </div>
                                </div>
                              </template>
                              
                              <div class="typical-comments-content single-column">
                                <!-- 正向评论列表 -->
                                <div v-if="typicalCommentType === 'positive'" class="comments-scroll full-width">
                                  <div v-for="(comment, index) in positiveComments" :key="'pos-'+index" class="modern-comment-card positive">
                                    <div class="comment-icon positive">
                                      <el-icon><SuccessFilled /></el-icon>
                                    </div>
                                    <div class="comment-main">
                                      <div class="comment-body">{{ comment.content }}</div>
                                      <div class="comment-footer">
                                        <span class="sentiment-score">正面概率: {{ formatSentimentScore(comment.positive_prob * 100) }}%</span>
                                      </div>
                                    </div>
                                  </div>
                                  <el-empty v-if="positiveComments.length === 0" description="暂无正向典型评论" :image-size="80" />
                                </div>
                                
                                <!-- 负向评论列表 -->
                                <div v-else class="comments-scroll full-width">
                                  <div v-for="(comment, index) in negativeComments" :key="'neg-'+index" class="modern-comment-card negative">
                                    <div class="comment-icon negative">
                                      <el-icon><WarningFilled /></el-icon>
                                    </div>
                                    <div class="comment-main">
                                      <div class="comment-body">{{ comment.content }}</div>
                                      <div class="comment-footer">
                                        <span class="sentiment-score">负面概率: {{ formatSentimentScore((1 - comment.negative_prob) * 100) }}%</span>
                                      </div>
                                    </div>
                                  </div>
                                  <el-empty v-if="negativeComments.length === 0" description="暂无负向典型评论" :image-size="80" />
                                </div>
                              </div>
                            </el-card>
                          </el-col>
                        </el-row>
                      </div>
                      
                      <el-empty v-else description='暂无情感分析数据' />
                    </div>
                  </el-col>
                </el-row>
              </div>
            </el-tab-pane>
          </el-tabs>
            </template>
            <el-empty 
              v-else-if="!loading && !hasData" 
              description='暂无评论分析数据' 
            />
          </div>
        </div>
      </el-main>

    </el-container>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch, onBeforeUnmount, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getCourseById } from '@/api/course'
import { 
  getCommentTimeAnalysis, 
  getCommentWordcloud,
  getCommentSentimentAnalysis
} from '@/api/comment'
import { ElMessage } from 'element-plus'
import { Download, ArrowRight, DataLine, PieChart, TrendCharts, Filter, SuccessFilled, WarningFilled } from '@element-plus/icons-vue'
import * as echarts from 'echarts'

const route = useRoute()
const router = useRouter()
const courseId = ref(0)
const course = ref({})
const loading = ref(false)
// 移除analyzing状态，用户无法触发重新分析
const hasData = ref(false)
const totalComments = ref(0)
const avgRating = ref(0)

// Tab导航相关
const activeTab = ref('overview')
const handleTabClick = (tab) => {
  activeTab.value = tab.name
}

// 图表DOM引用
const hourlyChartRef = ref(null)
const sentimentChartRef = ref(null) // 情感分析图表引用

// 图表实例
let hourlyChart = null
let sentimentChart = null

// 分析数据
const analysisData = reactive({
  hourly: {}
})

// 词云相关数据（移除生成状态）
const hasWordcloud = ref(false)
const wordcloudData = reactive({
  imageUrl: '',
  topWords: []
})

// 情感分析相关数据（移除分析状态）
const hasSentimentData = ref(false)
const typicalCommentType = ref('positive') // 'positive' or 'negative'
const sentimentData = reactive({
  total_comments: 0,
  avg_sentiment_score: 0,
  positive: 0,
  neutral: 0,
  negative: 0
})
const positiveComments = ref([])
const negativeComments = ref([])

// 获取课程信息
const fetchCourse = async () => {
  try {
    const res = await getCourseById(courseId.value)
    course.value = res.data
  } catch (error) {
    ElMessage.error('获取课程数据失败')
    console.error('获取课程数据失败:', error)
  }
}

// 获取评论时间分析数据
const fetchAnalysisData = async () => {
  loading.value = true
  try {
    const res = await getCommentTimeAnalysis(courseId.value)
    
    // 更新分析数据
    if (res.data && !res.data.error) {
      analysisData.hourly = res.data.hourly || {}
      totalComments.value = res.data.total_comments || 0
      
      // 改进平均分处理，确保始终是一位小数的字符串
      const rating = res.data.avg_rating !== undefined ? res.data.avg_rating : 0;
      try {
        // 将评分转换为数字，然后格式化为1位小数
        avgRating.value = Number(rating).toFixed(1);
      } catch (e) {
        console.error('评分格式化错误:', e);
        avgRating.value = "0.0";
      }
      
      hasData.value = totalComments.value > 0
    } else {
      hasData.value = false
      if (res.data && res.data.error) {
        console.error('获取分析数据错误:', res.data.error)
      }
    }
    
    // 获取词云数据
    fetchWordcloudData()
    // 获取情感分析数据
    fetchSentimentAnalysis()
  } catch (error) {
    ElMessage.error('获取评论时间分析数据失败')
    console.error('获取评论时间分析数据失败:', error)
    hasData.value = false
  } finally {
    loading.value = false
    
    // 渲染图表
    if (hasData.value) {
      renderCharts()
    }
  }
}



// 渲染图表
const renderCharts = () => {
  // 确保DOM已渲染
  nextTick(() => {
    renderHourlyChart()
    if (hasSentimentData.value) {
      renderSentimentChart()
    }
  })
}

// 渲染小时分布图
const renderHourlyChart = () => {
  if (!hourlyChartRef.value) return
  
  // 准备数据
  const hours = Array.from({ length: 24 }, (_, i) => i)
  const data = hours.map(hour => parseInt(analysisData.hourly[hour.toString()] || 0))
  
  // 初始化图表
  if (!hourlyChart) {
    hourlyChart = echarts.init(hourlyChartRef.value)
  }
  
  // 配置项
  const option = {
    title: {
      text: '',
      left: 'center'
    },
    tooltip: {
      trigger: 'axis',
      formatter: function(params) {
        const hour = params[0].dataIndex;
        return `${hour}:00 - ${hour}:59<br/>评论数: ${params[0].value}`;
      }
    },
    xAxis: {
      type: 'category',
      data: hours.map(h => h),
      name: '小时',
      axisLabel: {
        interval: 0
      }
    },
    yAxis: {
      type: 'value',
      name: '评论数'
    },
    series: [{
      name: '评论数',
      type: 'bar',
      data: data,
      itemStyle: {
        color: function(params) {
          // 根据时段变化颜色
          const colors = ['#8378EA', '#96BFFF', '#37A2FF', '#FFB980', '#FF7C7C'];
          if (params.value === Math.max(...data)) {
            return '#FF7C7C'; // 最高峰值为红色
          } else if (params.dataIndex < 6) { // 凌晨
            return colors[0];
          } else if (params.dataIndex < 12) { // 上午
            return colors[1];
          } else if (params.dataIndex < 18) { // 下午
            return colors[2];
          } else { // 晚上
            return colors[3];
          }
        }
      }
    }],
    toolbox: {
      show: false
    },
    grid: {
      left: '5%',
      right: '5%',
      bottom: '10%',
      containLabel: true
    }
  }
  
  // 设置配置项
  hourlyChart.setOption(option)
}

// 获取最活跃的时段
const getPeakHour = () => {
  let maxHour = '0'
  let maxCount = 0
  
  for (const [hour, count] of Object.entries(analysisData.hourly)) {
    if (count > maxCount) {
      maxCount = count
      maxHour = hour
    }
  }
  
  return `${maxHour}:00-${maxHour}:59`
}

// 移除handleAnalyze方法，用户无法触发重新分析

// 返回按钮
const goBack = () => {
  console.log('返回到课程详情页，课程ID:', courseId.value)
  router.push({
    name: 'course',
    params: { id: courseId.value.toString() }
  })
}

// 窗口大小变化时重新调整图表大小
const handleResize = () => {
  if (hourlyChart) hourlyChart.resize()
}

// 销毁图表实例
const destroyCharts = () => {
  if (hourlyChart) {
    hourlyChart.dispose()
    hourlyChart = null
  }
  if (sentimentChart) {
    sentimentChart.dispose()
    sentimentChart = null
  }
}

// 下载图表为图片
const downloadImage = () => {
  if (!hourlyChart) return
  
  try {
    // 获取图表的图片数据URL
    const url = hourlyChart.getDataURL({
      type: 'png',
      backgroundColor: '#fff',
      pixelRatio: 2
    })
    
    // 创建一个临时链接并触发下载
    const link = document.createElement('a')
    link.href = url
    link.download = `评论时段分布_${course.value.name || '课程'}_${new Date().toLocaleDateString()}.png`
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    
    ElMessage.success('图表已下载')
  } catch (error) {
    console.error('下载图表失败:', error)
    ElMessage.error('下载图表失败')
  }
}

// 获取词云数据
const fetchWordcloudData = async () => {
  try {
    const res = await getCommentWordcloud(courseId.value)
    
    if (res.data && !res.data.error && res.data.word_counts && res.data.word_counts.length > 0) {
      // 构建词云图片的URL路径
      wordcloudData.imageUrl = `/api/images/wordcloud/wordcloud_${courseId.value}.png?t=${new Date().getTime()}`
      
      // 处理词频数据
      const wordCounts = res.data.word_counts || []
      wordcloudData.topWords = wordCounts.slice(0, 10) // 取前10个高频词
      
      hasWordcloud.value = true
    } else {
      hasWordcloud.value = false
      if (res.data && res.data.error) {
        console.error('获取词云数据错误:', res.data.error)
      }
    }
  } catch (error) {
    console.error('获取评论词云数据失败:', error)
    hasWordcloud.value = false
  }
}

// 移除handleGenerateWordcloud方法，用户无法触发词云生成

// 图片加载处理
const handleImageLoad = () => {
  console.log('词云图片加载成功:', wordcloudData.imageUrl)
}

const handleImageError = (event) => {
  console.error('词云图片加载失败:', wordcloudData.imageUrl)
  console.error('错误事件:', event)
  ElMessage.error('词云图片加载失败，请检查图片是否存在')
}

// 移除handleAnalyzeSentiment方法，用户无法触发情感分析

// 渲染情感极性饼图
const renderSentimentChart = () => {
  if (!sentimentChartRef.value) return
  
  // 获取数据
  const distribution = {
    positive: sentimentData.positive || 0,
    neutral: sentimentData.neutral || 0,
    negative: sentimentData.negative || 0
  }
  
  // 准备数据
  const pieData = [
    { value: distribution.positive, name: '正向评论', itemStyle: { color: '#67C23A' } },
    { value: distribution.neutral, name: '中性评论', itemStyle: { color: '#909399' } },
    { value: distribution.negative, name: '负向评论', itemStyle: { color: '#F56C6C' } }
  ]
  
  // 确保容器有正确的尺寸
  const container = sentimentChartRef.value
  container.style.width = '100%'
  container.style.height = '400px'
  
  // 初始化图表
  if (!sentimentChart) {
    sentimentChart = echarts.init(container, null, {
      width: container.offsetWidth || 600,
      height: 400
    })
  }
  
  // 配置项
  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)',
      textStyle: {
        fontSize: 14
      }
    },
    legend: {
      orient: 'horizontal',
      bottom: '5%',
      textStyle: {
        fontSize: 14
      }
    },
    series: [
      {
        name: '情感极性',
        type: 'pie',
        radius: ['40%', '65%'], // 缩小半径比例，留出空间给标签，防止溢出
        center: ['50%', '50%'], // 绝对居中
        avoidLabelOverlap: true,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: true,
          formatter: '{b}\n{d}%', // 简化标签内容，防止过长
          fontSize: 12,
          fontWeight: '500',
        },
        labelLine: {
          show: true,
          length: 15,
          length2: 10,
          smooth: true
        },
        emphasis: {
          label: {
            show: true,
            fontSize: '16',
            fontWeight: 'bold'
          },
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        },
        // 动画配置，让环形图有弹出效果
        animationType: 'scale',
        animationEasing: 'elasticOut',
        animationDelay: function (idx) {
          return Math.random() * 200;
        },
        animationDuration: 1200,
        data: pieData.sort(function (a, b) { return a.value - b.value; }) // 排序以增强视觉效果
      }
    ]
  }
  
  // 设置配置项
  sentimentChart.setOption(option)
  
  // 强制调整图表大小以适应容器
  setTimeout(() => {
    if (sentimentChart) {
      sentimentChart.resize()
    }
  }, 100)
}

// 获取情感分析数据
const fetchSentimentAnalysis = async () => {
  try {
    const res = await getCommentSentimentAnalysis(courseId.value)
    
    if (res.data && !res.data.error && res.data.total_comments > 0) {
      // 处理情感分析数据
      sentimentData.total_comments = res.data.total_comments || 0
      sentimentData.avg_sentiment_score = res.data.avg_sentiment_score || 0
      
      // 处理过滤统计数据
      sentimentData.filtered_comments_count = res.data.filtered_comments_count || 0
      sentimentData.ignored_comments_count = res.data.ignored_comments_count || 0
      
      // 提取情感分布数据
      const distribution = res.data.sentiment_distribution || {}
      sentimentData.positive = distribution.positive || 0
      sentimentData.neutral = distribution.neutral || 0
      sentimentData.negative = distribution.negative || 0
      
      // 提取典型评论
      const detailedResults = res.data.detailed_results || []
      
      // 获取正向评论(情感值为2)
      positiveComments.value = detailedResults
        .filter(item => item.sentiment_value === 2)
        .sort((a, b) => b.positive_prob - a.positive_prob)
        .slice(0, 5) // 取前5条
      
      // 获取负向评论(情感值为0)
      negativeComments.value = detailedResults
        .filter(item => item.sentiment_value === 0)
        .sort((a, b) => b.negative_prob - a.negative_prob)
        .slice(0, 5) // 取前5条
      
      hasSentimentData.value = true
      
      // 渲染情感分析图表
      nextTick(() => {
        renderSentimentChart()
      })
    } else {
      hasSentimentData.value = false
      if (res.data && res.data.error) {
        console.error('获取情感分析数据错误:', res.data.error)
      }
    }
  } catch (error) {
    console.error('获取情感分析数据失败:', error)
    hasSentimentData.value = false
  }
}

// 格式化情感得分，保留两位小数
const formatSentimentScore = (score) => {
  if (score === undefined || score === null) return '0.00'
  return Number(score).toFixed(2)
}

// 获取情感标签
const getSentimentLabel = (score) => {
  if (score >= 0.7) return '积极正向'
  if (score >= 0.4) return '偏向正面'
  if (score >= 0.3) return '中性'
  if (score >= 0.1) return '偏向负面'
  return '消极负向'
}

// 获取情感样式类
const getSentimentClass = (score) => {
  if (score >= 0.7) return 'positive'
  if (score >= 0.4) return 'neutral-positive'
  if (score >= 0.3) return 'neutral'
  if (score >= 0.1) return 'neutral-negative'
  return 'negative'
}

// 获取过滤掉的评论数量
const getFilteredCommentsCount = () => {
  if (!hasSentimentData.value || !sentimentData) return 0
  // 从情感分析数据中获取过滤掉的评论数量
  return sentimentData.ignored_comments_count || 0
}

onMounted(() => {
  if (route.params.id) {
    courseId.value = parseInt(route.params.id)
    console.log('分析页面加载，课程ID:', courseId.value)
    fetchCourse()
    fetchAnalysisData()
    window.addEventListener('resize', handleResize)
  } else {
    ElMessage.error('无效的课程ID')
    router.push('/')
  }
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  destroyCharts()
})

// 监听路由参数变化，确保参数更新时重新加载数据
watch(() => route.params.id, (newId) => {
  if (newId && newId !== courseId.value.toString()) {
    courseId.value = parseInt(newId)
    console.log('课程ID变更:', courseId.value)
    fetchCourse()
    fetchAnalysisData()
  }
})
</script>

<style scoped>
/* === 新版情感分析样式 === */
.modern-sentiment {
  margin-top: 10px;
}
.mb-20 {
  margin-bottom: 20px;
}
.modern-stat {
  border-radius: 12px;
  border: none;
  background: linear-gradient(145deg, #ffffff, #f8faff);
  box-shadow: 0 4px 16px rgba(0,0,0,0.04) !important;
  transition: transform 0.3s ease;
}
.modern-stat:hover {
  transform: translateY(-5px);
}
.modern-stat :deep(.el-card__body) {
  display: flex;
  align-items: center;
  padding: 20px;
}
.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  background: rgba(64, 158, 255, 0.1);
  color: #409EFF;
  display: flex;
  justify-content: center;
  align-items: center;
  font-size: 24px;
  margin-right: 16px;
}
.stat-icon.filtered-icon {
  background: rgba(245, 108, 108, 0.1);
  color: #F56C6C;
}
.stat-info {
  flex: 1;
}
.stat-info .stat-label {
  font-size: 13px;
  color: #909399;
  margin-bottom: 4px;
}
.stat-info .stat-value {
  font-size: 24px;
  font-weight: 700;
}
.sub-text {
  font-size: 14px;
  color: #C0C4CC;
  margin-left: 4px;
}

.modern-card {
  border-radius: 12px;
  border: none;
  box-shadow: 0 4px 16px rgba(0,0,0,0.04) !important;
  height: 100%;
}
.modern-card :deep(.el-card__header) {
  border-bottom: 1px solid #f0f2f5;
  padding: 16px 20px;
}
.card-header {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.comment-card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.comment-toggle :deep(.el-radio-button__inner) {
  padding: 6px 16px;
}

.sentiment-chart-wrapper {
  height: 400px;
  width: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
}
.sentiment-chart {
  height: 100%;
  width: 100%;
}

.typical-comments-content {
  height: 400px;
  display: flex;
  flex-direction: column;
}
.single-column {
  padding: 0;
}
.comments-scroll.full-width {
  width: 100%;
  height: 100%;
  padding: 16px;
  overflow-y: auto;
}
.comments-scroll::-webkit-scrollbar {
  width: 5px;
}
.comments-scroll::-webkit-scrollbar-thumb {
  background: #e2e8f0;
  border-radius: 10px;
}

.modern-comment-card {
  display: flex;
  gap: 12px;
  padding: 16px;
  background: #fff;
  border-radius: 12px;
  margin-bottom: 12px;
  border: 1px solid #f1f5f9;
  transition: all 0.3s ease;
}
.modern-comment-card:hover {
  border-color: #e2e8f0;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  transform: translateX(4px);
}

.comment-icon {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  font-size: 18px;
}
.comment-icon.positive {
  background: #f0f9eb;
  color: #67c23a;
}
.comment-icon.negative {
  background: #fef0f0;
  color: #f56c6c;
}

.comment-main {
  flex: 1;
}
.comment-body {
  font-size: 14px;
  color: #334155;
  line-height: 1.6;
  margin-bottom: 8px;
}
.comment-footer {
  display: flex;
  justify-content: flex-end;
}
.sentiment-score {
  font-size: 12px;
  color: #94a3b8;
  background: #f8fafc;
  padding: 2px 8px;
  border-radius: 4px;
}

/* === 原有样式保留 === */
.analysis-view {
  height: 100%;
  padding-top: 64px;
}

.el-container {
  height: 100%;
}

/* 顶部标题样式 */










.footer {
  background-color: #f5f7fa;
  color: #606266;
  text-align: center;
  line-height: 60px;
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

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.analysis-tools {
  margin: 20px 0;
  display: flex;
  justify-content: flex-end;
}

.analysis-content {
  margin-top: 20px;
  min-height: 600px;
}

.chart-container {
  width: 100%;
  margin-top: 20px;
}

.chart-box {
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  padding: 20px;
  margin-bottom: 20px;
}

.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.chart-tools {
  display: flex;
  align-items: center;
}

.chart-tools .el-button {
  font-size: 14px;
  padding: 8px 16px;
}

.chart-title {
  margin-bottom: 15px;
  font-weight: bold;
  color: #333;
  font-size: 18px;
}

.chart {
  height: 350px;
  width: 100%;
}

.stats-panel {
  display: flex;
  justify-content: space-around;
  margin-bottom: 30px;
  padding: 20px;
  background-color: #f4f9ff;
  border-radius: 8px;
}

.stat-item {
  text-align: center;
  padding: 0 15px;
}

.stat-label {
  display: block;
  font-size: 14px;
  color: #909399;
  margin-bottom: 8px;
}

.stat-value {
  display: block;
  font-size: 28px;
  font-weight: bold;
  color: #409eff;
}

.stat-value.filtered {
  color: #F56C6C;
  font-size: 28px;
  font-weight: bold;
}

.filter-stats {
  margin-top: 20px;
  padding: 10px;
  background-color: #f4f9ff;
  border-radius: 8px;
}

.filter-stats-content {
  width: 100%;
}

.filter-stats .stats-panel {
  display: flex;
  justify-content: space-around;
  margin-bottom: 0;
  padding: 15px 10px;
  background-color: #f4f9ff;
  border-radius: 8px;
}

.filter-stats .stat-item {
  text-align: center;
  padding: 0 15px;
}

.filter-stats .stat-label {
  display: block;
  font-size: 14px;
  color: #909399;
  margin-bottom: 8px;
}

.filter-stats .stat-value {
  display: block;
  font-size: 28px;
  font-weight: bold;
  color: #409eff;
}

.stat-value.highlight {
  color: #3399ff;
  font-family: 'Arial', sans-serif;
}

.wordcloud-container {
  margin-top: 20px;
  padding: 20px;
  background-color: #f4f9ff;
  border-radius: 8px;
  min-height: 300px;
}

.wordcloud-content {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
}

.wordcloud-image {
  flex: 1;
  min-width: 300px;
  text-align: center;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 350px;
}

.wordcloud-image img {
  max-width: 100%;
  max-height: 350px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.wordcloud-stats {
  flex: 0 0 200px;
  padding: 15px;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.wordcloud-stats h4 {
  margin-top: 0;
  margin-bottom: 15px;
  font-size: 16px;
  color: #333;
  text-align: center;
}

.wordcloud-words {
  list-style: none;
  padding: 0;
  margin: 0;
}

.wordcloud-word-item {
  display: flex;
  justify-content: space-between;
  padding: 6px 0;
  border-bottom: 1px dashed #eee;
}

.wordcloud-word-item .word {
  font-weight: bold;
  color: #409eff;
}

.wordcloud-word-item .count {
  color: #909399;
}

.sentiment-analysis-content {
  margin-top: 20px;
  padding: 20px;
  background-color: #f4f9ff;
  border-radius: 8px;
}

.sentiment-chart-container {
  margin-top: 20px;
  padding: 20px;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.sentiment-chart {
  height: 400px;
  width: 100%;
  margin: 15px auto 0;
  display: flex;
  justify-content: center;
  align-items: center;
  min-width: 600px;
}

.typical-comments-container {
  margin-top: 20px;
  padding: 20px;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.chart-header h4 {
  margin: 0;
  font-size: 16px;
  color: #333;
  font-weight: 600;
}

.typical-comments-content {
  display: flex;
  gap: 20px;
  margin-top: 15px;
}

.typical-comments-column {
  flex: 1;
  padding: 15px;
  background-color: #f9f9f9;
  border-radius: 8px;
}

.typical-comments-column.positive {
  background-color: #f0f9eb;
}

.typical-comments-column.negative {
  background-color: #fef0f0;
}

.typical-comments-column h5 {
  margin-top: 0;
  margin-bottom: 15px;
  font-size: 16px;
  color: #333;
  text-align: center;
  padding-bottom: 8px;
  border-bottom: 1px solid #eee;
}

.comment-card {
  margin-bottom: 15px;
  border-radius: 8px;
  overflow: hidden;
  transition: all 0.3s ease;
}

.comment-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.comment-content {
  margin-bottom: 10px;
  font-size: 14px;
  color: #333;
  line-height: 1.6;
}

.comment-meta {
  display: flex;
  justify-content: flex-end;
  padding-top: 8px;
  border-top: 1px dashed #eee;
}

.comment-score {
  font-size: 13px;
  color: #909399;
  font-weight: 500;
}

/* 情感标签颜色 */
.stat-value.positive {
  color: #67C23A;
}

.stat-value.neutral-positive {
  color: #85CE61;
}

.stat-value.neutral {
  color: #909399;
}

.stat-value.neutral-negative {
  color: #F89898;
}

.stat-value.negative {
  color: #F56C6C;
}

/* Tab导航栏样式 */
.analysis-tabs {
  margin-top: 20px;
}

.analysis-tabs .el-tabs__header {
  margin-bottom: 20px;
}

.analysis-tabs .el-tabs__nav-wrap {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  padding: 8px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.analysis-tabs .el-tabs__nav {
  border: none;
}

.analysis-tabs .el-tabs__item {
  color: rgba(255, 255, 255, 0.8);
  border: none;
  padding: 12px 24px;
  margin: 0 4px;
  border-radius: 8px;
  transition: all 0.3s ease;
  font-weight: 500;
}

.analysis-tabs .el-tabs__item:hover {
  color: #ffffff;
  background: rgba(255, 255, 255, 0.2);
}

.analysis-tabs .el-tabs__item.is-active {
  color: #667eea;
  background: #ffffff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.analysis-tabs .el-tabs__active-bar {
  display: none;
}

.analysis-tabs .el-tabs__content {
  padding-top: 0;
}
</style>
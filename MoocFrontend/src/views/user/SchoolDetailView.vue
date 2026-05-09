<template>
  <div class="school-detail">

    <el-container>
      <el-main>
        <div class="container" v-loading="loading">
          <!-- 面包屑导航 -->
          <div class="breadcrumb">
            <router-link to="/user" class="breadcrumb-item">首页</router-link>
            <span class="breadcrumb-separator">></span>
            <router-link to="/user/schools" class="breadcrumb-item">高校排名</router-link>
            <span class="breadcrumb-separator">></span>
            <span class="breadcrumb-current">学校详情</span>
          </div>
          <div v-if="school" class="school-content">
            <!-- 左右分栏布局 -->
            <el-row :gutter="20">
              <!-- 左侧：学校基本信息 (1/3) -->
              <el-col :xs="24" :sm="24" :md="24" :lg="8" :xl="8">
                <div class="left-panel">
                  <!-- 固定的学校基本信息卡片 -->
                  <div class="school-basic-card fixed-header">
                    <div class="school-logo-section">
                      <img 
                        :src="getLogoUrl(school.logoImages)" 
                        :alt="school.schoolCn"
                        class="school-logo"
                        @error="handleImageError"
                      />
                    </div>
                    
                    <div class="school-info">
                      <h1 class="school-name">
                        <a v-if="school.officialWebsite" :href="school.officialWebsite" target="_blank" class="school-name-link">
                          {{ school.schoolCn }}
                        </a>
                        <span v-else>{{ school.schoolCn }}</span>
                      </h1>
                      <p class="school-name-en" v-if="school.schoolEn">{{ school.schoolEn }}</p>
                      
                      <!-- 学校标签 -->
                      <div class="school-tags-header" v-if="school.tags">
                        <el-tag 
                          v-for="(tag, index) in getSchoolTags(school.tags)" 
                          :key="tag"
                          :type="getTagType(index)"
                          effect="light"
                          class="tag-item-header"
                        >
                          {{ tag }}
                        </el-tag>
                      </div>
                    </div>
                    
                    <!-- 分隔线 -->
                    <div class="divider-line"></div>
                  </div>
                  
                  <!-- 可滚动的详细信息区域 -->
                  <div class="scrollable-content">
                  
                  <!-- 详细信息 -->
                  <div class="school-detail-card connected-card">
                    <h3><el-icon style="color: #409eff;"><Document /></el-icon>基本信息</h3>
                    <div class="detail-list">
                      <div class="detail-item">
                        <span class="label"><el-icon><School /></el-icon>学校类型:</span>
                        <span class="value">{{ school.schoolType }}</span>
                      </div>
                      <div class="detail-item">
                        <span class="label"><el-icon><Location /></el-icon>所在城市:</span>
                        <span class="value">{{ school.schoolCity }}</span>
                      </div>
                      <div class="detail-item" v-if="school.schoolProvince">
                        <span class="label">所在省份:</span>
                        <span class="value">{{ school.schoolProvince }}</span>
                      </div>
                    </div>
                    
                    
                    <!-- 学校简介 -->
                    <div class="school-intro" v-if="school.schoolIntro">
                      <h4>学校简介</h4>
                      <p class="intro-text">{{ school.schoolIntro }}</p>
                    </div>
                    
                    <!-- 学校详情信息 -->
                    <div class="school-details" v-if="school">
                      <h4><el-icon style="color: #409eff;"><InfoFilled /></el-icon>学校详情</h4>
                      <div class="detail-list">
                        <div class="detail-item" v-if="school.officialWebsite">
                          <span class="label"><el-icon><Link /></el-icon>官方网站:</span>
                          <span class="value">
                            <a :href="school.officialWebsite" target="_blank" class="website-link-black">
                              {{ school.officialWebsite }}
                            </a>
                          </span>
                        </div>
                        <div class="detail-item" v-if="school.schoolPhoneNumber">
                          <span class="label"><el-icon><Phone /></el-icon>联系电话:</span>
                          <span class="value">{{ school.schoolPhoneNumber }}</span>
                        </div>
                        <div class="detail-item" v-if="school.schoolEmail">
                          <span class="label"><el-icon><Message /></el-icon>邮箱地址:</span>
                          <span class="value">{{ school.schoolEmail }}</span>
                        </div>
                      </div>
                      
                      <!-- 学校详细介绍 -->
                      <div class="school-description" v-if="school.details">
                        <h4><el-icon style="color: #409eff;"><School /></el-icon>学校介绍</h4>
                        <div class="description-content">
                          {{ school.details }}
                        </div>
                      </div>
                    </div>
                  </div>
                  </div> <!-- 结束可滚动内容区域 -->
                </div>
              </el-col>
              
              <!-- 右侧数据展示区域 (2/3) -->
               <el-col :xs="24" :sm="24" :md="24" :lg="16" :xl="16">
                 <div class="right-panel">
                   <!-- Tab导航栏 -->
                   <div class="tab-navigation">
                     <el-tabs v-model="activeTab" class="school-tabs" @tab-click="handleTabClick">
                       <el-tab-pane label="高校信息" name="schoolInfo">
                         <!-- 高校信息内容 -->
                         <div class="tab-content">
                           <!-- 大学排名 -->
                   <div class="data-card" v-if="school">
                     <h3><el-icon><TrendCharts /></el-icon>大学排名</h3>
                     <div class="university-ranking">
                       <!-- 左侧：今年排名 -->
                       <div class="current-ranking">
                         <div class="current-rank-number">
                           {{ getCurrentYearRank() }}
                         </div>
                         <div class="ranking-hint">中国大学排名</div>
                       </div>
                       
                       <!-- 右侧：排名趋势线 -->
                       <div class="ranking-trend" v-if="schoolRanks && schoolRanks.length > 0">
                         <div class="trend-container">
                           <svg class="trend-svg" viewBox="0 0 400 120">
                             <!-- 趋势线 -->
                             <polyline 
                               :points="getTrendPoints()"
                               fill="none"
                               stroke="#409eff"
                               stroke-width="2"
                               stroke-linecap="round"
                             />
                             <!-- 数据点和标签 -->
                             <g v-for="(rank, index) in schoolRanks" :key="'point-' + rank.year">
                               <circle 
                                 :cx="getPointX(index)"
                                 :cy="getPointY(rank.ranking)"
                                 r="4"
                                 fill="#409eff"
                               />
                               <!-- 年份标签 -->
                               <text 
                                 :x="getPointX(index)"
                                 y="100"
                                 text-anchor="middle"
                                 font-size="12"
                                 fill="#666"
                               >
                                 {{ rank.year }}
                               </text>
                               <!-- 排名标签 -->
                               <text 
                                 :x="getPointX(index)"
                                 :y="getPointY(rank.ranking) - 10"
                                 text-anchor="middle"
                                 font-size="11"
                                 fill="#409eff"
                                 font-weight="600"
                               >
                                 {{ rank.ranking }}
                               </text>
                             </g>
                           </svg>
                         </div>
                       </div>
                       
                       <!-- 无数据提示 -->
                       <div class="no-trend-data" v-else>
                         <span>暂无排名趋势数据</span>
                       </div>
                     </div>
                   </div>
                           <!-- 学生满意度信息 -->
                   <div class="data-card" v-if="satisfactionItems && satisfactionItems.length > 0">
                     <h3><el-icon><Star /></el-icon>学生满意度</h3>
                     
                     <!-- 满意度表格 -->
                     <div class="satisfaction-table-container">
                       <el-table 
                         :data="getTop5SatisfactionItems()" 
                         style="width: 100%"
                         :header-cell-style="{ background: '#f5f7fa', color: '#606266', fontWeight: '600' }"
                         :row-style="{ height: '50px' }"
                         stripe
                       >
                         <el-table-column 
                           prop="itemName" 
                           label="满意度前5项" 
                           show-overflow-tooltip
                         />
                         <el-table-column 
                           prop="satisfactionRate" 
                           label="满意及以上比例" 
                           align="center"
                         >
                           <template #default="scope">
                             <span class="satisfaction-rate">{{ scope.row.satisfactionRate }}</span>
                           </template>
                         </el-table-column>
                         <el-table-column 
                           prop="rankRange" 
                           label="全国高校排名区间" 
                           align="center"
                         >
                           <template #default="scope">
                             <span class="rank-range">{{ scope.row.rankRange }}</span>
                           </template>
                         </el-table-column>
                       </el-table>
                     </div>
                   </div>

                   <!-- 院校满意度评分 -->
                   <div class="data-card">
                     <h3><el-icon><DataAnalysis /></el-icon>院校满意度评分</h3>
                     <div class="school-ratings-grid">
                       <div class="rating-item-grid" v-if="school.teacherInputScore">
                         <span class="rating-label">教师投入</span>
                         <el-progress 
                           :percentage="school.teacherInputScore * 20" 
                           :stroke-width="8"
                           color="#409EFF"
                           :show-text="false"
                         />
                         <span class="rating-score">{{ school.teacherInputScore.toFixed(1) }}</span>
                       </div>
                       <div class="rating-item-grid" v-if="school.studyAtmosphereScore">
                         <span class="rating-label">学习风气</span>
                         <el-progress 
                           :percentage="school.studyAtmosphereScore * 20" 
                           :stroke-width="8"
                           color="#409EFF"
                           :show-text="false"
                         />
                         <span class="rating-score">{{ school.studyAtmosphereScore.toFixed(1) }}</span>
                       </div>
                       <div class="rating-item-grid" v-if="school.facilitiesScore">
                         <span class="rating-label">硬件设施</span>
                         <el-progress 
                           :percentage="school.facilitiesScore * 20" 
                           :stroke-width="8"
                           color="#409EFF"
                           :show-text="false"
                         />
                         <span class="rating-score">{{ school.facilitiesScore.toFixed(1) }}</span>
                       </div>
                       <div class="rating-item-grid" v-if="school.scholarshipScore">
                         <span class="rating-label">奖助学金</span>
                         <el-progress 
                           :percentage="school.scholarshipScore * 20" 
                           :stroke-width="8"
                           color="#409EFF"
                           :show-text="false"
                         />
                         <span class="rating-score">{{ school.scholarshipScore.toFixed(1) }}</span>
                       </div>
                       <div class="rating-item-grid" v-if="school.campusLifeScore">
                         <span class="rating-label">校园生活</span>
                         <el-progress 
                           :percentage="school.campusLifeScore * 20" 
                           :stroke-width="8"
                           color="#409EFF"
                           :show-text="false"
                         />
                         <span class="rating-score">{{ school.campusLifeScore.toFixed(1) }}</span>
                       </div>
                       <div class="rating-item-grid" v-if="school.employmentScore">
                         <span class="rating-label">就业发展</span>
                         <el-progress 
                           :percentage="school.employmentScore * 20" 
                           :stroke-width="8"
                           color="#409EFF"
                           :show-text="false"
                         />
                         <span class="rating-score">{{ school.employmentScore.toFixed(1) }}</span>
                       </div>
                     </div>
                   </div>



                   <!-- 优势学科展示 -->
                   <div class="data-card" v-if="subjectRanks && subjectRanks.length > 0">
                     <h3><el-icon><School /></el-icon>优势学科</h3>
                     <div class="subject-table-container">
                       <el-table 
                         :data="subjectRanks" 
                         style="width: 100%"
                         :header-cell-style="{ background: '#f5f7fa', color: '#606266' }"
                       >
                         <el-table-column prop="subjectName" label="学科名称" min-width="224">
                           <template #default="scope">
                             <span class="subject-name">{{ scope.row.subjectName }}</span>
                           </template>
                         </el-table-column>
                         <el-table-column prop="subjectLevel" label="排名层次" min-width="223" align="center">
                           <template #default="scope">
                             <span class="subject-level">
                               {{ scope.row.subjectLevel }}
                             </span>
                           </template>
                         </el-table-column>
                         <el-table-column prop="subjectRank" label="学科排名" min-width="223" align="center">
                           <template #default="scope">
                             <span class="subject-rank">
                               {{ scope.row.subjectRank ? scope.row.subjectRank : '-' }}
                             </span>
                           </template>
                         </el-table-column>
                       </el-table>
                     </div>
                   </div>
                           <!-- 专业排名信息 -->
                  <div class="data-card">
                    <h3><el-icon><Trophy /></el-icon>专业排名</h3>
                    
                    <!-- 专业排名表格 -->
                    <div class="major-table-container" v-if="majorRankings.length > 0">
                      <el-table 
                        :data="majorRankings" 
                        style="width: 100%"
                        :header-cell-style="{ background: '#f5f7fa', color: '#606266' }"
                        :default-sort="{prop: 'rankOrder', order: 'ascending'}"
                        max-height="400"
                      >
                        <el-table-column prop="majorName" label="专业名称" min-width="224">
                          <template #default="scope">
                            <span class="major-name">{{ scope.row.majorName }}</span>
                          </template>
                        </el-table-column>
                        <el-table-column prop="majorLevel" label="评级" align="center" min-width="223">
                          <template #default="scope">
                            <span class="major-level">{{ scope.row.majorLevel }}</span>
                          </template>
                        </el-table-column>
                        <el-table-column prop="majorRank" label="专业排名" sortable min-width="223" align="center">
                          <template #default="scope">
                            <span class="major-rank">
                              {{ scope.row.majorRank ? scope.row.majorRank : '-' }}
                            </span>
                          </template>
                        </el-table-column>
                      </el-table>
                    </div>
                    
                    <div v-else class="no-major-data">
                      <el-empty description="暂无专业排名数据" :image-size="100" />
                    </div>
                  </div>
                         </div>
                       </el-tab-pane>
                       
                       <el-tab-pane label="关联课程" name="courses">
                         <div class="tab-content">
                           <!-- 关联课程板块 -->
                           <div class="data-card">
                             <h3><el-icon><Reading /></el-icon>关联课程</h3>
                             
                             <!-- 课程卡片网格 -->
                             <div class="course-cards-container" v-if="relatedCourses.length > 0">
                               <div class="course-cards-grid">
                                 <div 
                                   v-for="course in relatedCourses" 
                                   :key="course.courseId" 
                                   class="course-card"
                                 >
                                   <!-- 课程封面图 -->
                                   <div class="course-card-image">
                                     <router-link :to="`/user/course/${course.courseId}`">
                                       <img 
                                         :src="getCourseImageUrl(course)" 
                                         :alt="course.courseName"
                                         class="course-image"
                                         @error="handleCourseImageError"
                                       />
                                     </router-link>
                                   </div>
                                   
                                   <div class="course-card-header">
                                     <router-link 
                                       :to="`/user/course/${course.courseId}`" 
                                       class="course-title-link"
                                     >
                                       <h4 class="course-title">{{ course.courseName }}</h4>
                                     </router-link>
                                   </div>
                                   
                                   <div class="course-card-body">
                                     <div class="course-info-item">
                                       <el-icon class="info-icon"><User /></el-icon>
                                       <span class="info-label">授课教师:</span>
                                       <span class="info-value">{{ course.teacher?.teacherName || '暂无' }}</span>
                                     </div>
                                     
                                     <div class="course-info-item">
                                       <el-icon class="info-icon"><School /></el-icon>
                                       <span class="info-label">开课学校:</span>
                                       <span class="info-value">{{ course.school?.schoolName || '暂无' }}</span>
                                     </div>
                                     
                                     <div class="course-info-item">
                                       <el-icon class="info-icon"><UserFilled /></el-icon>
                                       <span class="info-label">参与人数:</span>
                                       <span class="info-value">{{ formatEnrollmentCount(course.enrollmentCount) }}</span>
                                     </div>
                                   </div>
                                 </div>
                               </div>
                             </div>
                             
                             <div v-else-if="!coursesLoading" class="no-course-data">
                               <el-empty description="暂无关联课程数据" :image-size="100" />
                             </div>
                             
                             <div v-if="coursesLoading" class="course-loading">
                               <el-skeleton :rows="3" animated />
                             </div>
                           </div>
                         </div>
                       </el-tab-pane>
                     </el-tabs>
                   </div>
                </div>
              </el-col>
            </el-row>
          </div>
          
          <!-- 空状态 -->
          <div v-else-if="!loading" class="empty-state">
            <el-empty description="学校信息不存在" />
            <el-button type="primary" @click="goBack">返回列表</el-button>
          </div>
        </div>
      </el-main>
    </el-container>
  </div>
</template>

<script>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Location,
  School,
  MapLocation,
  Document,
  Trophy,
  DataAnalysis,
  TrendCharts,
  Star,
  Link,
  Phone,
  Message,
  InfoFilled,
  Reading,
  User,
  UserFilled,
  ChatDotRound
} from '@element-plus/icons-vue'
import axios from 'axios'
import { getImageUrl } from '@/utils/apiConfig'

export default {
  name: 'SchoolDetailView',
  components: {
    Location,
    School,
    MapLocation,
    Document,
    Trophy,
    DataAnalysis,
    TrendCharts,
    Star,
    Link,
    Phone,
    Message,
    InfoFilled,
    Reading,
    User,
    UserFilled,
    ChatDotRound
  },
  setup() {
    const router = useRouter()
    const route = useRoute()
    
    // 响应式数据
    const loading = ref(false)
    const school = ref(null)
    const majorRankings = ref([])
    const majorStats = ref(null)
    const majorLevelStats = ref(null)
    const majorCurrentPage = ref(1)
    const majorPageSize = ref(10)
    const majorTotal = ref(0)
    const activeTab = ref('schoolInfo')
    
    // 新增数据
    const schoolRanks = ref([])
    const satisfactionItems = ref([])
    const subjectRanks = ref([])
    const averageSatisfaction = ref(null)
    const relatedCourses = ref([])
    const coursesLoading = ref(false)
    
    // 获取学校详情
    const fetchSchoolDetail = async () => {
      const schoolId = route.params.id
      if (!schoolId) {
        ElMessage.error('学校ID不能为空')
        goBack()
        return
      }
      
      loading.value = true
      try {
        const response = await axios.get(`/api/school/${schoolId}`)
        if (response.data.code === 200) {
          school.value = response.data.data
          
          // 获取所有相关数据
          await Promise.all([
            fetchSchoolRanks(schoolId),
            fetchSatisfactionItems(schoolId),
            fetchSubjectRanks(schoolId),
            fetchAverageSatisfaction(schoolId),
            fetchMajorRankings(),
            fetchRelatedCourses()
          ])
        } else {
          ElMessage.error(response.data.message || '获取学校详情失败')
        }
      } catch (error) {
        console.error('获取学校详情失败:', error)
        ElMessage.error('获取学校详情失败')
      } finally {
        loading.value = false
      }
    }
    
    // 获取学校历年排名
    const fetchSchoolRanks = async (schoolId) => {
      try {
        const response = await axios.get(`/api/school/${schoolId}/ranks`)
        
        if (response.data.code === 200) {
          if (response.data.data && Array.isArray(response.data.data)) {
            schoolRanks.value = response.data.data.sort((a, b) => a.year - b.year)
          } else {
            schoolRanks.value = []
          }
        } else {
          schoolRanks.value = []
        }
      } catch (error) {
        console.error('获取学校排名失败:', error)
        schoolRanks.value = []
      }
    }
    
    // 获取学生满意度数据
    const fetchSatisfactionItems = async (schoolId) => {
      try {
        const response = await axios.get(`/api/satisfaction/school/${schoolId}`)
        if (response.data.code === 200) {
          satisfactionItems.value = response.data.data.sort((a, b) => a.itemOrder - b.itemOrder)
        }
      } catch (error) {
        console.error('获取满意度数据失败:', error)
      }
    }
    
    // 获取平均满意度
    const fetchAverageSatisfaction = async (schoolId) => {
      try {
        const response = await axios.get(`/api/satisfaction/school/${schoolId}/average`)
        if (response.data.code === 200) {
          averageSatisfaction.value = response.data.data
        }
      } catch (error) {
        console.error('获取平均满意度失败:', error)
      }
    }
    
    // 获取优势学科数据
    const fetchSubjectRanks = async (schoolId) => {
      try {
        const response = await axios.get(`/api/school/${schoolId}/subjects`)
        if (response.data.code === 200) {
          subjectRanks.value = response.data.data || []
        }
      } catch (error) {
        console.error('获取学科排名失败:', error)
      }
    }
    
    // 获取专业排名
    const fetchMajorRankings = async () => {
      const schoolId = route.params.id
      if (!schoolId) return
      
      try {
        const response = await axios.get(`/api/major-rank/school/${schoolId}/top?limit=100`)
        if (response.data.code === 200) {
          const data = response.data.data || []
          // 按rankOrder字段升序排序
          majorRankings.value = data.sort((a, b) => a.rankOrder - b.rankOrder)
        }
      } catch (error) {
        console.error('获取专业排名失败:', error)
      }
    }
    
    // 获取关联课程数据
    const fetchRelatedCourses = async () => {
      const schoolId = route.params.id
      if (!schoolId) return
      
      try {
        coursesLoading.value = true
        const response = await axios.get(`/api/school/${schoolId}/courses`)
        if (response.data.code === 200) {
          relatedCourses.value = response.data.data || []
        }
      } catch (error) {
        console.error('获取关联课程失败:', error)
        relatedCourses.value = []
      } finally {
        coursesLoading.value = false
      }
    }
    
    // 获取专业统计
    const fetchMajorStats = async () => {
      const schoolId = route.params.id
      if (!schoolId) return
      
      try {
        const response = await axios.get(`/api/major-rank/school/${schoolId}/aplus-count`)
        if (response.data.code === 200) {
          majorStats.value = response.data.data
        }
      } catch (error) {
        console.error('获取专业统计失败:', error)
      }
    }
    
    // 获取专业等级分布
    const fetchMajorLevelStats = async () => {
      const schoolId = route.params.id
      if (!schoolId) return
      
      try {
        const response = await axios.get(`/api/major-rank/school/${schoolId}/level-stats`)
        if (response.data.code === 200) {
          majorLevelStats.value = response.data.data
        }
      } catch (error) {
        console.error('获取专业等级分布失败:', error)
      }
    }
    
    // 专业分页处理
    const handleMajorPageChange = (page) => {
      majorCurrentPage.value = page
      fetchMajorRankings()
    }
    
    // 获取logo URL
    const getLogoUrl = getImageUrl
    
    // 处理图片加载错误
    const handleImageError = (event) => {
      // 隐藏图片，使用CSS占位符
      event.target.style.display = 'none'
    }
    
    // 解析学校标签
    const getSchoolTags = (tagsString) => {
      if (!tagsString) return []
      // 支持空格和逗号分隔的标签
      return tagsString.split(/[,\s]+/).map(tag => tag.trim()).filter(tag => tag)
    }
    
    // 获取标签类型（多彩背景）
    const getTagType = (index) => {
      const types = ['primary', 'success', 'info', 'warning', 'danger']
      return types[index % types.length]
    }
    
    // 获取等级标签类型
    const getLevelTagType = (level) => {
      switch (level) {
        case 'A+': return 'danger'
        case 'A': return 'warning'
        case 'A-': return 'info'
        case 'B+': return 'success'
        case 'B': return 'primary'
        case 'B-': return ''
        default: return ''
      }
    }
    
    // 返回上一页
    const goBack = () => {
      // 检查是否有保存的页码状态
      const savedPage = sessionStorage.getItem('schoolListCurrentPage')
      const savedPageSize = sessionStorage.getItem('schoolListPageSize')
      const savedSearchKeyword = sessionStorage.getItem('schoolListSearchKeyword')
      const savedSelectedType = sessionStorage.getItem('schoolListSelectedType')
      const savedSelectedCity = sessionStorage.getItem('schoolListSelectedCity')
      
      if (savedPage) {
        // 保存一个标记，表示是从详情页返回的，不要滚动到顶部
        sessionStorage.setItem('schoolListKeepPosition', 'true')
        
        // 如果有保存的状态，跳转到学校列表页面并传递参数
        router.push({
          name: 'school-list',
          query: {
            page: savedPage,
            pageSize: savedPageSize || '12',
            search: savedSearchKeyword || '',
            type: savedSelectedType || '',
            city: savedSelectedCity || ''
          }
        })
      } else {
        // 否则使用默认的返回行为
        router.go(-1)
      }
    }
    
    // 分享学校
    const shareSchool = () => {
      if (!school.value) return
      
      const shareText = `${school.value.schoolCn} - 全国排名 ${school.value.schoolRank || school.value.id}`
      const shareUrl = window.location.href
      
      if (navigator.share) {
        navigator.share({
          title: shareText,
          url: shareUrl
        })
      } else {
        // 复制到剪贴板
        navigator.clipboard.writeText(`${shareText} ${shareUrl}`).then(() => {
          ElMessage.success('分享链接已复制到剪贴板')
        })
      }
    }
    
    // 对比学校
    const compareSchool = () => {
      ElMessage.info('对比功能开发中...')
    }
    
    // 收藏学校
    const favoriteSchool = () => {
      ElMessage.info('收藏功能开发中...')
    }
    
    // 注意：getTrendLinePoints函数已删除，使用getTrendPoints函数代替
    
    // 获取当前年份排名
    const getCurrentYearRank = () => {
      if (!schoolRanks.value || schoolRanks.value.length === 0) {
        return school.value?.schoolRank || school.value?.id || 'N/A'
      }
      // 获取最新年份的排名
      const latestRank = schoolRanks.value[schoolRanks.value.length - 1]
      return latestRank.ranking
    }
    
    // 将排名转换为数字，处理'500+'等特殊情况
    const parseRanking = (ranking) => {
      if (typeof ranking === 'number') return ranking
      if (typeof ranking === 'string') {
        // 处理'500+'这样的情况，取数字部分
        const match = ranking.match(/^(\d+)/)
        if (match) {
          return parseInt(match[1])
        }
        // 如果无法解析，返回一个较大的数值
        return 999
      }
      return 999
    }
    
    // 获取最小排名值
    const getMinRank = () => {
      if (!schoolRanks.value || schoolRanks.value.length === 0) return 0
      const numericRanks = schoolRanks.value.map(rank => parseRanking(rank.ranking))
      return Math.min(...numericRanks)
    }
    
    // 获取最大排名值
    const getMaxRank = () => {
      if (!schoolRanks.value || schoolRanks.value.length === 0) return 100
      const numericRanks = schoolRanks.value.map(rank => parseRanking(rank.ranking))
      return Math.max(...numericRanks)
    }
    
    // 获取趋势线坐标点
    const getTrendPoints = () => {
      if (!schoolRanks.value || schoolRanks.value.length === 0) return ''
      
      const points = schoolRanks.value.map((rank, index) => {
        const x = getPointX(index)
        const y = getPointY(rank.ranking)
        return `${x},${y}`
      })
      
      return points.join(' ')
    }
    
    // 获取数据点X坐标
    const getPointX = (index) => {
      if (!schoolRanks.value || schoolRanks.value.length <= 1) return 200
      return 50 + (index * 300 / (schoolRanks.value.length - 1))
    }
    
    // 获取数据点Y坐标
    const getPointY = (ranking) => {
      if (!schoolRanks.value || schoolRanks.value.length === 0) return 60
      
      const minRank = getMinRank()
      const maxRank = getMaxRank()
      const rankRange = maxRank - minRank
      const numericRank = parseRanking(ranking)
      
      // 当所有排名相同时，将所有点放在中间位置
      if (rankRange === 0) return 40
      
      // 在SVG中，Y=0在顶部，Y值越大越往下
      // 排名越小（越好）应该在上方（Y值越小）
      // 最小排名 -> Y=20（上方），最大排名 -> Y=60（下方）
      return 20 + ((numericRank - minRank) / rankRange) * 40
    }
    

    
    // 获取满意度前5项
    const getTop5SatisfactionItems = () => {
      if (!satisfactionItems.value || satisfactionItems.value.length === 0) return []
      return satisfactionItems.value.slice(0, 5)
    }
    
    // 获取排名标签类型
    const getRankTagType = (rankRange) => {
      if (!rankRange) return ''
      const range = rankRange.toLowerCase()
      if (range.includes('前10%') || range.includes('top 10')) return 'danger'
      if (range.includes('前20%') || range.includes('top 20')) return 'warning'
      if (range.includes('前30%') || range.includes('top 30')) return 'success'
      if (range.includes('前50%') || range.includes('top 50')) return 'info'
      return ''
    }
    
    // 处理课程图片加载错误
    const handleCourseImageError = (event) => {
      // 隐藏图片并显示默认背景
      event.target.style.display = 'none'
      event.target.parentElement.classList.add('image-error')
      event.target.onerror = null // 防止无限循环
    }
    
    // 格式化参与人数
    const formatEnrollmentCount = (count) => {
      if (!count || count === 0) return '0人'
      if (count >= 10000) {
        return (count / 10000).toFixed(1) + '万人'
      }
      return count + '人'
    }

    // 获取课程图片URL
    const getCourseImageUrl = (course) => {
      if (course.imageUrl) {
        return `/api/images/course/${course.courseId}?t=${new Date().getTime()}`
      }
      return `/api/images/course/${course.courseId}?t=${new Date().getTime()}`
    }
    
    // 组件挂载时获取数据
    onMounted(() => {
      fetchSchoolDetail()
      fetchMajorRankings()
      fetchMajorStats()
      fetchMajorLevelStats()
    })
    
    return {
      loading,
      school,
      majorRankings,
      majorStats,
      majorLevelStats,
      majorCurrentPage,
      majorPageSize,
      majorTotal,
      schoolRanks,
      satisfactionItems,
      subjectRanks,
      averageSatisfaction,
      relatedCourses,
      coursesLoading,
      activeTab,
      handleMajorPageChange,
      handleTabClick: (tab) => {
        activeTab.value = tab.name
      },
      getLogoUrl,
      handleImageError,
      handleCourseImageError,
      formatEnrollmentCount,
      getCourseImageUrl,
      getSchoolTags,
      getTagType,
      getLevelTagType,
      goBack,
      shareSchool,
      compareSchool,
      favoriteSchool,
      getCurrentYearRank,
      getMinRank,
      getMaxRank,
      getTrendPoints,
      getPointX,
      getPointY,
      getTop5SatisfactionItems,
      getRankTagType
    }
  }
}
</script>

<style scoped>
.school-detail {
  min-height: 100vh;
  background: #f5f7fa;
  padding-top: 64px;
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

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px;
  width: 100%;
  box-sizing: border-box;
}

.left-panel {
  position: sticky;
  top: 20px;
  height: calc(100vh - 120px);
  display: flex;
  flex-direction: column;
}

.fixed-header {
  flex-shrink: 0;
}

.scrollable-content {
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
  /* 隐藏滚动条 */
  scrollbar-width: none; /* Firefox */
  -ms-overflow-style: none; /* IE and Edge */
}

.scrollable-content::-webkit-scrollbar {
  display: none; /* Chrome, Safari and Opera */
 }

.school-basic-card {
  background: #ffffff;
  border-radius: 6px 6px 0 0;
  padding: 24px;
  margin-bottom: 0;
  text-align: center;
  border: 1px solid #e4e7ed;
  border-bottom: none;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
}

.school-basic-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px 0 rgba(0, 0, 0, 0.15);
  border-color: #409eff;
}

.school-logo-section {
  margin-bottom: 16px;
}

.school-logo {
  width: 100px;
  height: 100px;
  object-fit: contain;
  border-radius: 6px;
}

.school-info {
  text-align: center;
}

.school-name {
  font-size: 22px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 8px 0;
  line-height: 1.3;
}

.school-name-link {
  color: #303133;
  text-decoration: none;
  transition: color 0.3s ease;
}

.school-name-link:hover {
  color: #409eff;
  text-decoration: underline;
}

.school-name-en {
  font-size: 14px;
  color: #909399;
  margin: 0 0 16px 0;
  font-style: italic;
}

.rank-badge {
  display: inline-block;
  background: linear-gradient(135deg, #409eff, #67c23a);
  color: white;
  padding: 8px 16px;
  border-radius: 6px;
  font-size: 13px;
  font-weight: 600;
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.3);
}

.divider-line {
  height: 2px;
  background: linear-gradient(90deg, transparent, #d1d5db, transparent);
  margin: 20px 0 0 0;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.school-detail-card {
  background: #ffffff;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 16px;
  border: 1px solid #e4e7ed;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
}

.connected-card {
  border-radius: 0 0 6px 6px;
  border-top: none;
  margin-top: 0;
}

.website-link {
  color: #409eff;
  text-decoration: none;
  transition: color 0.3s ease;
}

.website-link:hover {
  color: #66b1ff;
  text-decoration: underline;
}

.school-detail-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px 0 rgba(0, 0, 0, 0.15);
  border-color: #409eff;
}

.school-detail-card h3 {
  display: flex;
  align-items: center;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 16px 0;
}

.school-detail-card h3 .el-icon {
  margin-right: 8px;
  color: #409eff;
}

.detail-list {
  margin-bottom: 20px;
}

.detail-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #f0f2f5;
}

.detail-item:last-child {
  border-bottom: none;
}

.detail-item .label {
  color: #606266;
  font-size: 14px;
  font-weight: 500;
  display: flex;
  align-items: center;
}

.detail-item .label .el-icon {
  margin-right: 6px;
  margin-top: 2px;
}

.detail-item .value {
  color: #303133;
  font-size: 14px;
  font-weight: 600;
}

.website-link-black {
  color: #303133;
  text-decoration: none;
  transition: color 0.3s ease;
}

.website-link-black:hover {
  color: #409eff;
  text-decoration: underline;
}

.school-tags h4 {
  font-size: 14px;
  color: #2c3e50;
  margin: 0 0 10px 0;
}

.school-tags .tag-item {
  margin: 0 5px 5px 0;
}

.tag-item-header {
  margin: 0 8px 8px 0;
}

.school-intro h4 {
  font-size: 14px;
  color: #2c3e50;
  margin: 15px 0 10px 0;
}

.intro-text {
  font-size: 13px;
  line-height: 1.6;
  color: #555;
  margin: 0;
}

.right-panel {
  padding-left: 10px;
  height: calc(100vh - 120px);
  overflow-y: auto;
  overflow-x: hidden;
  /* 隐藏滚动条 */
  scrollbar-width: none; /* Firefox */
  -ms-overflow-style: none; /* IE and Edge */
}

.right-panel::-webkit-scrollbar {
  display: none; /* Chrome, Safari and Opera */
}

.data-card {
  background: #ffffff;
  border-radius: 8px;
  padding: 24px;
  margin-bottom: 16px;
  border: 1px solid #e4e7ed;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
}

.data-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 25px 0 rgba(0, 0, 0, 0.15);
  border-color: #409eff;
}

.data-card h3 {
  display: flex;
  align-items: center;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 20px 0;
}

.data-card h3 .el-icon {
  margin-right: 8px;
  color: #409eff;
}

/* 大学排名样式 */
.university-ranking {
  display: flex;
  align-items: center;
  gap: 30px;
  padding: 20px;
  background: linear-gradient(135deg, #f0f9ff 0%, #e0f2fe 100%);
  border-radius: 16px;
  border: 1px solid #bae6fd;
  box-shadow: 0 4px 20px rgba(14, 165, 233, 0.1);
}

.current-ranking {
  display: flex;
  flex-direction: column;
  align-items: center;
  min-width: 120px;
}

.current-rank-number {
  font-size: 48px;
  font-weight: bold;
  color: #409eff;
  line-height: 1;
  margin-bottom: 8px;
  text-shadow: 0 2px 4px rgba(64, 158, 255, 0.2);
}

.ranking-hint {
  font-size: 14px;
  color: #606266;
  font-weight: 500;
  text-align: center;
}

.ranking-trend {
  flex: 1;
  min-height: 120px;
}

.trend-container {
  width: 100%;
  height: 120px;
  position: relative;
}

.trend-svg {
  width: 100%;
  height: 100%;
  overflow: visible;
}

.no-trend-data {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 120px;
  color: #909399;
  font-size: 14px;
  background: #f8f9fa;
  border-radius: 8px;
  border: 1px dashed #dcdfe6;
}



/* 满意度表格样式 */
.satisfaction-table-container {
  margin-top: 20px;
}

.satisfaction-rate {
  font-size: 14px;
  color: #303133;
}

.rank-range {
  font-size: 14px;
  color: #303133;
}

/* 院校满意度评分网格布局 */
.school-ratings-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  grid-template-rows: repeat(2, 1fr);
  gap: 20px;
  margin-top: 20px;
}

.rating-item-grid {
  display: flex;
  align-items: center;
  gap: 12px;
}

.rating-item-grid .rating-label {
  font-size: 14px;
  color: #666;
  font-weight: 500;
  min-width: 80px;
  text-align: left;
}

.rating-item-grid .el-progress {
  flex: 1;
}

.rating-item-grid .rating-score {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
  min-width: 40px;
  text-align: right;
}

/* 学科表格样式 */
.subject-table-container {
  margin-top: 20px;
}

.subject-table-container .subject-name {
  font-weight: 500;
  color: #303133;
}

.subject-table-container .subject-rank {
  font-weight: 500;
  color: #303133;
}

/* 专业表格样式 */
.major-table-container {
  margin-top: 20px;
}

.major-table-container .major-name {
  font-weight: 500;
  color: #303133;
}

.major-table-container .major-rank {
  font-size: 14px;
  color: #303133;
}

.major-level {
  font-size: 14px;
  color: #303133;
}

/* 排名趋势图样式 */
 .rank-trend {
   padding: 20px 0;
 }
 
 .trend-chart {
   position: relative;
   height: 120px;
   margin: 20px 0;
 }
 
 .trend-point {
   position: absolute;
   top: 20px;
   transform: translateX(-50%);
   text-align: center;
 }
 
 .rank-value {
   background: #409eff;
   color: white;
   padding: 6px 12px;
   border-radius: 6px;
   font-size: 12px;
   font-weight: 600;
   margin-bottom: 8px;
   box-shadow: 0 2px 8px rgba(64, 158, 255, 0.3);
 }
 
 .year-label {
   font-size: 12px;
   color: #606266;
   font-weight: 500;
 }
 
 .trend-line {
   position: absolute;
   top: 0;
   left: 0;
   width: 100%;
   height: 100%;
   z-index: 1;
 }
 
 /* 学生满意度样式 */
 .satisfaction-list {
   display: flex;
   flex-direction: column;
   gap: 12px;
 }
 
 .satisfaction-item {
   display: flex;
   justify-content: space-between;
   align-items: center;
   padding: 16px;
   background: #f8fafe;
   border-radius: 6px;
   border-left: 4px solid #409eff;
   transition: all 0.3s ease;
 }
 
 .satisfaction-item:hover {
   background: #ecf5ff;
   transform: translateY(-2px);
   box-shadow: 0 4px 12px rgba(64, 158, 255, 0.15);
 }
 
 .item-info {
   display: flex;
   flex-direction: column;
   gap: 4px;
 }
 
 .item-name {
   font-size: 14px;
   font-weight: 500;
   color: #303133;
 }
 
 .item-rank {
   font-size: 12px;
   color: #909399;
 }
 
 .satisfaction-rate {
   font-size: 14px;
   font-weight: bold;
   color: #303133;
 }
 
 /* 院校满意度评分样式 */
 .school-ratings {
   display: flex;
   flex-direction: column;
   gap: 16px;
 }
 
 .rating-item {
   display: flex;
   align-items: center;
   gap: 12px;
 }
 
 .rating-label {
   min-width: 80px;
   font-size: 14px;
   color: #303133;
   font-weight: 500;
 }
 
 .rating-item .el-progress {
   flex: 1;
 }
 
 .rating-score {
   min-width: 50px;
   font-size: 12px;
   color: #666;
   text-align: right;
 }
 
 
 
 /* 优势学科样式 */
 .advantage-subjects {
   max-height: 300px;
   overflow-y: auto;
 }
 
 .subject-item {
   display: flex;
   justify-content: space-between;
   align-items: center;
   padding: 10px 0;
   border-bottom: 1px solid #f0f0f0;
 }
 
 .subject-item:last-child {
   border-bottom: none;
 }
 
 .subject-info {
   display: flex;
   flex-direction: column;
   gap: 4px;
 }
 
 .subject-name {
   font-size: 14px;
   color: #303133;
   font-weight: 500;
 }
 
 .subject-level {
   font-size: 14px;
   color: #303133;
   font-weight: 500;
 }
 
 .subject-rank {
  font-size: 14px;
  color: #303133;
}

.major-stats {
  margin-bottom: 20px;
}

.stat-item {
  text-align: center;
  padding: 20px;
  background: #f8fafe;
  border-radius: 12px;
  border: 1px solid #e1f0fe;
  transition: all 0.3s ease;
}

.stat-item:hover {
  background: #ecf5ff;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.15);
}

.stat-number {
  font-size: 28px;
  font-weight: bold;
  color: #409eff;
  margin-bottom: 8px;
}

.stat-label {
  color: #606266;
  font-size: 14px;
  font-weight: 500;
}

.major-name {
  display: flex;
  align-items: center;
  gap: 8px;
}

.rank-text {
  font-weight: 600;
  color: #409eff;
}

.major-pagination {
  margin-top: 20px;
  text-align: center;
}

.no-major-data {
  text-align: center;
  padding: 40px 20px;
}



.level-stats {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.level-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 0;
}

.level-count {
  color: #666;
  font-size: 14px;
}

.action-buttons {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.empty-state {
  text-align: center;
  padding: 80px 20px;
}

/* 平均满意度样式 */
.average-satisfaction {
  margin-bottom: 20px;
  padding: 20px;
  background: linear-gradient(135deg, #f0f9ff 0%, #e0f2fe 100%);
  border-radius: 16px;
  border: 1px solid #bae6fd;
  box-shadow: 0 2px 8px rgba(14, 165, 233, 0.1);
}

.average-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.average-label {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.average-score {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: 1;
  max-width: 200px;
}

.score-value {
  font-size: 18px;
  font-weight: bold;
  color: #67C23A;
  min-width: 60px;
  text-align: right;
}

/* 学校详细介绍样式 */
.school-description {
  margin-top: 20px;
}

.description-content {
  line-height: 1.8;
  color: #606266;
  font-size: 14px;
  text-align: justify;
}

/* 响应式设计 */
@media (min-width: 1200px) {
  .container {
    max-width: 1200px;
  }
}

/* 防止表格在小屏幕上溢出 */
.advantage-subjects .el-table,
.major-table-container .el-table {
  overflow-x: auto;
}

/* 确保数据卡片在所有屏幕尺寸下都能正确显示 */
.data-card {
  min-width: 0;
  overflow: hidden;
}

@media (min-width: 992px) and (max-width: 1199px) {
  .container {
    max-width: 960px;
  }
  
  .left-panel {
    position: sticky;
    top: 20px;
  }
}

@media (min-width: 768px) and (max-width: 991px) {
  .container {
    max-width: 720px;
    padding: 20px;
  }
  
  .left-panel {
    position: static;
    margin-bottom: 20px;
  }
  
  .right-panel {
    padding-left: 0;
  }
}

@media (max-width: 767px) {
  .left-panel {
    position: static;
    margin-bottom: 20px;
  }
  
  .right-panel {
    padding-left: 0;
  }
  
  .school-logo {
    width: 80px;
    height: 80px;
  }
  
  .school-name {
    font-size: 20px;
  }
  
  .container {
    padding: 10px;
    max-width: 100%;
  }
  
  .data-card {
    padding: 20px;
  }
}

/* 关联课程卡片样式 */
.course-cards-container {
  margin-top: 20px;
}

.course-cards-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 20px;
  padding: 0;
}

.course-card {
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
  overflow: hidden;
  border: 1px solid #f0f0f0;
  display: flex;
  flex-direction: column;
}

.course-card:hover {
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
  transform: translateY(-2px);
}

/* 课程封面图样式 */
.course-card-image {
  width: 100%;
  height: 140px;
  overflow: hidden;
  position: relative;
}

.course-card-image.image-error {
  background: #f5f7fa;
  display: flex;
  align-items: center;
  justify-content: center;
}

.course-card-image.image-error::after {
  content: '课程封面';
  color: #909399;
  font-size: 14px;
}

.course-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.course-card-image:hover .course-image {
  transform: scale(1.05);
}

.course-card-header {
  padding: 8px 20px 0px 20px;
  border-bottom: 1px solid #f5f5f5;
  flex-shrink: 0;
}

.course-title-link {
  text-decoration: none;
  color: inherit;
}

.course-title {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  line-height: 1.4;
  transition: color 0.3s ease;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
  min-height: 44px;
}

.course-title-link:hover .course-title {
  color: #409eff;
}

.course-card-body {
  padding: 6px 20px 16px 20px;
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.course-info-item {
  display: flex;
  align-items: center;
  font-size: 14px;
  margin: 0;
}

.info-icon {
  margin-right: 8px;
  color: #909399;
  font-size: 16px;
}

.info-label {
  color: #606266;
  margin-right: 8px;
  min-width: 70px;
}

.info-value {
  color: #303133;
  font-weight: 500;
}





/* 响应式设计 */
@media (max-width: 768px) {
  .course-cards-grid {
    grid-template-columns: 1fr;
    gap: 15px;
  }
  
  .course-card {
    margin: 0;
  }
}

@media (min-width: 769px) and (max-width: 1024px) {
  .course-cards-grid {
    grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  }
}

.no-course-data {
  padding: 40px;
  text-align: center;
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.course-loading {
  padding: 20px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

/* Tab导航栏样式 */
.tab-navigation {
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  margin-bottom: 20px;
}

.school-tabs {
  padding: 0 20px;
}

.school-tabs .el-tabs__header {
  margin: 0;
  border-bottom: 1px solid #e4e7ed;
}

.school-tabs .el-tabs__nav-wrap::after {
  display: none;
}

.school-tabs .el-tabs__item {
  font-size: 16px;
  font-weight: 500;
  color: #606266;
  padding: 0 20px;
  height: 50px;
  line-height: 50px;
}

.school-tabs .el-tabs__item.is-active {
  color: #409eff;
  font-weight: 600;
}

.school-tabs .el-tabs__active-bar {
  background-color: #409eff;
  height: 3px;
}

.tab-content {
  padding: 0;
}

.tab-content .data-card {
  margin-bottom: 20px;
  border-radius: 0;
  box-shadow: none;
  border: none;
  background: transparent;
}

.tab-content .data-card:last-child {
  margin-bottom: 0;
}
</style>
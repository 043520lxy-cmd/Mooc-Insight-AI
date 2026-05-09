<template>
  <div class="school-list">

    <el-container>

      
      <el-main>
        <div class="container">
          <!-- 面包屑导航 -->
          <div class="breadcrumb">
            <router-link to="/user" class="breadcrumb-item">首页</router-link>
            <span class="breadcrumb-separator">></span>
            <span class="breadcrumb-current">高校排名</span>
          </div>
          
          <h2 class="page-title">高校排名</h2>
          <!-- 学校列表 -->
          <div class="school-list-container">
            <!-- 表头 -->
            <div class="table-header">
              <div class="header-row">
                <div class="header-cell rank-header">排名</div>
                <div class="header-cell school-header">学校名称</div>
                <div class="header-cell search-header">
                  <el-input
                    v-model="searchKeyword"
                    placeholder="搜索学校名称..."
                    prefix-icon="el-icon-search"
                    @input="handleSearch"
                    clearable
                    size="small"
                    style="width: 200px;"
                  />
                </div>
                <div class="header-cell type-header">
                  <el-select
                    v-model="selectedType"
                    placeholder="学校类型"
                    @change="handleFilter"
                    clearable
                    size="small"
                    style="width: 120px;"
                  >
                    <el-option label="全部" value="" />
                    <el-option
                      v-for="type in schoolTypes"
                      :key="type"
                      :label="type"
                      :value="type"
                    />
                  </el-select>
                </div>
                <div class="header-cell city-header">
                  <el-select
                    v-model="selectedCity"
                    placeholder="城市"
                    @change="handleFilter"
                    clearable
                    size="small"
                    style="width: 120px;"
                  >
                    <el-option label="全部" value="" />
                    <el-option
                      v-for="city in schoolCities"
                      :key="city"
                      :label="city"
                      :value="city"
                    />
                  </el-select>
                </div>
              </div>
            </div>
            
            <!-- 学校列表 -->
            <div class="school-list" v-loading="loading">
              <div 
                v-for="school in paginatedSchools" 
                :key="school.id" 
                class="school-item"
                @click="gotoSchoolDetail(school.id)"
              >
                <!-- 排名 -->
                <div class="rank-cell">
                  <div class="rank-number" :class="getRankClass(school.id)">
                    <span>
                      {{ school.id }}
                    </span>
                  </div>
                </div>
                
                <!-- 学校信息 -->
                <div class="school-cell">
                  <div class="school-logo">
                    <img 
                      :src="getLogoUrl(school.logoImages)" 
                      :alt="school.schoolCn"
                      @error="handleImageError"
                    />
                  </div>
                  <div class="school-info">
                    <div class="school-names">
                      <h3 class="school-name-cn" @click.stop="gotoSchoolDetail(school.id)">{{ school.schoolCn }}</h3>
                      <p class="school-name-en" v-if="school.schoolEn">{{ school.schoolEn }}</p>
                      <div class="school-tags" v-if="school.tags">
                        <span 
                          v-for="tag in getSchoolTags(school.tags)" 
                          :key="tag"
                          class="tag-item"
                        >
                          {{ tag }}
                        </span>
                      </div>
                    </div>
                  </div>
                </div>
                
                <!-- 搜索列占位 -->
                <div class="search-cell"></div>
                
                <!-- 类型 -->
                <div class="type-cell">
                  {{ school.schoolType }}
                </div>
                
                <!-- 城市 -->
                <div class="city-cell">
                  {{ school.schoolCity }}
                </div>
              </div>
            </div>
            
            <!-- 空状态 -->
            <div v-if="!loading && paginatedSchools.length === 0" class="empty-state">
              <el-empty description="暂无符合条件的学校" />
            </div>
            
            <!-- 分页 -->
            <div class="pagination-section">
              <el-pagination
                v-model:current-page="currentPage"
                v-model:page-size="pageSize"
                :page-sizes="[20, 40, 60, 100]"
                :total="filteredSchools.length"
                layout="total, sizes, prev, pager, next, jumper"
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

<script>
import { ref, reactive, onMounted, computed, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Location, School } from '@element-plus/icons-vue'
import axios from 'axios'
import { getImageUrl } from '@/utils/apiConfig'

export default {
  name: 'SchoolListView',
  components: {
    Location,
    School
  },
  setup() {
    const router = useRouter()
    
    // 响应式数据
    const loading = ref(false)
    const schools = ref([])
    const allSchools = ref([])
    const schoolTypes = ref([])
    const schoolCities = ref([])
    const totalSchools = ref(0)
    const filteredTotal = ref(0)
    
    // 搜索和筛选
    const searchKeyword = ref('')
    const selectedType = ref('')
    const selectedCity = ref('')
    
    // 分页
    const currentPage = ref(1)
    const pageSize = ref(20)
    
    // 防抖函数
    const debounce = (func, delay) => {
      let timeoutId
      return (...args) => {
        clearTimeout(timeoutId)
        timeoutId = setTimeout(() => func.apply(null, args), delay)
      }
    }
    
    // 获取学校统计信息
    const fetchSchoolStats = async () => {
      try {
        const response = await axios.get('/api/school/stats')
        if (response.data.code === 200) {
          const stats = response.data.data
          totalSchools.value = stats.totalSchools
          schoolTypes.value = stats.types || []
          schoolCities.value = stats.cities || []
        }
      } catch (error) {
        console.error('获取学校统计信息失败:', error)
      }
    }
    
    // 获取所有学校列表
     const fetchAllSchools = async () => {
       loading.value = true
       try {
         const response = await axios.get('/api/school/list')
         if (response.data.code === 200) {
           allSchools.value = response.data.data || []
         } else {
           ElMessage.error(response.data.message || '获取学校列表失败')
         }
       } catch (error) {
         console.error('获取学校列表失败:', error)
         ElMessage.error('获取学校列表失败')
       } finally {
         loading.value = false
       }
     }
    
    // 计算属性：过滤后的学校列表
    const filteredSchools = computed(() => {
      let filtered = allSchools.value

      // 搜索过滤
      if (searchKeyword.value) {
        const keyword = searchKeyword.value.toLowerCase()
        filtered = filtered.filter(school => 
          school.schoolCn.toLowerCase().includes(keyword) ||
          (school.schoolEn && school.schoolEn.toLowerCase().includes(keyword)) ||
          (school.tags && school.tags.toLowerCase().includes(keyword))
        )
      }

      // 类型过滤
      if (selectedType.value) {
        filtered = filtered.filter(school => school.schoolType === selectedType.value)
      }

      // 城市过滤
      if (selectedCity.value) {
        filtered = filtered.filter(school => school.schoolCity === selectedCity.value)
      }

      return filtered
    })

    // 计算属性：分页后的学校列表
    const paginatedSchools = computed(() => {
      const start = (currentPage.value - 1) * pageSize.value
      const end = start + pageSize.value
      return filteredSchools.value.slice(start, end)
    })

    // 搜索处理
    const handleSearch = debounce(() => {
      currentPage.value = 1
    }, 300)

    // 筛选处理
    const handleFilter = () => {
      currentPage.value = 1
    }
    
    // 重置筛选
    const resetFilters = () => {
      searchKeyword.value = ''
      selectedType.value = ''
      selectedCity.value = ''
      currentPage.value = 1
    }
    
    // 分页处理
    const handleSizeChange = (size) => {
      pageSize.value = size
      currentPage.value = 1
    }
    
    const handleCurrentChange = (page) => {
      currentPage.value = page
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
      return tagsString.split(',').map(tag => tag.trim()).filter(tag => tag)
    }
    
    // 获取第一个标签
    const getFirstTag = (tagsString) => {
      if (!tagsString) return ''
      const tags = tagsString.split(',').map(tag => tag.trim()).filter(tag => tag)
      return tags.length > 0 ? tags[0] : ''
    }
    
    // 跳转到学校详情
    const gotoSchoolDetail = (schoolId) => {
      // 保存当前状态到sessionStorage
      sessionStorage.setItem('schoolListCurrentPage', currentPage.value.toString())
      sessionStorage.setItem('schoolListPageSize', pageSize.value.toString())
      sessionStorage.setItem('schoolListSearchKeyword', searchKeyword.value)
      sessionStorage.setItem('schoolListSelectedType', selectedType.value)
      sessionStorage.setItem('schoolListSelectedCity', selectedCity.value)
      
      router.push({ name: 'school-detail', params: { id: schoolId } })
    }
    
    // 获取排名样式类
    const getRankClass = (rank) => {
      const rankNum = parseInt(rank)
      if (rankNum === 1) return 'rank-gold'
      if (rankNum === 2) return 'rank-silver'
      if (rankNum === 3) return 'rank-bronze'
      return ''
    }
    
    // 组件挂载时获取数据
    onMounted(() => {
      // 恢复保存的状态
      const savedPage = sessionStorage.getItem('schoolListCurrentPage')
      const savedPageSize = sessionStorage.getItem('schoolListPageSize')
      const savedSearchKeyword = sessionStorage.getItem('schoolListSearchKeyword')
      const savedSelectedType = sessionStorage.getItem('schoolListSelectedType')
      const savedSelectedCity = sessionStorage.getItem('schoolListSelectedCity')
      const keepPosition = sessionStorage.getItem('schoolListKeepPosition')
      
      if (savedPage) {
        currentPage.value = parseInt(savedPage)
      }
      if (savedPageSize) {
        pageSize.value = parseInt(savedPageSize)
      }
      if (savedSearchKeyword) {
        searchKeyword.value = savedSearchKeyword
      }
      if (savedSelectedType) {
        selectedType.value = savedSelectedType
      }
      if (savedSelectedCity) {
        selectedCity.value = savedSelectedCity
      }
      
      // 如果是从详情页返回的，清除标记但不滚动到顶部
      if (keepPosition) {
        sessionStorage.removeItem('schoolListKeepPosition')
      } else {
        // 正常情况下滚动到顶部
        window.scrollTo(0, 0)
      }
      
      fetchSchoolStats()
      fetchAllSchools()
    })
    
    return {
      loading,
      schools,
      filteredSchools,
      paginatedSchools,
      schoolTypes,
      schoolCities,
      totalSchools,
      filteredTotal,
      searchKeyword,
      selectedType,
      selectedCity,
      currentPage,
      pageSize,
      handleSearch,
      handleFilter,
      resetFilters,
      handleSizeChange,
      handleCurrentChange,
      getLogoUrl,
      handleImageError,
      getSchoolTags,
      getFirstTag,
      gotoSchoolDetail,
      getRankClass
    }
  }
}
</script>

<style scoped>
.school-list {
  height: 100%;
  padding-top: 64px;
}

/* 导航栏样式 */






















/* 面包屑导航样式 */
.breadcrumb {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
  margin-top: 60px;
  padding: 12px 0;
  font-size: 14px;
  background: rgba(255, 255, 255, 0.95);
  position: relative;
  z-index: 999;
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
  padding: 20px 20px 20px 20px;
}

.page-title {
  margin-top: 10px;
  margin-bottom: 20px;
  border-left: 4px solid #409eff;
  padding-left: 10px;
}

.school-list-container {
  background: rgba(255, 255, 255, 0.98);
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  overflow: hidden;
}

.table-header {
  background: #f8f9fa;
}

.header-row {
  display: flex;
  align-items: center;
  padding: 16px 20px;
  font-weight: 600;
  color: #495057;
}

.header-cell {
  display: flex;
  align-items: center;
  justify-content: center;
}

.rank-header {
  width: 80px;
  justify-content: flex-start;
  padding-left: 7px;
}

.school-header {
  flex: 1;
  justify-content: flex-start;
  margin-left: 20px;
}

.search-header {
  width: 200px;
  justify-content: center;
}

.type-header {
  width: 150px;
}

.city-header {
  width: 120px;
}

.school-list {
  background: transparent;
  margin: 0;
  padding: 0;
}

.school-item {
  display: flex;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  transition: all 0.3s ease;
  min-height: 80px;
}

.school-item:last-child {
  border-bottom: none;
}

.school-item:hover {
  background-color: #f8f9fa;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.rank-cell {
  width: 80px;
  display: flex;
  justify-content: flex-start;
  align-items: center;
  padding-left: 10px;
}

.school-cell {
  flex: 1;
  display: flex;
  align-items: center;
  margin-left: 20px;
}

.search-cell {
  width: 200px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.school-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-top: 4px;
}

.tag-item {
  font-size: 12px;
  color: #666;
  background: transparent;
  border: none;
  padding: 0;
  margin: 0;
}

.tag-item:not(:last-child)::after {
  content: '、';
  margin-left: 2px;
}

.type-cell {
  width: 150px;
  text-align: center;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  color: #495057;
}

.city-cell {
  width: 120px;
  text-align: center;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  color: #495057;
}

.rank-number {
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  text-align: center;
  font-size: 10px;
  font-weight: 600;
  color: #666;
  background: #f5f5f5;
  border-radius: 3px;
  margin-right: 20px;
  flex-shrink: 0;
}

.rank-number.rank-gold {
  background: linear-gradient(135deg, #ffd700, #ffed4e);
  color: #8b6914;
  font-weight: 700;
  box-shadow: 0 2px 8px rgba(255, 215, 0, 0.3);
}

.rank-number.rank-silver {
  background: linear-gradient(135deg, #c0c0c0, #e8e8e8);
  color: #666;
  font-weight: 700;
  box-shadow: 0 2px 8px rgba(192, 192, 192, 0.3);
}

.rank-number.rank-bronze {
  background: linear-gradient(135deg, #cd7f32, #daa520);
  color: #5d4e37;
  font-weight: 700;
  box-shadow: 0 2px 8px rgba(205, 127, 50, 0.3);
}

.school-logo {
  width: 50px;
  height: 50px;
  margin-right: 16px;
  flex-shrink: 0;
}

.school-logo img {
  width: 100%;
  height: 100%;
  object-fit: contain;
  border-radius: 6px;
}

.school-info {
  flex: 1;
  min-width: 0;
}

.school-names {
  display: flex;
  flex-direction: column;
}

.school-name-cn {
  font-size: 16px;
  font-weight: 600;
  color: #2c3e50;
  margin: 0 0 4px 0;
  line-height: 1.3;
  cursor: pointer;
  transition: color 0.3s ease;
}

.school-name-cn:hover {
  color: #1890ff;
  text-decoration: underline;
}

.school-name-en {
  font-size: 13px;
  color: #999;
  margin: 0 0 6px 0;
  line-height: 1.2;
}

.school-tags {
  display: flex;
  gap: 6px;
}

.tag {
  background: #e8f4fd;
  color: #1890ff;
  padding: 2px 6px;
  border-radius: 3px;
  font-size: 11px;
  line-height: 1.2;
}



.empty-state {
  text-align: center;
  padding: 60px 20px;
}

.pagination-section {
  display: flex;
  justify-content: center;
  padding: 20px;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

/* 响应式设计 */
@media (max-width: 1024px) {
  
  
  
}

@media (max-width: 768px) {
  
  
  
  
  
  
  
  
  .header-content h1 {
    font-size: 20px;
  }
  
  .container {
    padding: 10px;
  }
  
  .search-filter-section {
    padding: 15px;
  }
  
  .stat-number {
    font-size: 24px;
  }
  
  .school-card {
    padding: 15px;
  }
  
  .school-logo img {
    width: 60px;
    height: 60px;
  }
  
  .school-name {
    font-size: 16px;
  }
}

@media (max-width: 480px) {
  
  
  
}
</style>
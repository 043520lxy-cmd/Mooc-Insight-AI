<template>
  <div class="landing">

    <!-- 主要内容区域 -->
    <main class="main-content">
      <!-- Hero Section -->
      <section class="hero">
        <div class="hero-container">
          <div class="hero-content">
            <h1 class="hero-title">
              探索中国高等教育
              <span class="highlight">新视界</span>
            </h1>
            <p class="hero-subtitle">
              汇聚全国高校排名数据与MOOC课程评论，
              为您提供全面、客观的教育信息可视化平台
            </p>
            <div class="hero-actions">
              <el-button type="primary" size="large" @click="gotoSchools" class="cta-button">
                <el-icon><School /></el-icon>
                查看高校排名
              </el-button>
              <el-button size="large" @click="gotoMooc" class="secondary-button">
                <el-icon><Reading /></el-icon>
                浏览MOOC课程
              </el-button>
            </div>
          </div>
          <div class="hero-visual">
            <div class="visual-card">
              <div class="card-content">
                <div class="data-point">
                  <span class="number">500+</span>
                  <span class="label">高等院校</span>
                </div>
                <div class="data-point">
                  <span class="number">1000+</span>
                  <span class="label">MOOC课程</span>
                </div>
                <div class="data-point">
                  <span class="number">100万+</span>
                  <span class="label">用户评论</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </section>

      <!-- Features Section -->
      <section class="features animate-section">
        <div class="features-container">
          <h2 class="section-title">平台特色</h2>
          <div class="features-grid">
            <div class="feature-card" @click="gotoSchools">
              <div class="feature-icon">
                <el-icon size="48"><School /></el-icon>
              </div>
              <h3 class="feature-title">高校排名</h3>
              <p class="feature-description">
                基于权威数据源的全国高校排名信息，
                支持多维度筛选和对比分析
              </p>
              <div class="feature-arrow">
                <el-icon><ArrowRight /></el-icon>
              </div>
            </div>
            
            <div class="feature-card" @click="gotoMooc">
              <div class="feature-icon">
                <el-icon size="48"><Reading /></el-icon>
              </div>
              <h3 class="feature-title">MOOC课程</h3>
              <p class="feature-description">
                基于中国大学MOOC平台，
                课程数据一目了然，
                为学习者选课与学习规划提供清晰参考
              </p>
              <div class="feature-arrow">
                <el-icon><ArrowRight /></el-icon>
              </div>
            </div>
            
            <div class="feature-card">
              <div class="feature-icon">
                <el-icon size="48"><DataAnalysis /></el-icon>
              </div>
              <h3 class="feature-title">数据可视化</h3>
              <p class="feature-description">
                基于用户的真实评论数据，
                深度数据分析和直观的图表展示，
                高效挖掘课程教学核心反馈
              </p>
              <div class="feature-arrow">
                <el-icon><ArrowRight /></el-icon>
              </div>
            </div>
          </div>
        </div>
      </section>

      <!-- Data Sources Section -->
      <section class="data-sources animate-section">
        <div class="data-sources-container">
          <h2 class="section-title">数据来源声明</h2>
          <div class="sources-grid">
            <div class="source-card">
              <div class="source-icon">
                <el-icon size="32"><School /></el-icon>
              </div>
              <h3 class="source-title">高校排名数据</h3>
              <p class="source-description">
                来源于中国软科平台
              </p>
            </div>
            
            <div class="source-card">
              <div class="source-icon">
                <el-icon size="32"><DataAnalysis /></el-icon>
              </div>
              <h3 class="source-title">高校详情数据</h3>
              <p class="source-description">
                来源于中国软科平台 & 掌上高考平台
              </p>
            </div>
            
            <div class="source-card">
              <div class="source-icon">
                <el-icon size="32"><Reading /></el-icon>
              </div>
              <h3 class="source-title">课程及评论数据</h3>
              <p class="source-description">
                来源于中国大学MOOC平台
              </p>
            </div>
          </div>
        </div>
      </section>

      <!-- Stats Section (wrapped in overflow:hidden to prevent scroll jitter at page bottom) -->
      <div style="overflow: hidden;">
        <section class="stats animate-section">
          <div class="stats-container">
            <div class="stats-grid">
              <div class="stat-item">
                <div class="stat-number">37</div>
                <div class="stat-label">985工程高校</div>
              </div>
              <div class="stat-item">
                <div class="stat-number">97</div>
                <div class="stat-label">211工程高校</div>
              </div>
              <div class="stat-item">
                <div class="stat-number">112</div>
                <div class="stat-label">双一流高校</div>
              </div>
              <div class="stat-item">
                <div class="stat-number">34</div>
                <div class="stat-label">省份覆盖</div>
              </div>
            </div>
          </div>
        </section>
      </div>
    </main>


  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { onMounted, onUnmounted } from 'vue'
import { School, Reading, DataAnalysis, ArrowRight } from '@element-plus/icons-vue'
const router = useRouter()

const gotoSchools = () => {
  router.push('/user/schools')
}

const gotoMooc = () => {
  router.push('/user/mooc')
}

// 滚动动画逻辑
const handleScroll = () => {
  const sections = document.querySelectorAll('.animate-section')
  
  sections.forEach(section => {
    const rect = section.getBoundingClientRect()
    const windowHeight = window.innerHeight
    
    // 当元素进入视口时添加动画类
    if (rect.top < windowHeight * 0.8) {
      section.classList.add('animate-in')
    }
  })
}

onMounted(() => {
  window.addEventListener('scroll', handleScroll)
  // 初始检查
  handleScroll()
})

onUnmounted(() => {
  window.removeEventListener('scroll', handleScroll)
})
</script>

<style scoped>
.landing {
  min-height: 100vh;
  background: #ffffff;
}

/* 滚动动画样式 */
.animate-section {
  opacity: 0;
  transform: translateY(50px);
  transition: all 0.8s ease-out;
}

.animate-section.animate-in {
  opacity: 1;
  transform: translateY(0);
}

/* 导航栏样式 */




















/* 主要内容区域 */
.main-content {
  padding-top: 64px;
}

/* Hero Section */
.hero {
  height: 100vh;
  padding: 0;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  display: flex;
  align-items: center;
  position: relative;
}

.hero-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px;
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 80px;
  align-items: center;
  height: 100%;
  width: 100%;
}

.hero-content {
  max-width: 540px;
}

.hero-title {
  font-size: 56px;
  font-weight: 700;
  line-height: 1.1;
  color: #1d1d1f;
  margin-bottom: 24px;
  letter-spacing: -0.02em;
}

.highlight {
  color: #0071e3;
  background: linear-gradient(135deg, #0071e3, #00a8ff);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  display: block;
  text-align: right;
  margin-top: 8px;
  margin-right: 100px; 
}

.hero-subtitle {
  font-size: 21px;
  line-height: 1.5;
  color: #6e6e73;
  margin-bottom: 40px;
  font-weight: 400;
}

.hero-actions {
  display: flex;
  gap: 16px;
  flex-wrap: wrap;
}

.cta-button {
  background: #0071e3;
  border: none;
  border-radius: 12px;
  padding: 16px 32px;
  font-size: 16px;
  font-weight: 500;
  transition: all 0.3s ease;
}

.cta-button:hover {
  background: #0056b3;
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(0, 113, 227, 0.3);
}

.secondary-button {
  border: 2px solid #0071e3;
  color: #0071e3;
  background: transparent;
  border-radius: 12px;
  padding: 14px 30px;
  font-size: 16px;
  font-weight: 500;
  transition: all 0.3s ease;
}

.secondary-button:hover {
  background: #0071e3;
  color: white;
  transform: translateY(-2px);
}

.hero-visual {
  display: flex;
  justify-content: center;
  align-items: center;
}

.visual-card {
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(20px);
  border-radius: 24px;
  padding: 40px;
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.card-content {
  display: flex;
  flex-direction: column;
  gap: 32px;
}

.data-point {
  text-align: center;
}

.number {
  display: block;
  font-size: 48px;
  font-weight: 700;
  color: #0071e3;
  line-height: 1;
  margin-bottom: 8px;
}

.label {
  font-size: 16px;
  color: #6e6e73;
  font-weight: 500;
}

/* Features Section */
.features {
  padding: 120px 0;
  background: #ffffff;
}

.features-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px;
}

.section-title {
  font-size: 40px;
  font-weight: 700;
  text-align: center;
  color: #1d1d1f;
  margin-bottom: 80px;
  letter-spacing: -0.02em;
}

.features-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 40px;
}

.feature-card {
  background: #ffffff;
  border-radius: 20px;
  padding: 40px 32px;
  text-align: center;
  border: 1px solid #f0f0f0;
  transition: all 0.4s ease;
  cursor: pointer;
  position: relative;
  overflow: hidden;
}

.feature-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(0, 113, 227, 0.05), transparent);
  transition: left 0.6s ease;
}

.feature-card:hover::before {
  left: 100%;
}

.feature-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.1);
  border-color: #0071e3;
}

.feature-icon {
  color: #0071e3;
  margin-bottom: 24px;
}

.feature-title {
  font-size: 24px;
  font-weight: 600;
  color: #1d1d1f;
  margin-bottom: 16px;
}

.feature-description {
  font-size: 16px;
  line-height: 1.6;
  color: #6e6e73;
  margin-bottom: 24px;
  font-weight: 600;
}

.feature-arrow {
  color: #0071e3;
  opacity: 0;
  transform: translateX(-10px);
  transition: all 0.3s ease;
}

.feature-card:hover .feature-arrow {
  opacity: 1;
  transform: translateX(0);
}

/* Stats Section */
.stats {
  padding: 80px 0;
  background: #f5f7fa;
}

.stats-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 40px;
}

.stat-item {
  text-align: center;
}

.stat-number {
  font-size: 48px;
  font-weight: 700;
  color: #0071e3;
  line-height: 1;
  margin-bottom: 12px;
}

.stat-label {
  font-size: 16px;
  color: #6e6e73;
  font-weight: 500;
}

/* Data Sources Section */
.data-sources {
  padding: 120px 0;
  background: #ffffff;
}

.data-sources-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px;
}

.sources-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 40px;
}

.source-card {
  background: #ffffff;
  border-radius: 20px;
  padding: 40px 32px;
  text-align: center;
  border: 1px solid #f0f0f0;
  transition: all 0.4s ease;
  position: relative;
  overflow: hidden;
}

.source-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(0, 113, 227, 0.05), transparent);
  transition: left 0.6s ease;
}

.source-card:hover::before {
  left: 100%;
}

.source-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.1);
  border-color: #0071e3;
}

.source-icon {
  color: #0071e3;
  margin-bottom: 24px;
}

.source-title {
  font-size: 20px;
  font-weight: 600;
  color: #1d1d1f;
  margin-bottom: 16px;
}

.source-description {
  font-size: 16px;
  line-height: 1.6;
  color: #6e6e73;
  font-weight: 600;
}



/* 响应式设计 */
@media (max-width: 1024px) {
  .hero-container {
    grid-template-columns: 1fr;
    gap: 60px;
    text-align: center;
    padding: 64px 24px 40px;
  }
  
  .features-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 32px;
  }
  
  .sources-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 32px;
  }
  
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  
  
  
  
  
  
  .hero {
    padding: 60px 0 80px;
  }
  
  .hero-container {
    padding: 0 16px 40px;
  }
  
  .hero-title {
    font-size: 40px;
  }
  
  .hero-subtitle {
    font-size: 18px;
  }
  
  .hero-actions {
    justify-content: center;
    flex-direction: column;
    align-items: center;
  }
  
  .features-grid {
    grid-template-columns: 1fr;
    gap: 24px;
  }
  
  .features {
    padding: 80px 16px;
  }
  
  .section-title {
    font-size: 32px;
  }
  
  .data-sources {
    padding: 80px 16px;
  }
  
  .sources-grid {
    grid-template-columns: 1fr;
    gap: 24px;
  }
  
  .stats {
    padding: 60px 16px;
  }
  
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 24px;
  }
}

@media (max-width: 480px) {
  
  
  
  
  
  
  .hero {
    padding: 40px 16px 60px;
  }
  
  .hero-container {
    padding: 0 16px 20px;
    gap: 30px;
  }
  
  .hero-title {
    font-size: 32px;
  }
  
  .hero-subtitle {
    font-size: 16px;
  }
  
  .cta-button {
    padding: 12px 24px;
    font-size: 14px;
    width: 100%;
    max-width: 280px;
  }
  
  .secondary-button {
    padding: 10px 22px;
    font-size: 14px;
    width: 100%;
    max-width: 280px;
  }
  
  .visual-card {
    padding: 24px 16px;
  }
  
  .number {
    font-size: 36px;
  }
  
  .features {
    padding: 60px 16px;
  }
  
  .feature-card {
    padding: 24px 16px;
  }
  
  .data-sources {
    padding: 60px 16px;
  }
  
  .source-card {
    padding: 24px 16px;
  }
  
  .stats {
    padding: 40px 16px;
  }
  
  .stats-grid {
    grid-template-columns: 1fr;
    gap: 20px;
  }
  

}
</style>
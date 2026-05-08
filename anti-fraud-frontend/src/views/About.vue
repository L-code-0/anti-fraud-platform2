<template>
  <div class="about-page">
    <!-- 顶部导航 -->
    <header class="about-header">
      <div class="header-container">
        <div class="logo" @click="router.push('/')">
          <el-icon><Lock /></el-icon>
          <span>反诈安全平台</span>
        </div>
        <nav class="nav-links">
          <a href="#intro">平台介绍</a>
          <a href="#features">功能特点</a>
          <a href="#tech">技术架构</a>
          <a href="#team">团队介绍</a>
          <a href="#contact">联系我们</a>
        </nav>
        <div class="header-actions">
          <el-button type="primary" @click="router.push('/login')">立即加入</el-button>
        </div>
      </div>
    </header>

    <!-- Hero区域 -->
    <section class="hero-section">
      <div class="hero-bg">
        <div class="hero-particles">
          <span v-for="i in 20" :key="i" class="particle" :style="getParticleStyle(i)"></span>
        </div>
      </div>
      <div class="hero-content">
        <div class="badge">
          <el-icon><Star /></el-icon>
          <span>2026年度优秀毕业设计</span>
        </div>
        <h1 class="hero-title">
          高校反诈安全知识普及平台
        </h1>
        <p class="hero-desc">
          基于SpringBoot + Vue3开发的智能化反诈教育平台，
          融合AI智能推荐、知识图谱、情景演练等前沿技术，
          为高校师生提供全方位的反诈安全教育服务。
        </p>
        <div class="hero-stats">
          <div class="stat-item">
            <span class="stat-value">10,000+</span>
            <span class="stat-label">注册用户</span>
          </div>
          <div class="stat-divider"></div>
          <div class="stat-item">
            <span class="stat-value">500+</span>
            <span class="stat-label">知识文章</span>
          </div>
          <div class="stat-divider"></div>
          <div class="stat-item">
            <span class="stat-value">95%+</span>
            <span class="stat-label">防护效果</span>
          </div>
        </div>
        <div class="hero-actions">
          <el-button type="primary" size="large" @click="router.push('/knowledge')">
            <el-icon><Reading /></el-icon>
            开始学习
          </el-button>
          <el-button size="large" @click="router.push('/simulation')">
            <el-icon><VideoPlay /></el-icon>
            情景演练
          </el-button>
        </div>
      </div>
    </section>

    <!-- 平台介绍 -->
    <section class="intro-section" id="intro">
      <div class="section-container">
        <div class="section-header">
          <span class="section-tag">Platform Introduction</span>
          <h2 class="section-title">平台介绍</h2>
          <p class="section-desc">守护校园安全，从了解诈骗开始</p>
        </div>
        
        <div class="intro-content">
          <div class="intro-text">
            <h3>项目背景</h3>
            <p>
              随着互联网技术的飞速发展，电信网络诈骗手段日益翻新，高校师生成为诈骗分子的重点目标。
              据统计，每年高校学生被骗案件呈上升趋势，涉案金额巨大，严重影响学生的学习生活和社会稳定。
            </p>
            <p>
              本平台旨在通过系统化的反诈教育，提升高校师生的防骗意识和能力，
              构建"预防为主、教育为先"的反诈防线。
            </p>
            
            <h3>设计理念</h3>
            <ul class="feature-list">
              <li>
                <el-icon><Check /></el-icon>
                <span>智能化学习路径推荐</span>
              </li>
              <li>
                <el-icon><Check /></el-icon>
                <span>沉浸式情景演练体验</span>
              </li>
              <li>
                <el-icon><Check /></el-icon>
                <span>个性化学习报告分析</span>
              </li>
              <li>
                <el-icon><Check /></el-icon>
                <span>实时诈骗预警机制</span>
              </li>
            </ul>
          </div>
          <div class="intro-visual">
            <div class="visual-card">
              <div class="card-header">
                <span class="card-dot red"></span>
                <span class="card-dot yellow"></span>
                <span class="card-dot green"></span>
              </div>
              <div class="card-content">
                <div class="code-line">
                  <span class="keyword">class</span> 
                  <span class="class-name">AntiFraudPlatform</span> {
                </div>
                <div class="code-line indent-1">
                  <span class="keyword">@Autowired</span>
                </div>
                <div class="code-line indent-1">
                  <span class="class-name">AIService</span> aiService;
                </div>
                <div class="code-line indent-1">
                  <span class="keyword">@Autowired</span>
                </div>
                <div class="code-line indent-1">
                  <span class="class-name">KnowledgeGraph</span> kg;
                </div>
                <div class="code-line indent-1">
                  <span class="keyword">public</span> 
                  <span class="keyword">void</span> 
                  <span class="method">protectUser</span>() {
                </div>
                <div class="code-line indent-2">
                  <span class="comment">// 守护每一位用户</span>
                </div>
                <div class="code-line indent-2">
                  <span class="class-name">System</span>.<span class="method">out</span>.<span class="method">println</span>(
                </div>
                <div class="code-line indent-3">
                  <span class="string">"校园安全，我来守护！"</span>
                </div>
                <div class="code-line indent-2">);</div>
                <div class="code-line indent-1">}</div>
                <div class="code-line">}</div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- 功能特点 -->
    <section class="features-section" id="features">
      <div class="section-container">
        <div class="section-header">
          <span class="section-tag">Core Features</span>
          <h2 class="section-title">核心功能</h2>
          <p class="section-desc">四大核心模块，构建完整反诈体系</p>
        </div>
        
        <div class="features-grid">
          <div class="feature-card" v-for="(feature, index) in features" :key="index">
            <div class="feature-icon" :style="{ background: feature.gradient }">
              <el-icon><component :is="feature.icon" /></el-icon>
            </div>
            <h3>{{ feature.title }}</h3>
            <p>{{ feature.desc }}</p>
            <ul class="feature-tags">
              <li v-for="tag in feature.tags" :key="tag">{{ tag }}</li>
            </ul>
          </div>
        </div>
      </div>
    </section>

    <!-- 技术架构 -->
    <section class="tech-section" id="tech">
      <div class="section-container">
        <div class="section-header light">
          <span class="section-tag">Technical Architecture</span>
          <h2 class="section-title">技术架构</h2>
          <p class="section-desc">前后端分离，微服务架构设计</p>
        </div>
        
        <div class="tech-architecture">
          <div class="arch-layer">
            <h4>前端技术栈</h4>
            <div class="tech-tags">
              <span class="tech-tag" v-for="tech in frontendTech" :key="tech.name" 
                    :style="{ background: tech.color }">
                {{ tech.name }}
              </span>
            </div>
          </div>
          
          <div class="arch-arrow">
            <el-icon><Bottom /></el-icon>
          </div>
          
          <div class="arch-layer">
            <h4>后端技术栈</h4>
            <div class="tech-tags">
              <span class="tech-tag" v-for="tech in backendTech" :key="tech.name"
                    :style="{ background: tech.color }">
                {{ tech.name }}
              </span>
            </div>
          </div>
          
          <div class="arch-arrow">
            <el-icon><Bottom /></el-icon>
          </div>
          
          <div class="arch-layer">
            <h4>基础设施</h4>
            <div class="tech-tags">
              <span class="tech-tag" v-for="tech in infraTech" :key="tech.name"
                    :style="{ background: tech.color }">
                {{ tech.name }}
              </span>
            </div>
          </div>
        </div>
        
        <div class="tech-highlights">
          <div class="highlight-item" v-for="highlight in techHighlights" :key="highlight.title">
            <div class="highlight-icon">
              <el-icon><component :is="highlight.icon" /></el-icon>
            </div>
            <h4>{{ highlight.title }}</h4>
            <p>{{ highlight.desc }}</p>
          </div>
        </div>
      </div>
    </section>

    <!-- 团队介绍 -->
    <section class="team-section" id="team">
      <div class="section-container">
        <div class="section-header">
          <span class="section-tag">Team Introduction</span>
          <h2 class="section-title">团队介绍</h2>
          <p class="section-desc">来自计算机学院的毕业设计团队</p>
        </div>
        
        <div class="team-grid">
          <div class="team-card" v-for="member in teamMembers" :key="member.name">
            <div class="member-avatar">
              <el-icon><UserFilled /></el-icon>
            </div>
            <h4>{{ member.name }}</h4>
            <span class="member-role">{{ member.role }}</span>
            <p class="member-desc">{{ member.desc }}</p>
          </div>
        </div>
      </div>
    </section>

    <!-- 联系方式 -->
    <section class="contact-section" id="contact">
      <div class="section-container">
        <div class="contact-content">
          <h2>联系我们</h2>
          <p>如果您对项目有任何问题或建议，欢迎联系我们</p>
          <div class="contact-info">
            <div class="contact-item">
              <el-icon><Message /></el-icon>
              <span>Email: anti-fraud@university.edu.cn</span>
            </div>
            <div class="contact-item">
              <el-icon><Phone /></el-icon>
              <span>电话: 400-123-4567</span>
            </div>
            <div class="contact-item">
              <el-icon><Location /></el-icon>
              <span>地址: XX大学计算机学院</span>
            </div>
          </div>
          <div class="contact-actions">
            <el-button type="primary" size="large" @click="router.push('/feedback')">
              意见反馈
            </el-button>
            <el-button size="large" @click="handleBackToTop">
              返回顶部
            </el-button>
          </div>
        </div>
      </div>
    </section>

    <!-- 底部 -->
    <footer class="about-footer">
      <div class="footer-container">
        <div class="footer-content">
          <div class="footer-logo">
            <el-icon><Lock /></el-icon>
            <span>反诈安全平台</span>
          </div>
          <p class="copyright">
            © 2026 高校反诈安全知识普及平台 | 毕业设计项目
          </p>
          <p class="tech-stack">
            基于 SpringBoot + Vue3 + Element Plus 构建
          </p>
        </div>
      </div>
    </footer>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import {
  Lock, Star, Reading, VideoPlay, Check, Bottom,
  UserFilled, Message, Phone, Location, Tools, DataAnalysis,
  WarnTriangleFilled, TrendCharts, CircleCheck, Lightning,
  Operation, Guide, Monitor, EditPen
} from '@element-plus/icons-vue'

const router = useRouter()

// 粒子动画样式
const getParticleStyle = (index: number) => {
  const size = Math.random() * 4 + 2
  const delay = Math.random() * 5
  const duration = Math.random() * 15 + 10
  const left = Math.random() * 100

  return {
    width: `${size}px`,
    height: `${size}px`,
    left: `${left}%`,
    animationDelay: `${delay}s`,
    animationDuration: `${duration}s`
  }
}

// 返回顶部
const handleBackToTop = () => {
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

// 功能特点数据
const features = [
  {
    icon: 'Reading',
    title: '智能知识学习',
    desc: '基于知识图谱的智能推荐，为每位用户定制个性化学习路径',
    tags: ['知识图谱', 'AI推荐', '自适应学习'],
    gradient: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)'
  },
  {
    icon: 'EditPen',
    title: '在线测试评估',
    desc: '多维度测试评估体系，实时反馈学习效果，智能错题分析',
    tags: ['章节测试', '模拟考试', '错题复习'],
    gradient: 'linear-gradient(135deg, #11998e 0%, #38ef7d 100%)'
  },
  {
    icon: 'VideoPlay',
    title: '情景沉浸演练',
    desc: 'VR/AR情景模拟，真实还原诈骗场景，实战化演练培训',
    tags: ['电话诈骗', '网络诈骗', '杀猪盘'],
    gradient: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)'
  },
  {
    icon: 'WarnTriangleFilled',
    title: '实时预警举报',
    desc: 'AI智能预警系统，快速举报通道，保护用户财产安全',
    tags: ['实时预警', '快速举报', '线索奖励'],
    gradient: 'linear-gradient(135deg, #fa709a 0%, #fee140 100%)'
  }
]

// 技术栈数据
const frontendTech = [
  { name: 'Vue 3', color: '#42b883' },
  { name: 'TypeScript', color: '#3178c6' },
  { name: 'Element Plus', color: '#409eff' },
  { name: 'ECharts', color: '#e43961' },
  { name: 'Vite', color: '#646cff' }
]

const backendTech = [
  { name: 'SpringBoot', color: '#6db33f' },
  { name: 'MyBatis-Plus', color: '#ff5000' },
  { name: 'JWT', color: '#d63aff' },
  { name: 'Redis', color: '#dc382d' },
  { name: 'Swagger', color: '#85ea2d' }
]

const infraTech = [
  { name: 'MySQL', color: '#00758f' },
  { name: 'Docker', color: '#2496ed' },
  { name: 'Nginx', color: '#009639' }
]

// 技术亮点
const techHighlights = [
  {
    icon: 'Lightning',
    title: '高性能',
    desc: '采用前后端分离架构，配合Redis缓存，确保系统高并发访问'
  },
  {
    icon: 'Tools',
    title: '高可用',
    desc: '微服务设计理念，模块独立部署，故障隔离保障系统稳定'
  },
  {
    icon: 'DataAnalysis',
    title: '数据驱动',
    desc: '完善的数据分析体系，实时监控平台运行状态和用户行为'
  },
  {
    icon: 'CircleCheck',
    title: '安全可靠',
    desc: '多重安全防护机制，JWT身份认证，数据加密传输'
  }
]

// 团队成员数据
const teamMembers = [
  {
    name: '张三',
    role: '项目负责人 & 前端开发',
    desc: '负责项目整体架构设计和前端开发，精通Vue3和TypeScript'
  },
  {
    name: '李四',
    role: '后端开发',
    desc: '负责后端接口开发和服务端架构，熟悉SpringBoot生态'
  },
  {
    name: '王五',
    role: 'UI设计',
    desc: '负责界面UI/UX设计，追求极致的用户体验'
  },
  {
    name: '赵六',
    role: '算法工程师',
    desc: '负责AI推荐算法和数据分析，机器学习爱好者'
  }
]

onMounted(() => {
  // 滚动动画
  const observer = new IntersectionObserver((entries) => {
    entries.forEach(entry => {
      if (entry.isIntersecting) {
        entry.target.classList.add('visible')
      }
    })
  }, { threshold: 0.1 })

  document.querySelectorAll('.animate-on-scroll').forEach(el => {
    observer.observe(el)
  })
})
</script>

<style scoped>
.about-page {
  min-height: 100vh;
  background: #0a0a0f;
  color: #fff;
}

/* 头部导航 */
.about-header {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 1000;
  background: rgba(10, 10, 15, 0.9);
  backdrop-filter: blur(20px);
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.header-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 15px 40px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.logo {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 20px;
  font-weight: 600;
  cursor: pointer;
  color: #fff;
}

.logo .el-icon {
  font-size: 28px;
  color: #409EFF;
}

.nav-links {
  display: flex;
  gap: 40px;
}

.nav-links a {
  color: rgba(255, 255, 255, 0.8);
  text-decoration: none;
  font-size: 14px;
  transition: color 0.3s;
}

.nav-links a:hover {
  color: #409EFF;
}

/* Hero区域 */
.hero-section {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 120px 40px 80px;
  position: relative;
  overflow: hidden;
}

.hero-bg {
  position: absolute;
  inset: 0;
  background: radial-gradient(ellipse at center, rgba(64, 158, 255, 0.15) 0%, transparent 70%);
}

.hero-particles {
  position: absolute;
  inset: 0;
  overflow: hidden;
}

.particle {
  position: absolute;
  bottom: -10px;
  background: rgba(64, 158, 255, 0.6);
  border-radius: 50%;
  animation: float-up linear infinite;
}

@keyframes float-up {
  0% {
    transform: translateY(0) scale(1);
    opacity: 0.6;
  }
  100% {
    transform: translateY(-100vh) scale(0);
    opacity: 0;
  }
}

.hero-content {
  text-align: center;
  max-width: 900px;
  position: relative;
  z-index: 1;
}

.badge {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  background: rgba(64, 158, 255, 0.1);
  border: 1px solid rgba(64, 158, 255, 0.3);
  padding: 8px 16px;
  border-radius: 50px;
  font-size: 14px;
  margin-bottom: 30px;
  color: #409EFF;
}

.hero-title {
  font-size: 56px;
  font-weight: 700;
  margin-bottom: 20px;
  background: linear-gradient(135deg, #fff 0%, #a8edea 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  line-height: 1.2;
}

.hero-desc {
  font-size: 18px;
  color: rgba(255, 255, 255, 0.7);
  line-height: 1.8;
  margin-bottom: 40px;
}

.hero-stats {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 40px;
  margin-bottom: 40px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.stat-value {
  font-size: 36px;
  font-weight: 700;
  color: #409EFF;
}

.stat-label {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.6);
}

.stat-divider {
  width: 1px;
  height: 50px;
  background: rgba(255, 255, 255, 0.2);
}

.hero-actions {
  display: flex;
  gap: 20px;
  justify-content: center;
}

/* 通用区域样式 */
.section-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 80px 40px;
}

.section-header {
  text-align: center;
  margin-bottom: 60px;
}

.section-header.light {
  color: #fff;
}

.section-tag {
  font-size: 14px;
  color: #409EFF;
  text-transform: uppercase;
  letter-spacing: 3px;
  margin-bottom: 15px;
  display: block;
}

.section-title {
  font-size: 42px;
  font-weight: 700;
  margin-bottom: 15px;
}

.section-desc {
  font-size: 16px;
  color: rgba(255, 255, 255, 0.6);
}

/* 平台介绍 */
.intro-section {
  background: #0f0f15;
}

.intro-content {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 60px;
  align-items: center;
}

.intro-text h3 {
  font-size: 24px;
  margin-bottom: 20px;
  color: #fff;
}

.intro-text p {
  color: rgba(255, 255, 255, 0.7);
  line-height: 1.8;
  margin-bottom: 20px;
}

.feature-list {
  list-style: none;
  padding: 0;
}

.feature-list li {
  display: flex;
  align-items: center;
  gap: 10px;
  color: rgba(255, 255, 255, 0.8);
  margin-bottom: 12px;
}

.feature-list .el-icon {
  color: #67C23A;
}

/* 代码卡片 */
.intro-visual {
  perspective: 1000px;
}

.visual-card {
  background: #1a1a2e;
  border-radius: 16px;
  overflow: hidden;
  transform: rotateY(-5deg) rotateX(5deg);
  transition: transform 0.5s;
  box-shadow: 0 25px 50px rgba(0, 0, 0, 0.5);
}

.visual-card:hover {
  transform: rotateY(0) rotateX(0);
}

.card-header {
  display: flex;
  gap: 8px;
  padding: 15px 20px;
  background: rgba(255, 255, 255, 0.05);
}

.card-dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
}

.card-dot.red { background: #ff5f56; }
.card-dot.yellow { background: #ffbd2e; }
.card-dot.green { background: #27ca40; }

.card-content {
  padding: 30px;
  font-family: 'Consolas', monospace;
  font-size: 14px;
  line-height: 1.8;
}

.code-line { color: rgba(255, 255, 255, 0.9); }
.indent-1 { padding-left: 20px; }
.indent-2 { padding-left: 40px; }
.indent-3 { padding-left: 60px; }

.keyword { color: #c678dd; }
.class-name { color: #e5c07b; }
.method { color: #61afef; }
.string { color: #98c379; }
.comment { color: #5c6370; font-style: italic; }

/* 功能特点 */
.features-section {
  background: #0a0a0f;
}

.features-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 30px;
}

.feature-card {
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 20px;
  padding: 30px;
  transition: all 0.3s;
}

.feature-card:hover {
  transform: translateY(-10px);
  background: rgba(255, 255, 255, 0.06);
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.3);
}

.feature-icon {
  width: 60px;
  height: 60px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  margin-bottom: 20px;
}

.feature-card h3 {
  font-size: 20px;
  margin-bottom: 12px;
}

.feature-card p {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.6);
  line-height: 1.6;
  margin-bottom: 15px;
}

.feature-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  list-style: none;
  padding: 0;
}

.feature-tags li {
  font-size: 12px;
  padding: 4px 10px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 20px;
  color: rgba(255, 255, 255, 0.6);
}

/* 技术架构 */
.tech-section {
  background: linear-gradient(180deg, #0a0a0f 0%, #0f1a2e 100%);
}

.tech-architecture {
  background: rgba(255, 255, 255, 0.03);
  border-radius: 20px;
  padding: 40px;
  margin-bottom: 60px;
}

.arch-layer {
  text-align: center;
  padding: 30px;
  background: rgba(255, 255, 255, 0.02);
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.arch-layer h4 {
  margin-bottom: 20px;
  color: #fff;
}

.tech-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  justify-content: center;
}

.tech-tag {
  padding: 8px 20px;
  border-radius: 50px;
  font-size: 14px;
  font-weight: 500;
  color: #fff;
}

.arch-arrow {
  text-align: center;
  padding: 15px;
  color: rgba(255, 255, 255, 0.3);
  font-size: 24px;
}

.tech-highlights {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 30px;
}

.highlight-item {
  text-align: center;
  padding: 30px;
  background: rgba(255, 255, 255, 0.03);
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.highlight-icon {
  width: 60px;
  height: 60px;
  margin: 0 auto 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
}

.highlight-item h4 {
  margin-bottom: 10px;
  font-size: 18px;
}

.highlight-item p {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.6);
  line-height: 1.6;
}

/* 团队介绍 */
.team-section {
  background: #0a0a0f;
}

.team-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 30px;
}

.team-card {
  text-align: center;
  padding: 40px 20px;
  background: rgba(255, 255, 255, 0.03);
  border-radius: 20px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  transition: all 0.3s;
}

.team-card:hover {
  transform: translateY(-5px);
  background: rgba(255, 255, 255, 0.06);
}

.member-avatar {
  width: 80px;
  height: 80px;
  margin: 0 auto 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 40px;
}

.team-card h4 {
  font-size: 18px;
  margin-bottom: 5px;
}

.member-role {
  font-size: 14px;
  color: #409EFF;
  display: block;
  margin-bottom: 15px;
}

.member-desc {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.6);
  line-height: 1.6;
}

/* 联系方式 */
.contact-section {
  background: linear-gradient(180deg, #0f1a2e 0%, #0a0a0f 100%);
}

.contact-content {
  text-align: center;
  max-width: 600px;
  margin: 0 auto;
}

.contact-content h2 {
  font-size: 36px;
  margin-bottom: 15px;
}

.contact-content > p {
  color: rgba(255, 255, 255, 0.6);
  margin-bottom: 40px;
}

.contact-info {
  display: flex;
  flex-direction: column;
  gap: 20px;
  margin-bottom: 40px;
}

.contact-item {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  color: rgba(255, 255, 255, 0.8);
}

.contact-item .el-icon {
  font-size: 20px;
  color: #409EFF;
}

.contact-actions {
  display: flex;
  gap: 20px;
  justify-content: center;
}

/* 底部 */
.about-footer {
  background: #0a0a0f;
  padding: 40px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

.footer-content {
  text-align: center;
}

.footer-logo {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 15px;
}

.footer-logo .el-icon {
  font-size: 24px;
  color: #409EFF;
}

.copyright {
  color: rgba(255, 255, 255, 0.6);
  font-size: 14px;
  margin-bottom: 8px;
}

.tech-stack {
  color: rgba(255, 255, 255, 0.4);
  font-size: 12px;
}

/* 响应式布局 */
@media (max-width: 1200px) {
  .features-grid,
  .tech-highlights,
  .team-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .nav-links {
    display: none;
  }
  
  .hero-title {
    font-size: 36px;
  }
  
  .hero-stats {
    flex-direction: column;
    gap: 20px;
  }
  
  .stat-divider {
    width: 50px;
    height: 1px;
  }
  
  .intro-content {
    grid-template-columns: 1fr;
  }
  
  .visual-card {
    transform: none;
  }
  
  .features-grid,
  .tech-highlights,
  .team-grid {
    grid-template-columns: 1fr;
  }
}
</style>

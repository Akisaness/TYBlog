<template>
  <div class="dashboard-page">
    <h2 class="page-title">数据概览</h2>

    <!-- 统计卡片 -->
    <el-row :gutter="20">
      <el-col :span="6" v-for="item in statCards" :key="item.key">
        <el-card
            class="stat-card"
            shadow="hover"
            @click="goToPage(item.path)"
        >
          <div class="stat-content">
            <div class="stat-icon" :class="item.iconClass">
              <el-icon><component :is="item.icon" /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics[item.key] || 0 }}</div>
              <div class="stat-label">{{ item.label }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 浏览量统计 -->
    <el-row :gutter="20" class="mt-20">
      <el-col :span="12">
        <el-card shadow="hover" @click="goToPage('/article')">
          <template #header>
            <div class="card-header">
              <span>浏览量统计</span>
              <el-icon><ArrowRight /></el-icon>
            </div>
          </template>
          <div class="view-stats">
            <div class="view-item">
              <div class="view-value">{{ statistics.viewCount || 0 }}</div>
              <div class="view-label">总浏览量</div>
            </div>
            <div class="view-divider"></div>
            <div class="view-item">
              <div class="view-value">{{ statistics.todayViewCount || 0 }}</div>
              <div class="view-label">今日浏览</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card shadow="hover" @click="goToPage('/comment')">
          <template #header>
            <div class="card-header">
              <span>评论动态</span>
              <el-icon><ArrowRight /></el-icon>
            </div>
          </template>
          <div class="view-stats">
            <div class="view-item">
              <div class="view-value">{{ statistics.todayCommentCount || 0 }}</div>
              <div class="view-label">今日评论</div>
            </div>
            <div class="view-divider"></div>
            <div class="view-item">
              <div class="view-value">{{ statistics.pendingCommentCount || 0 }}</div>
              <div class="view-label">待审核</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="20" class="mt-20">
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>文章分类分布</span>
            </div>
          </template>
          <v-chart class="chart" :option="categoryChartOption" autoresize />
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>近7天数据趋势</span>
            </div>
          </template>
          <v-chart class="chart" :option="trendChartOption" autoresize />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import request from '@/utils/request'
import {
  Document,
  Folder,
  PriceTag,
  ChatDotRound,
  ArrowRight
} from '@element-plus/icons-vue'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { PieChart, LineChart } from 'echarts/charts'
import {
  TitleComponent,
  TooltipComponent,
  LegendComponent,
  GridComponent
} from 'echarts/components'
import VChart from 'vue-echarts'

use([
  CanvasRenderer,
  PieChart,
  LineChart,
  TitleComponent,
  TooltipComponent,
  LegendComponent,
  GridComponent
])

const router = useRouter()
const statistics = ref({})
const trendData = ref({
  dates: [],
  viewCounts: []
})



// 统计卡片配置
const statCards = [
  {
    key: 'articleCount',
    label: '文章总数',
    icon: 'Document',
    iconClass: 'article-icon',
    path: '/article'
  },
  {
    key: 'categoryCount',
    label: '分类总数',
    icon: 'Folder',
    iconClass: 'category-icon',
    path: '/category'
  },
  {
    key: 'tagCount',
    label: '标签总数',
    icon: 'PriceTag',
    iconClass: 'tag-icon',
    path: '/tag'
  },
  {
    key: 'commentCount',
    label: '评论总数',
    icon: 'ChatDotRound',
    iconClass: 'comment-icon',
    path: '/comment'
  }
]

// 跳转页面
const goToPage = (path) => {
  router.push(path)
}

// 分类分布图表配置
const categoryChartOption = computed(() => {
  return {
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      left: 'left',
      top: 'center'
    },
    grid: {
      left: 0,
      right: 0,
      top: 0,
      bottom: 0
    },
    series: [
      {
        type: 'pie',
        radius: ['40%', '65%'],
        center: ['60%', '50%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 8,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: false
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 14,
            fontWeight: 'bold'
          }
        },
        data: [
          { value: statistics.value.articleCount || 0, name: '文章', itemStyle: { color: '#409eff' } },
          { value: statistics.value.categoryCount || 0, name: '分类', itemStyle: { color: '#67c23a' } },
          { value: statistics.value.tagCount || 0, name: '标签', itemStyle: { color: '#e6a23c' } },
          { value: statistics.value.commentCount || 0, name: '评论', itemStyle: { color: '#f56c6c' } }
        ]
      }
    ]
  }
})

/*// 趋势图表配置
const trendChartOption = computed(() => {
  const days = []
  const articleData = []
  const commentData = []

  for (let i = 6; i >= 0; i--) {
    const date = new Date()
    date.setDate(date.getDate() - i)
    days.push(date.toLocaleDateString('zh-CN', { month: 'short', day: 'numeric' }))
    articleData.push(Math.floor(Math.random() * 5))
    commentData.push(Math.floor(Math.random() * 10))
  }

  return {
    tooltip: {
      trigger: 'axis'
    },
    legend: {
      data: ['文章', '评论'],
      top: 0
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: '15%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: days
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        name: '文章',
        type: 'line',
        smooth: true,
        data: articleData,
        areaStyle: {
          opacity: 0.1,
          color: '#409eff'
        },
        itemStyle: {
          color: '#409eff'
        }
      },
      {
        name: '评论',
        type: 'line',
        smooth: true,
        data: commentData,
        areaStyle: {
          opacity: 0.1,
          color: '#67c23a'
        },
        itemStyle: {
          color: '#67c23a'
        }
      }
    ]
  }
})*/
// 趋势图表配置
const trendChartOption = computed(() => {
  return {
    tooltip: { trigger: 'axis' },
    legend: { data: ['浏览量'], top: 0 },
    grid: { left: '3%', right: '4%', bottom: '3%', top: '15%', containLabel: true },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: trendData.value.dates.map(d => d.substring(5)) // 只显示 MM-dd
    },
    yAxis: { type: 'value' },
    series: [{
      name: '浏览量',
      type: 'line',
      smooth: true,
      data: trendData.value.viewCounts,
      areaStyle: { opacity: 0.1, color: '#409eff' },
      itemStyle: { color: '#409eff' }
    }]
  }
})

const fetchTrend = async () => {
  const res = await request.get('/dashboard/trend')
  trendData.value = res
}

const fetchStatistics = async () => {
  const res = await request.get('/dashboard/statistics')
  statistics.value = res
}

onMounted(() => {
  fetchStatistics()
  fetchTrend()
})
</script>

<style scoped>
.dashboard-page {
  padding: 20px;
}

.page-title {
  margin: 0 0 24px;
  font-size: 24px;
  font-weight: 600;
  color: #303133;
}

.mt-20 {
  margin-top: 20px;
}

/* 统计卡片 - 居中布局 */
.stat-card {
  cursor: pointer;
  transition: transform 0.3s, box-shadow 0.3s;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0,0,0,0.15) !important;
}

.stat-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 20px 0;
  text-align: center;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  margin-bottom: 16px;
}

.stat-icon .el-icon {
  color: #fff;
}

.article-icon { background: #409eff; }
.category-icon { background: #67c23a; }
.tag-icon { background: #e6a23c; }
.comment-icon { background: #f56c6c; }

.stat-value {
  font-size: 32px;
  font-weight: bold;
  color: #303133;
  line-height: 1.2;
  margin-bottom: 8px;
}

.stat-label {
  font-size: 14px;
  color: #909399;
}

/* 卡片头部 */
.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

/* 浏览量统计 */
.view-stats {
  display: flex;
  align-items: center;
  justify-content: space-around;
  padding: 20px 0;
}

.view-item {
  text-align: center;
}

.view-value {
  font-size: 36px;
  font-weight: bold;
  color: #409eff;
  line-height: 1.2;
}

.view-label {
  font-size: 14px;
  color: #909399;
  margin-top: 8px;
}

.view-divider {
  width: 1px;
  height: 60px;
  background: #ebeef5;
}

/* 图表 */
.chart {
  height: 300px;
}
</style>
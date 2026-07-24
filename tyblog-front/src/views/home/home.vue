<template>
  <div class="home-page">
    <!-- 头部 -->
    <header class="header">
      <div class="logo" @click="router.go(0)">TYblog</div>
      <nav class="nav">
        <router-link to="/">首页</router-link>
        <router-link to="/category">分类</router-link>
        <router-link to="/tag">标签</router-link>
        <router-link to="/about">关于</router-link>
      </nav>
      <div class="user-info">
        <template v-if="isLogin">
          <span>{{ username }}</span>
          <el-button link @click="logout">退出</el-button>
        </template>
        <el-button v-else link @click="router.push('/login')">
          登录
        </el-button>
      </div>
    </header>

    <!-- 文章列表 -->
    <main class="main">
      <div class="article-list">
        <article
            v-for="item in articleList"
            :key="item.id"
            class="article-card"
            @click="goToDetail(item.id)"
        >
          <div class="article-cover" v-if="item.cover">
            <img :src="getImageUrl(item.cover)" :alt="item.title" />
          </div>
          <div class="article-info">
            <h2 class="article-title">{{ item.title }}</h2>
            <p class="article-summary">{{ item.summary }}</p>
            <div class="article-meta">
              <span class="category">{{ item.categoryName || '分类 ' + item.categoryId }}</span>
              <span class="views">
                <el-icon><View /></el-icon> {{ item.viewCount }}
              </span>
              <span class="date">{{ formatDate(item.createTime) }}</span>
            </div>
          </div>
        </article>
      </div>

      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
            v-model:current-page="query.pageNum"
            :total="total"
            @current-change="fetchList"
            layout="prev, pager, next"
        />
      </div>
    </main>

    <!-- 底部 -->
    <footer class="footer">
      <p>© 2026 TYblog. Powered by Spring Boot & Vue3.</p>
    </footer>

    <!-- 登录弹窗 -->
    <LoginModal ref="loginModal" @success="onLoginSuccess" />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
//import axios from 'axios'
import request from '@/utils/request'
import { View } from '@element-plus/icons-vue'
import LoginModal from '@/components/LoginModal.vue'
import { useRoute } from 'vue-router'

const router = useRouter()
const articleList = ref([])
const total = ref(0)
const isLogin = ref(false)
const username = ref('')
const loginModal = ref()
const route = useRoute()

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  status: 1,
  categoryId: null,  // ← 新增
  tagId: null        //
})

const getImageUrl = (url) => {
  if (!url) return ''
  if (url.startsWith('http')) return url
  return 'http://localhost:8080' + (url.startsWith('/') ? url : '/' + url)
}

const formatDate = (date) => {
  return date ? new Date(date).toLocaleDateString('zh-CN') : ''
}

const checkLogin = () => {
  const token = localStorage.getItem('token')
  const user = localStorage.getItem('username')
  if (token && user) {
    isLogin.value = true
    username.value = user
  }
}

const openLogin = () => {
  loginModal.value.open()
}

const onLoginSuccess = () => {
  checkLogin()
}

const logout = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('username')
  localStorage.removeItem('role')
  isLogin.value = false
  username.value = ''
}

const fetchList = async () => {
  /*const res = await axios.get('http://localhost:8080/article/list', { params: query })
  articleList.value = res.data.data.records
  total.value = res.data.data.total*/
  const res = await request.get('/article/list', { params: query })
  articleList.value = res.records
  total.value = res.total
}

const goToDetail = (id) => {
  router.push(`/article/${id}`)
}

onMounted(() => {
  query.categoryId = route.query.categoryId ? Number(route.query.categoryId) : null
  query.tagId = route.query.tagId ? Number(route.query.tagId) : null  // ← 新增
  checkLogin()
  fetchList()
})
</script>

<style scoped>
.home-page {
  min-height: 100vh;
  background: #f5f5f5;
}

.header {
  background: #fff;
  padding: 20px 40px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
  position: sticky;
  top: 0;
  z-index: 100;
}

.logo {
  font-size: 24px;
  font-weight: bold;
  color: #333;
  cursor: pointer;
}

.nav a {
  margin-left: 30px;
  color: #666;
  text-decoration: none;
  font-size: 16px;
}

.nav a:hover {
  color: #409eff;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.main {
  max-width: 1200px;
  margin: 40px auto;
  padding: 0 20px;
}

.article-list {
  display: grid;
  gap: 20px;
}

.article-card {
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.3s, box-shadow 0.3s;
  display: flex;
}

.article-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0,0,0,0.1);
}

.article-cover {
  width: 280px;
  height: 180px;
  flex-shrink: 0;
}

.article-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.article-info {
  padding: 24px;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.article-title {
  margin: 0 0 12px;
  font-size: 20px;
  color: #333;
}

.article-summary {
  color: #666;
  line-height: 1.6;
  flex: 1;
  margin: 0;
}

.article-meta {
  margin-top: 16px;
  color: #999;
  font-size: 14px;
}

.article-meta span {
  margin-right: 20px;
}

.pagination {
  margin-top: 40px;
  display: flex;
  justify-content: center;
}

.footer {
  text-align: center;
  padding: 40px;
  color: #999;
  background: #fff;
  margin-top: 60px;
}
</style>
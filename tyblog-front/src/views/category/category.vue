<template>
  <div class="category-page">
    <!-- 头部 -->
    <header class="header">
      <div class="logo" @click="router.push('/')">TYblog</div>
      <nav class="nav">
        <router-link to="/">首页</router-link>
        <router-link to="/category">分类</router-link>
        <router-link to="/tag">标签</router-link>
        <router-link to="/about">关于</router-link>
      </nav>
    </header>

    <!-- 分类列表 -->
    <main class="main">
      <h1 class="page-title">文章分类</h1>
      <div class="category-list">
        <div
            v-for="item in categoryList"
            :key="item.id"
            class="category-card"
            @click="goToCategory(item.id)"
        >
          <h3>{{ item.name }}</h3>
          <p>{{ item.description || '暂无描述' }}</p>
        </div>
      </div>
    </main>

    <footer class="footer">
      <p>© 2026 TYblog. Powered by Spring Boot & Vue3.</p>
    </footer>
  </div>
</template>

<script setup>
import {ref, onMounted} from 'vue'
import {useRouter} from 'vue-router'
//import axios from 'axios'
import request from '@/utils/request'

const router = useRouter()
const categoryList = ref([])

const fetchCategoryList = async () => {
  /*const res = await axios.get('http://localhost:8080/category/list')
  categoryList.value = res.data.data*/
  const res = await request.get(`/category/list`)
  categoryList.value = res
}

const goToCategory = (categoryId) => {
  router.push(`/?categoryId=${categoryId}`)
}

onMounted(fetchCategoryList)
</script>

<style scoped>
.category-page {
  min-height: 100vh;
  background: #f5f5f5;
}

.header {
  background: #fff;
  padding: 20px 40px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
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
}

.nav a:hover {
  color: #409eff;
}

.main {
  max-width: 1200px;
  margin: 40px auto;
  padding: 0 20px;
}

.page-title {
  text-align: center;
  margin-bottom: 40px;
  color: #333;
}

.category-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

.category-card {
  background: #fff;
  padding: 30px;
  border-radius: 8px;
  cursor: pointer;
  transition: transform 0.3s, box-shadow 0.3s;
}

.category-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
}

.category-card h3 {
  margin: 0 0 10px;
  color: #333;
}

.category-card p {
  margin: 0;
  color: #999;
  font-size: 14px;
}

.footer {
  text-align: center;
  padding: 40px;
  color: #999;
  background: #fff;
  margin-top: 60px;
}
</style>
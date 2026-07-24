<template>
  <div class="tag-page">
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

    <!-- 标签云 -->
    <main class="main">
      <h1 class="page-title">标签云</h1>
      <div class="tag-cloud">
        <span
            v-for="item in tagList"
            :key="item.id"
            class="tag-item"
            :style="{ backgroundColor: item.color, color: '#fff' }"
            @click="goToTag(item.id)"
        >
          {{ item.name }}
        </span>
      </div>
    </main>

    <footer class="footer">
      <p>© 2026 TYblog. Powered by Spring Boot & Vue3.</p>
    </footer>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
//import axios from 'axios'
import request from '@/utils/request'

const router = useRouter()
const tagList = ref([])

const fetchTagList = async () => {
  /*const res = await axios.get('http://localhost:8080/tag/list')
  tagList.value = res.data.data*/
  const res = await request.get(`/tag/list`)
  tagList.value = res
}

const goToTag = (tagId) => {
  // 暂时跳转到首页，后续可按标签筛选
  router.push(`/?tagId=${tagId}`)
}

onMounted(fetchTagList)
</script>

<style scoped>
.tag-page {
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

.tag-cloud {
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
  justify-content: center;
}

.tag-item {
  padding: 10px 20px;
  border-radius: 20px;
  cursor: pointer;
  font-size: 14px;
  transition: transform 0.3s;
}

.tag-item:hover {
  transform: scale(1.1);
}

.footer {
  text-align: center;
  padding: 40px;
  color: #999;
  background: #fff;
  margin-top: 60px;
}
</style>
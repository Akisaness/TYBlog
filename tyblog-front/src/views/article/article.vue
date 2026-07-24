<template>
  <div class="article-page">
    <!-- 头部 -->
    <header class="header">
      <div class="logo" @click="router.push('/')">TYblog</div>
      <div class="user-info">
        <template v-if="isLogin">
          <span>欢迎，{{ username }}</span>
          <el-button link @click="logout">退出</el-button>
        </template>
        <el-button v-else link @click="router.push('/login')">
          登录 / 注册
        </el-button>
      </div>
    </header>

    <!-- 文章内容 -->
    <main class="main" v-if="article">
      <article class="article-content">
        <h1 class="title">{{ article.title }}</h1>
        <div class="meta">
          <span>{{ formatDate(article.createTime) }}</span>
          <span>{{ article.categoryName || '分类 ' + article.categoryId }}</span>
          <span>浏览 {{ article.viewCount }}</span>
        </div>
        <div class="tags" v-if="article.tagList && article.tagList.length">
          <el-tag
              v-for="tag in article.tagList"
              :key="tag.id"
              :color="tag.color"
              effect="dark"
              size="small"
              style="margin-right: 8px"
          >
            {{ tag.name }}
          </el-tag>
        </div>
        <div class="cover" v-if="article.cover">
          <img :src="getImageUrl(article.cover)" :alt="article.title" />
        </div>
        <div class="content" v-html="renderMarkdown(article.content)"></div>
      </article>

      <!-- 评论区 -->
      <section class="comments">
        <h3>评论</h3>

        <!-- 发表评论 -->
        <div class="comment-form">
          <template v-if="isLogin">
            <p class="comment-user">
              发表评论（{{ username }}）
              <span v-if="replyTo" class="reply-info">
          回复：{{ replyTo.nickname }}
          <el-button link @click="cancelReply">取消</el-button>
        </span>
            </p>
            <el-input
                v-model="commentForm.content"
                type="textarea"
                :rows="3"
                placeholder="写下你的评论..."
            />
            <el-button type="primary" @click="submitComment" style="margin-top: 10px">
              {{ replyTo ? '回复' : '发表评论' }}
            </el-button>
          </template>
          <el-button v-else type="primary" @click="openLogin">
            登录后评论
          </el-button>
        </div>

        <!-- 评论列表（树形） -->
        <div class="comment-list" v-if="commentList.length">
          <CommentTree
              :comments="commentList"
              :is-login="isLogin"
              @reply="setReply"
          />
        </div>
        <div v-else class="no-comment">
          暂无评论，快来抢沙发吧~
        </div>
      </section>
    </main>

    <!-- 登录弹窗 -->
    <LoginModal ref="loginModal" @success="onLoginSuccess" />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
//import axios from 'axios'
import request from '@/utils/request'
import MarkdownIt from 'markdown-it'
import hljs from 'highlight.js'
import 'highlight.js/styles/github.css'
import LoginModal from '@/components/LoginModal.vue'
import CommentTree from '@/components/CommentTree.vue'

const route = useRoute()
const router = useRouter()
const article = ref(null)
const commentList = ref([])
const isLogin = ref(false)
const username = ref('')
const loginModal = ref()
const replyTo = ref(null)  // 当前回复的评论

const commentForm = ref({
  articleId: route.params.id,
  nickname: '',
  email: '',
  content: '',
  parentId: 0
})

const md = new MarkdownIt({
  highlight: function (str, lang) {
    if (lang && hljs.getLanguage(lang)) {
      return hljs.highlight(str, { language: lang }).value
    }
    return ''
  }
})

const getImageUrl = (url) => {
  if (!url) return ''
  if (url.startsWith('http')) return url
  return 'http://localhost:8080' + (url.startsWith('/') ? url : '/' + url)
}

const formatDate = (date) => {
  return date ? new Date(date).toLocaleString('zh-CN') : ''
}

const renderMarkdown = (content) => {
  return md.render(content || '')
}

const checkLogin = () => {
  const token = localStorage.getItem('token')
  const user = localStorage.getItem('username')
  if (token && user) {
    isLogin.value = true
    username.value = user
    commentForm.value.nickname = user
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

const fetchArticle = async () => {
  /*const res = await axios.get(`http://localhost:8080/article/detail/${route.params.id}`)
  article.value = res.data.data*/
  const res = await request.get(`/article/detail/${route.params.id}`)
  article.value = res
}

const fetchComments = async () => {
  /*const res = await axios.get(`http://localhost:8080/comment/list/${route.params.id}`)
  commentList.value = res.data.data*/
  const res = await request.get(`/comment/list/${route.params.id}`)
  commentList.value = res
}

const setReply = (comment) => {
  replyTo.value = comment
  commentForm.value.parentId = comment.id
}

const cancelReply = () => {
  replyTo.value = null
  commentForm.value.parentId = 0
}

const submitComment = async () => {
  if (!commentForm.value.content.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }

  await request.post('/comment', commentForm.value)
  ElMessage.success(replyTo.value ? '回复成功' : '评论成功')
  commentForm.value.content = ''
  cancelReply()
  fetchComments()
}

onMounted(() => {
  checkLogin()
  fetchArticle()
  fetchComments()
})
</script>

<style scoped>
.article-page {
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
  max-width: 800px;
  margin: 40px auto;
  padding: 0 20px;
}

.article-content {
  background: #fff;
  padding: 40px;
  border-radius: 8px;
  margin-bottom: 20px;
}

.title {
  font-size: 32px;
  margin: 0 0 20px;
  color: #333;
}

.meta {
  color: #999;
  margin-bottom: 20px;
}

.meta span {
  margin-right: 20px;
}

.cover img {
  width: 100%;
  border-radius: 8px;
  margin-bottom: 20px;
}

.content {
  line-height: 1.8;
  color: #333;
}

.content :deep(h1),
.content :deep(h2),
.content :deep(h3) {
  margin-top: 30px;
  margin-bottom: 15px;
}

.content :deep(p) {
  margin-bottom: 15px;
}

.content :deep(pre) {
  background: #f6f8fa;
  padding: 16px;
  border-radius: 8px;
  overflow-x: auto;
}

.content :deep(code) {
  font-family: 'Courier New', monospace;
}

.comments {
  background: #fff;
  padding: 40px;
  border-radius: 8px;
}

.comment-form {
  margin-bottom: 30px;
  padding-bottom: 30px;
  border-bottom: 1px solid #eee;
}

.comment-user {
  color: #666;
  margin-bottom: 10px;
}

.comment-item {
  padding: 20px 0;
  border-bottom: 1px solid #eee;
}

.comment-header {
  margin-bottom: 10px;
}

.nickname {
  font-weight: bold;
  color: #333;
  margin-right: 10px;
}

.time {
  color: #999;
  font-size: 14px;
}

.comment-content {
  color: #666;
  line-height: 1.6;
  margin: 0;
}
</style>
<template>
  <div class="login-page">
    <div class="login-box">
      <div class="logo" @click="router.push('/')">TYblog</div>
      <h2 class="title">{{ isLogin ? '用户登录' : '用户注册' }}</h2>

      <el-form :model="form" :rules="rules" ref="formRef" class="form">
        <el-form-item prop="username">
          <el-input
              v-model="form.username"
              placeholder="用户名"
              :prefix-icon="User"
              size="large"
          />
        </el-form-item>
        <el-form-item prop="password">
          <el-input
              v-model="form.password"
              type="password"
              placeholder="密码"
              :prefix-icon="Lock"
              size="large"
              @keyup.enter="handleSubmit"
          />
        </el-form-item>
        <el-form-item v-if="!isLogin" prop="confirmPassword">
          <el-input
              v-model="form.confirmPassword"
              type="password"
              placeholder="确认密码"
              :prefix-icon="Lock"
              size="large"
          />
        </el-form-item>
      </el-form>

      <el-button
          type="primary"
          size="large"
          class="submit-btn"
          :loading="loading"
          @click="handleSubmit"
      >
        {{ isLogin ? '登 录' : '注 册' }}
      </el-button>

      <div class="toggle">
        <el-button link @click="toggleMode">
          {{ isLogin ? '没有账号？去注册' : '已有账号？去登录' }}
        </el-button>
      </div>

      <div class="back">
        <el-button link @click="router.push('/')">
          <el-icon><ArrowLeft /></el-icon>
          返回首页
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { User, Lock, ArrowLeft } from '@element-plus/icons-vue'
//import axios from 'axios'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'

const router = useRouter()
const formRef = ref()
const loading = ref(false)
const isLogin = ref(true)

const form = reactive({
  username: '',
  password: '',
  confirmPassword: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  confirmPassword: [{
    validator: (rule, value, callback) => {
      if (!isLogin.value && value !== form.password) {
        callback(new Error('两次密码不一致'))
      } else {
        callback()
      }
    },
    trigger: 'blur'
  }]
}

const toggleMode = () => {
  isLogin.value = !isLogin.value
  form.username = ''
  form.password = ''
  form.confirmPassword = ''
}

const handleSubmit = async () => {
  await formRef.value.validate()
  loading.value = true
  try {
    if (isLogin.value) {
      // 登录
      /*const res = await axios.post('http://localhost:8080/user/login', */
      const res = await request.post('/user/login',{
        username: form.username,
        password: form.password
      })
      const data = res.data.data
      localStorage.setItem('token', data.token)
      localStorage.setItem('username', form.username)
      localStorage.setItem('role', data.role)
      ElMessage.success('登录成功')
      router.push('/')
    } else {
      // 注册
      /*await axios.post('http://localhost:8080/user/register',*/
      const res = await request.post('/user/register',{
        username: form.username,
        password: form.password
      })
      ElMessage.success('注册成功，请登录')
      isLogin.value = true
    }
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '操作失败')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.login-box {
  width: 420px;
  padding: 40px;
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 20px 60px rgba(0,0,0,0.3);
}

.logo {
  text-align: center;
  font-size: 28px;
  font-weight: bold;
  color: #409eff;
  margin-bottom: 10px;
  cursor: pointer;
}

.title {
  text-align: center;
  font-size: 24px;
  color: #333;
  margin-bottom: 30px;
}

.form {
  margin-bottom: 20px;
}

.submit-btn {
  width: 100%;
  font-size: 16px;
}

.toggle {
  text-align: center;
  margin-top: 20px;
}

.back {
  text-align: center;
  margin-top: 15px;
}
</style>
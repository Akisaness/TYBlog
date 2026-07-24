<template>
  <el-dialog
      v-model="visible"
      :title="isLogin ? '用户登录' : '用户注册'"
      width="400px"
      :close-on-click-modal="false"
  >
    <el-form :model="form" :rules="rules" ref="formRef">
      <el-form-item prop="username">
        <el-input v-model="form.username" placeholder="用户名" prefix-icon="User" />
      </el-form-item>
      <el-form-item prop="password">
        <el-input v-model="form.password" type="password" placeholder="密码" prefix-icon="Lock" />
      </el-form-item>
      <el-form-item v-if="!isLogin" prop="confirmPassword">
        <el-input v-model="form.confirmPassword" type="password" placeholder="确认密码" prefix-icon="Lock" />
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button link @click="toggleMode">
          {{ isLogin ? '没有账号？去注册' : '已有账号？去登录' }}
        </el-button>
        <div>
          <el-button @click="visible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit" :loading="loading">
            {{ isLogin ? '登录' : '注册' }}
          </el-button>
        </div>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive } from 'vue'
//import axios from 'axios'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'

const visible = ref(false)
const isLogin = ref(true)
const loading = ref(false)
const formRef = ref()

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

const open = () => {
  visible.value = true
  isLogin.value = true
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
      /*const res = await axios.post('http://localhost:8080/user/login',*/
      const res = await request.post('/user/login',{
        username: form.username,
        password: form.password
      })
      const data = res.data.data
      localStorage.setItem('token', data.token)
      localStorage.setItem('username', form.username)
      localStorage.setItem('role', data.role)
      ElMessage.success('登录成功')
      visible.value = false
      emit('success')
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

defineExpose({open})
const emit = defineEmits(['success'])
</script>

<style scoped>
.dialog-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
<template>
  <div class="article-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="title-section">
        <h2 class="page-title">文章管理</h2>
        <span class="page-subtitle">共 {{ total }} 篇文章</span>
      </div>
      <el-button type="primary" size="large" @click="handleAdd">
        <el-icon><Plus /></el-icon>
        新增文章
      </el-button>
    </div>

    <!-- 搜索栏 -->
    <el-card class="search-card" shadow="never">
      <el-form :model="query" inline class="search-form">
        <el-form-item label="关键词">
          <el-input
              v-model="query.keyword"
              placeholder="搜索标题"
              clearable
              prefix-icon="Search"
              style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="分类">
          <el-select
              v-model="query.categoryId"
              placeholder="全部分类"
              clearable
              style="width: 140px"
          >
            <el-option
                v-for="item in categoryOptions"
                :key="item.id"
                :label="item.name"
                :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select
              v-model="query.status"
              placeholder="全部状态"
              clearable
              style="width: 140px"
          >
            <el-option label="草稿" :value="0" />
            <el-option label="已发布" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchList">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="resetQuery">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 数据表格 -->
    <el-card class="table-card" shadow="never">
      <el-table
          :data="articleList"
          v-loading="loading"
          stripe
          border
          highlight-current-row
      >
        <el-table-column type="index" label="序号" width="70" align="center" />
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">
            <div class="article-title">
              <el-icon v-if="row.isTop === 1" class="top-icon"><Top /></el-icon>
              <span>{{ row.title }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="categoryId" label="分类" width="120" align="center">
          <template #default="{ row }">
            <el-tag size="small" effect="plain">{{ getCategoryName(row.categoryId) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="viewCount" label="浏览量" width="100" align="center">
          <template #default="{ row }">
            <el-icon><View /></el-icon>
            {{ row.viewCount }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag
                :type="row.status === 1 ? 'success' : 'info'"
                effect="dark"
                size="small"
            >
              {{ row.status === 1 ? '已发布' : '草稿' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" align="center">
          <template #default="{ row }">
            <el-icon><Clock /></el-icon>
            {{ formatDate(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" align="center" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" plain @click="handleEdit(row)">
              <el-icon><Edit /></el-icon>
              编辑
            </el-button>
            <el-button size="small" type="danger" plain @click="handleDelete(row.id)">
              <el-icon><Delete /></el-icon>
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrapper">
        <el-pagination
            v-model:current-page="query.pageNum"
            v-model:page-size="query.pageSize"
            :total="total"
            :page-sizes="[10, 20, 50]"
            @current-change="fetchList"
            @size-change="fetchList"
            layout="total, sizes, prev, pager, next, jumper"
        />
      </div>
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <el-dialog
        v-model="dialogVisible"
        :title="dialogTitle"
        width="850px"
        destroy-on-close
        class="article-dialog"
    >
      <el-form :model="form" :rules="formRules" ref="formRef" label-width="90px">
        <el-form-item label="文章标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入标题" maxlength="200" show-word-limit />
        </el-form-item>
        <el-form-item label="文章摘要">
          <el-input
              v-model="form.summary"
              type="textarea"
              :rows="3"
              placeholder="请输入摘要"
              maxlength="500"
              show-word-limit
          />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="16">
            <el-form-item label="文章内容" prop="content">
              <el-input
                  v-model="form.content"
                  type="textarea"
                  :rows="12"
                  placeholder="支持 Markdown 格式"
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="封面图片">
              <el-upload
                  class="cover-uploader"
                  action="http://localhost:8080/file/upload"
                  :show-file-list="false"
                  :on-success="handleUploadSuccess"
                  :before-upload="beforeUpload"
              >
                <img v-if="form.cover" :src="getImageUrl(form.cover)" class="cover-image" />
                <el-icon v-else class="cover-uploader-icon"><Plus /></el-icon>
              </el-upload>
              <el-input v-model="form.cover" placeholder="或输入图片URL" style="margin-top: 10px" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-col :span="8">
          <el-form-item label="标签">
            <el-select
                v-model="form.tagIds"
                multiple
                style="width: 100%"
                placeholder="选择标签"
            >
              <el-option
                  v-for="item in tagOptions"
                  :key="item.id"
                  :label="item.name"
                  :value="item.id"
              />
            </el-select>
          </el-form-item>
        </el-col>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="分类">
              <el-select v-model="form.categoryId" style="width: 100%">
                <el-option
                    v-for="item in categoryOptions"
                    :key="item.id"
                    :label="item.name"
                    :value="item.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="发布状态">
              <el-switch
                  v-model="form.status"
                  :active-value="1"
                  :inactive-value="0"
                  active-text="已发布"
                  inactive-text="草稿"
                  inline-prompt
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="是否置顶">
              <el-switch
                  v-model="form.isTop"
                  :active-value="1"
                  :inactive-value="0"
                  active-text="置顶"
                  inactive-text="普通"
                  inline-prompt
              />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import request from '@/utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh, Top, View, Clock, Edit, Delete } from '@element-plus/icons-vue'

const loading = ref(false)
const submitLoading = ref(false)
const articleList = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref()
const categoryOptions = ref([])
const tagOptions = ref([])

const fetchTagList = async () => {
  try {
    const res = await request.get('/tag/list')
    tagOptions.value = res
  } catch (error) {
    console.error(error)
  }
}

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  categoryId: null,
  status: null
})

const form = reactive({
  id: null,
  title: '',
  summary: '',
  content: '',
  cover: '',
  categoryId: 1,
  status: 0,
  isTop: 0
})

const formRules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入内容', trigger: 'blur' }]
}

const formatDate = (date) => {
  return date ? new Date(date).toLocaleString('zh-CN') : '-'
}

const getCategoryName = (categoryId) => {
  const category = categoryOptions.value.find(item => item.id === categoryId)
  return category ? category.name : '未知分类'
}

const resetForm = () => {
  form.id = null
  form.title = ''
  form.summary = ''
  form.content = ''
  form.cover = ''
  form.categoryId = categoryOptions.value[0]?.id || 1
  form.status = 0
  form.isTop = 0
  form.tagIds = []
}

// 文件上传相关方法
const handleUploadSuccess = (res) => {
  form.cover = res.data.url
  ElMessage.success('上传成功')
}

const beforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isImage) {
    ElMessage.error('只能上传图片文件')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB')
    return false
  }
  return true
}

const getImageUrl = (url) => {
  if (!url) return ''
  if (url.startsWith('http')) {
    return url
  }
  return 'http://localhost:8080' + (url.startsWith('/') ? url : '/' + url)
}

const fetchCategoryList = async () => {
  try {
    const res = await request.get('/category/list')
    categoryOptions.value = res
  } catch (error) {
    console.error(error)
  }
}

const fetchList = async () => {
  loading.value = true
  try {
    const res = await request.get('/article/list', { params: query })
    articleList.value = res.records
    total.value = res.total
  } finally {
    loading.value = false
  }
}

const resetQuery = () => {
  query.keyword = ''
  query.categoryId = null
  query.status = null
  query.pageNum = 1
  fetchList()
}

const handleAdd = () => {
  resetForm()
  dialogTitle.value = '新增文章'
  dialogVisible.value = true
}

const handleEdit = (row) => {
  resetForm()
  Object.assign(form, row)
  form.status = Number(row.status)
  form.isTop = Number(row.isTop)
  form.categoryId = Number(row.categoryId)
  // 如果有 tagList，提取 tagIds
  form.tagIds = row.tagList ? row.tagList.map(t => t.id) : []
  dialogTitle.value = '编辑文章'
  dialogVisible.value = true
}

const handleSubmit = async () => {
  await formRef.value.validate()
  submitLoading.value = true
  try {
    if (form.id) {
      await request.put('/article', form)
      ElMessage.success('修改成功')
    } else {
      await request.post('/article', form)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    fetchList()
  } finally {
    submitLoading.value = false
  }
}

const handleDelete = async (id) => {
  await ElMessageBox.confirm('确认删除该文章？', '提示', { type: 'warning' })
  await request.delete(`/article/${id}`)
  ElMessage.success('删除成功')
  fetchList()
}

onMounted(() => {
  fetchCategoryList()
  fetchTagList()
  fetchList()
})
</script>

<style scoped>
.article-page {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.title-section {
  display: flex;
  align-items: baseline;
  gap: 12px;
}

.page-title {
  margin: 0;
  font-size: 24px;
  font-weight: 600;
  color: #303133;
}

.page-subtitle {
  color: #909399;
  font-size: 14px;
}

.search-card {
  margin-bottom: 20px;
}

.search-form {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
}

.table-card {
  margin-bottom: 20px;
}

.article-title {
  display: flex;
  align-items: center;
  gap: 6px;
}

.top-icon {
  color: #f56c6c;
  font-size: 16px;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}

.cover-uploader {
  border: 1px dashed #dcdfe6;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: all 0.3s;
  width: 100%;
  height: 160px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.cover-uploader:hover {
  border-color: #409eff;
}

.cover-uploader-icon {
  font-size: 28px;
  color: #8c939d;
}

.cover-image {
  width: 100%;
  height: 160px;
  object-fit: cover;
  display: block;
}

:deep(.article-dialog .el-dialog__body) {
  padding: 20px 30px 10px;
}
</style>
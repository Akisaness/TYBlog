<template>
  <div class="comment-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="title-section">
        <h2 class="page-title">评论管理</h2>
        <span class="page-subtitle">共 {{ total }} 条评论</span>
      </div>
    </div>

    <!-- 搜索栏 -->
    <el-card class="search-card" shadow="never">
      <el-form :model="query" inline class="search-form">
        <el-form-item label="文章ID">
          <el-input-number v-model="query.articleId" :min="1" placeholder="文章ID" style="width: 150px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 140px">
            <el-option label="待审核" :value="0" />
            <el-option label="已通过" :value="1" />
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
          :data="commentList"
          v-loading="loading"
          stripe
          border
          highlight-current-row
      >
        <el-table-column type="index" label="序号" width="70" align="center" />
        <el-table-column prop="articleId" label="文章ID" width="100" align="center" />
        <el-table-column prop="nickname" label="评论者" width="120" />
        <el-table-column prop="email" label="邮箱" width="180" show-overflow-tooltip />
        <el-table-column prop="content" label="评论内容" min-width="250" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag
                :type="row.status === 1 ? 'success' : 'warning'"
                effect="dark"
                size="small"
            >
              {{ row.status === 1 ? '已通过' : '待审核' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="评论时间" width="180" align="center">
          <template #default="{ row }">
            {{ formatDate(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" align="center" fixed="right">
          <template #default="{ row }">
            <el-button
                v-if="row.status === 0"
                size="small"
                type="success"
                plain
                @click="handleAudit(row.id, 1)"
            >
              <el-icon><Check /></el-icon>
              通过
            </el-button>
            <el-button
                v-if="row.status === 1"
                size="small"
                type="warning"
                plain
                @click="handleAudit(row.id, 0)"
            >
              <el-icon><Close /></el-icon>
              驳回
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import request from '@/utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Check, Close, Delete } from '@element-plus/icons-vue'

const loading = ref(false)
const commentList = ref([])
const total = ref(0)

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  articleId: null,
  status: null
})

const formatDate = (date) => {
  return date ? new Date(date).toLocaleString('zh-CN') : '-'
}

const fetchList = async () => {
  loading.value = true
  try {
    const res = await request.get('/comment/list', { params: query })
    commentList.value = res.records
    total.value = res.total
  } finally {
    loading.value = false
  }
}

const resetQuery = () => {
  query.articleId = null
  query.status = null
  query.pageNum = 1
  fetchList()
}

const handleAudit = async (id, status) => {
  const action = status === 1 ? '通过' : '驳回'
  try {
    await request.put(`/comment/audit/${id}?status=${status}`)
    ElMessage.success(`${action}成功`)
    fetchList()
  } catch (error) {
    console.error(error)
  }
}

const handleDelete = async (id) => {
  await ElMessageBox.confirm('确认删除该评论？', '提示', { type: 'warning' })
  await request.delete(`/comment/${id}`)
  ElMessage.success('删除成功')
  fetchList()
}

onMounted(fetchList)
</script>

<style scoped>
.comment-page {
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

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}
</style>
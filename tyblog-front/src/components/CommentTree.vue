<template>
  <div class="comment-tree">
    <div
        v-for="item in comments"
        :key="item.id"
        class="comment-node"
    >
      <div class="comment-header">
        <span class="nickname">{{ item.nickname }}</span>
        <span class="time">{{ formatDate(item.createTime) }}</span>
      </div>
      <p class="comment-content">{{ item.content }}</p>

      <!-- 回复按钮 -->
      <el-button
          v-if="isLogin"
          link
          type="primary"
          size="small"
          @click="$emit('reply', item)"
      >
        回复
      </el-button>

      <!-- 递归渲染子评论 -->
      <div v-if="item.children && item.children.length" class="children">
        <CommentTree :comments="item.children" />
      </div>
    </div>
  </div>
</template>

<script setup>
defineProps({
  comments: {
    type: Array,
    default: () => []
  }
})

const formatDate = (date) => {
  return date ? new Date(date).toLocaleString('zh-CN') : ''
}
</script>

<style scoped>
.comment-tree {
  width: 100%;
}

.comment-node {
  padding: 16px 0;
  border-bottom: 1px solid #eee;
}

.comment-header {
  margin-bottom: 8px;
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
  margin: 0 0 12px;
}

.children {
  margin-left: 40px;
  margin-top: 12px;
  padding-left: 16px;
  border-left: 2px solid #e0e0e0;
}

.children .comment-node {
  border-bottom: none;
  padding: 12px 0;
}

.children .comment-node:last-child {
  padding-bottom: 0;
}
</style>
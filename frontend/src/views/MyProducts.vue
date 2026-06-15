<template>
  <div class="page-wrap">
    <div class="page-card">
      <h2 class="page-heading">我的发布</h2>
      <el-table :data="products" v-loading="loading" empty-text="还没有发布过商品" stripe class="full-table">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="title" label="商品标题" min-width="200" show-overflow-tooltip />
        <el-table-column label="价格" width="110">
          <template #default="{ row }"><span class="price-cell">¥{{ row.price }}</span></template>
        </el-table-column>
        <el-table-column prop="category" label="分类" width="100" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '在售' : '已售' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="发布时间" width="120">
          <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="160">
          <template #default="{ row }">
            <el-button type="primary" link @click="$router.push(`/product/${row.id}`)">查看</el-button>
            <el-button v-if="row.status === 1" type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '../api'

const products = ref([])
const loading = ref(false)

onMounted(() => loadProducts())

async function loadProducts() {
  loading.value = true
  try {
    const res = await api.getMyProducts()
    if (res.data.code === 200) products.value = res.data.data
  } finally { loading.value = false }
}

async function handleDelete(row) {
  try { await ElMessageBox.confirm(`确认删除「${row.title}」？`, '确认删除', { type: 'warning' }) }
  catch { return }
  try {
    const res = await api.deleteProduct(row.id)
    if (res.data.code === 200) { ElMessage.success('删除成功'); loadProducts() }
    else { ElMessage.error(res.data.message) }
  } catch { ElMessage.error('删除失败') }
}

function formatTime(time) {
  if (!time) return ''
  return time.substring(0, 10)
}
</script>

<style scoped>
.page-wrap { min-height: calc(100vh - 64px); padding: 20px; }
.page-card { background: #fff; border-radius: 20px; padding: 28px 36px; box-shadow: 0 2px 16px rgba(0,0,0,0.06); }
.page-heading { font-size: 26px; font-weight: 700; color: #333; margin-bottom: 20px; }
.price-cell { color: #f56c6c; font-weight: 700; font-size: 15px; }
.full-table { width: 100%; font-size: 15px; }
.full-table :deep(.el-table__header th) { font-size: 15px !important; font-weight: 600 !important; }
</style>

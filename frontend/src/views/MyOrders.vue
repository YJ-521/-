<template>
  <div class="page-wrap">
    <div class="page-card">
      <h2 class="page-heading">我的订单</h2>

      <el-tabs v-model="activeTab" @tab-change="loadOrders" class="order-tabs">
        <el-tab-pane label="我买到的" name="buy" />
        <el-tab-pane label="我卖出的" name="sell" />
      </el-tabs>

      <el-table :data="orders" v-loading="loading" empty-text="暂无订单" stripe class="full-table">
        <el-table-column prop="id" label="订单号" width="80" />
        <el-table-column prop="productId" label="商品ID" width="80" />
        <el-table-column label="角色" width="80">
          <template #default>
            <el-tag :type="activeTab === 'buy' ? 'primary' : 'warning'" size="small">
              {{ activeTab === 'buy' ? '买家' : '卖家' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="下单时间" width="170">
          <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" min-width="200">
          <template #default="{ row }">
            <template v-if="activeTab === 'buy'">
              <el-button v-if="row.status === 1" type="danger" size="small" @click="updateStatus(row.id, 0)">取消订单</el-button>
              <el-button v-if="row.status === 2" type="success" size="small" @click="updateStatus(row.id, 3)">确认收货</el-button>
            </template>
            <template v-if="activeTab === 'sell'">
              <el-button v-if="row.status === 1" type="primary" size="small" @click="updateStatus(row.id, 2)">确认发货</el-button>
            </template>
            <span v-if="row.status === 3" style="color:#67c23a;font-weight:500">✓ 交易完成</span>
            <span v-if="row.status === 0" style="color:#999">已取消</span>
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

const orders = ref([])
const loading = ref(false)
const activeTab = ref('buy')

onMounted(() => loadOrders())

async function loadOrders() {
  loading.value = true
  try {
    const method = activeTab.value === 'buy' ? api.getMyBuyOrders : api.getMySellOrders
    const res = await method()
    if (res.data.code === 200) orders.value = res.data.data
  } finally { loading.value = false }
}

async function updateStatus(orderId, status) {
  const texts = { 0: '取消订单', 2: '确认发货', 3: '确认收货' }
  try { await ElMessageBox.confirm(`确认${texts[status]}？`, '操作确认', { type: 'warning' }) }
  catch { return }
  try {
    const res = await api.updateOrderStatus(orderId, status)
    if (res.data.code === 200) { ElMessage.success(res.data.message); loadOrders() }
    else { ElMessage.error(res.data.message) }
  } catch { ElMessage.error('操作失败') }
}

function statusText(s) { return { 0:'已取消', 1:'待发货', 2:'已发货', 3:'已完成' }[s] || '未知' }
function statusType(s) { return { 0:'info', 1:'warning', 2:'primary', 3:'success' }[s] || 'info' }
function formatTime(t) { if(!t) return ''; return t.substring(0,16).replace('T',' ') }
</script>

<style scoped>
.page-wrap { min-height: calc(100vh - 64px); padding: 20px; }
.page-card { background: #fff; border-radius: 20px; padding: 28px 36px; box-shadow: 0 2px 16px rgba(0,0,0,0.06); }
.page-heading { font-size: 26px; font-weight: 700; color: #333; margin-bottom: 12px; }
.order-tabs { margin-bottom: 16px; }
.order-tabs :deep(.el-tabs__item) { font-size: 17px !important; font-weight: 500 !important; }
.full-table { width: 100%; font-size: 15px; }
.full-table :deep(.el-table__header th) { font-size: 15px !important; font-weight: 600 !important; }
</style>

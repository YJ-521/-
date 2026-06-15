<template>
  <div class="home">
    <!-- 搜索与筛选栏 — 全宽 -->
    <div class="search-bar">
      <div class="search-row">
        <el-input
          v-model="keyword"
          placeholder="搜索你想要的二手商品..."
          size="large"
          clearable
          @keyup.enter="search"
          @clear="search"
          class="search-input"
        >
          <template #prefix><el-icon :size="18"><Search /></el-icon></template>
        </el-input>
        <el-select v-model="category" placeholder="全部分类" size="large" clearable @change="search" class="category-select">
          <el-option label="电子产品" value="电子产品" />
          <el-option label="书籍教材" value="书籍教材" />
          <el-option label="生活用品" value="生活用品" />
          <el-option label="服饰鞋包" value="服饰鞋包" />
          <el-option label="运动器材" value="运动器材" />
          <el-option label="其他" value="其他" />
        </el-select>
        <el-button type="primary" size="large" @click="search" class="search-btn">
          <el-icon :size="18"><Search /></el-icon> 搜索
        </el-button>
      </div>
    </div>

    <!-- 商品网格 — 铺满剩余空间，响应式列数 -->
    <div v-loading="loading" class="product-area">
      <el-empty v-if="!loading && products.length === 0" description="暂无商品，去发布第一个吧！" />

      <div v-else class="product-grid">
        <div
          v-for="item in products"
          :key="item.id"
          class="product-card"
          @click="$router.push(`/product/${item.id}`)"
        >
          <div class="card-img">
            <img
              :src="getFirstImage(item.images)"
              :alt="item.title"
              @error="onImgError($event, item)"
            />
            <div class="card-status" v-if="item.status === 0">已售</div>
          </div>
          <div class="card-body">
            <h3 class="card-title">{{ item.title }}</h3>
            <p class="card-desc">{{ item.description?.substring(0, 40) || '暂无描述' }}...</p>
            <div class="card-footer">
              <span class="card-price">¥<em>{{ item.price }}</em></span>
              <el-tag size="small" type="info">{{ item.category }}</el-tag>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 分页 — 可跳转页码 -->
    <div class="paginator" v-if="total > size">
      <el-pagination
        v-model:current-page="page"
        :page-size="size"
        :total="total"
        :pager-count="7"
        layout="total, sizes, prev, pager, next, jumper"
        :page-sizes="[12, 16, 20, 24]"
        @size-change="onSizeChange"
        @current-change="loadProducts"
        background
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Search } from '@element-plus/icons-vue'
import api from '../api'

const products = ref([])
const loading = ref(false)
const keyword = ref('')
const category = ref('')
const page = ref(1)
const size = ref(16)
const total = ref(0)

onMounted(() => loadProducts())

async function loadProducts() {
  loading.value = true
  try {
    const res = await api.getProductList({
      keyword: keyword.value,
      category: category.value,
      page: page.value,
      size: size.value
    })
    if (res.data.code === 200) {
      products.value = res.data.data.list
      total.value = res.data.data.total
    }
  } finally {
    loading.value = false
  }
}

function search() {
  page.value = 1
  loadProducts()
}

function onSizeChange(newSize) {
  size.value = newSize
  page.value = 1
  loadProducts()
}

function getFirstImage(images) {
  if (!images) return ''
  const list = images.split(',').filter(Boolean)
  return list[0] || ''
}

// 图片加载失败时，生成彩色占位图
const COLORS = ['#667eea','#764ba2','#f093fb','#f5576c','#4facfe','#00f2fe','#43e97b','#fa709a','#fee140','#30cfd0']
function onImgError(e, item) {
  const idx = item.id % COLORS.length
  const c = COLORS[idx]
  const letter = (item.title || '?')[0]
  e.target.src = `data:image/svg+xml,${encodeURIComponent(`<svg xmlns="http://www.w3.org/2000/svg" width="300" height="220"><rect fill="${c}" width="300" height="220"/><text x="150" y="120" text-anchor="middle" fill="white" font-size="48" font-family="sans-serif">${letter}</text><text x="150" y="160" text-anchor="middle" fill="rgba(255,255,255,0.7)" font-size="14" font-family="sans-serif">${item.category||''}</text></svg>`)}`
}

function formatTime(time) {
  if (!time) return ''
  return time.substring(0, 10)
}
</script>

<style scoped>
.home {
  display: flex;
  flex-direction: column;
  height: 100%;
}

/* 搜索栏 — 紧贴导航栏，不加圆角阴影 */
.search-bar {
  background: #fff;
  padding: 20px 28px;
  margin-bottom: 14px;
  border-bottom: 1px solid #eee;
}

.search-row {
  display: flex;
  gap: 14px;
  width: 100%;
  align-items: center;
}

.search-input { flex: 1; }
.search-input :deep(.el-input__wrapper) {
  height: 52px !important;
  padding: 0 16px !important;
}
.search-input :deep(.el-input__inner) {
  font-size: 19px !important;
}

.category-select {
  width: 220px;
  flex-shrink: 0;
}
.category-select :deep(.el-input__wrapper) {
  height: 52px !important;
  padding: 0 16px !important;
}
.category-select :deep(.el-input__inner) {
  font-size: 17px !important;
}
/* 下拉选项面板变大 */
.category-select :deep(.el-select-dropdown__item) {
  font-size: 17px !important;
  padding: 12px 20px !important;
  height: auto !important;
  line-height: 1.6 !important;
}

.search-btn {
  flex-shrink: 0;
  height: 52px;
  min-width: 120px;
  font-size: 18px;
  border-radius: 10px !important;
}

.search-btn {
  flex-shrink: 0;
  height: 48px;
  min-width: 110px;
  font-size: 17px !important;
  border-radius: 10px !important;
}

/* 商品区域 */
.product-area {
  flex: 1;
  min-height: 400px;
}

/* 响应式商品网格 — 自动填充列 */
.product-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: 16px;
}

.product-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.25s;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06);
  display: flex;
  flex-direction: column;
}

.product-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 25px rgba(0,0,0,0.12);
}

.card-img {
  position: relative;
  width: 100%;
  aspect-ratio: 4 / 3;
  overflow: hidden;
  background: #f0f0f0;
}

.card-img img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}

.product-card:hover .card-img img {
  transform: scale(1.05);
}

.card-status {
  position: absolute;
  top: 10px;
  right: 10px;
  background: rgba(0,0,0,0.6);
  color: #fff;
  padding: 2px 10px;
  border-radius: 4px;
  font-size: 13px;
}

.card-body {
  padding: 14px;
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.card-title {
  font-size: 15px;
  font-weight: 600;
  color: #222;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-desc {
  font-size: 13px;
  color: #999;
  line-height: 1.4;
  flex: 1;
}

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 4px;
}

.card-price {
  color: #f56c6c;
  font-size: 14px;
}

.card-price em {
  font-style: normal;
  font-size: 20px;
  font-weight: 700;
}

/* 分页 */
.paginator {
  display: flex;
  justify-content: center;
  padding: 28px 0 20px;
}

.paginator :deep(.el-pagination) {
  --el-pagination-bg-color: #fff;
  --el-pagination-button-bg-color: #fff;
  padding: 8px 16px;
  background: #fff;
  border-radius: 14px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
}

.paginator :deep(.el-pagination .el-pager li.is-active) {
  background: linear-gradient(45deg, rgb(16,137,211), rgb(18,177,209));
  border-radius: 8px;
}
</style>

<style>
/* 全局下拉选项变大 */
.el-select-dropdown__item {
  font-size: 17px !important;
  padding: 12px 20px !important;
  height: auto !important;
  line-height: 1.6 !important;
}
</style>

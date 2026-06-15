<template>
  <div class="detail-page" v-loading="loading">
    <div class="detail-wrap" v-if="product">
      <!-- 左侧大图 -->
      <div class="detail-gallery">
        <div class="main-img">
          <img :src="getFirstImage(product.images)" :alt="product.title"
               @error="onImgError($event, product)" />
          <div class="img-status" v-if="product.status === 0">已售</div>
        </div>
      </div>

      <!-- 右侧信息 -->
      <div class="detail-info">
        <h1 class="d-title">{{ product.title }}</h1>
        <div class="d-price">
          <span class="price-symbol">¥</span>
          <span class="price-num">{{ product.price }}</span>
        </div>

        <div class="d-meta">
          <div class="meta-item">
            <span class="meta-label">分类</span>
            <el-tag size="large" type="info">{{ product.category }}</el-tag>
          </div>
          <div class="meta-item">
            <span class="meta-label">状态</span>
            <el-tag :type="product.status === 1 ? 'success' : 'danger'" size="large">
              {{ product.status === 1 ? '在售' : '已售' }}
            </el-tag>
          </div>
          <div class="meta-item">
            <span class="meta-label">发布时间</span>
            <span>{{ formatTime(product.createTime) }}</span>
          </div>
          <div class="meta-item">
            <span class="meta-label">卖家</span>
            <span class="seller-name">{{ sellerName }}</span>
          </div>
        </div>

        <div class="d-desc">
          <h3>商品描述</h3>
          <p>{{ product.description || '卖家很懒，什么都没写...' }}</p>
        </div>

        <div class="d-actions">
          <template v-if="!isOwner && product.status === 1">
            <button class="buy-btn" @click="handleBuy" :disabled="buying">
              <el-icon :size="20"><ShoppingCart /></el-icon>
              {{ buying ? '处理中...' : '立 即 购 买' }}
            </button>
          </template>
          <template v-else-if="isOwner">
            <el-tag size="large" type="warning">这是您发布的商品</el-tag>
          </template>
          <template v-else>
            <el-tag size="large" type="info">该商品已售出</el-tag>
          </template>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ShoppingCart } from '@element-plus/icons-vue'
import api from '../api'

const route = useRoute()
const router = useRouter()
const product = ref(null)
const loading = ref(false)
const buying = ref(false)
const sellerName = ref('')
const isOwner = ref(false)

onMounted(() => loadDetail())

async function loadDetail() {
  loading.value = true
  try {
    const res = await api.getProductDetail(route.params.id)
    if (res.data.code === 200) {
      product.value = res.data.data
      try {
        const [userRes, meRes] = await Promise.all([
          api.getUserInfo(product.value.userId),
          api.getCurrentUser()
        ])
        if (userRes.data.code === 200) sellerName.value = userRes.data.data.username
        if (meRes.data.code === 200) isOwner.value = meRes.data.data.id === product.value.userId
      } catch(e) {}
    }
  } finally { loading.value = false }
}

async function handleBuy() {
  try {
    const me = await api.getCurrentUser()
    if (me.data.code !== 200) { ElMessage.warning('请先登录'); router.push('/login'); return }
  } catch { ElMessage.warning('请先登录'); router.push('/login'); return }

  try {
    await ElMessageBox.confirm(
      `确认购买「${product.value.title}」？价格 ¥${product.value.price}`,
      '确认下单', { confirmButtonText: '确认购买', cancelButtonText: '再想想', type: 'warning' }
    )
  } catch { return }

  buying.value = true
  try {
    const res = await api.createOrder(product.value.id)
    if (res.data.code === 200) { ElMessage.success('下单成功！'); router.push('/my-orders') }
    else { ElMessage.error(res.data.message) }
  } catch { ElMessage.error('下单失败') }
  finally { buying.value = false }
}

const COLORS = ['#667eea','#764ba2','#f093fb','#f5576c','#4facfe','#00f2fe','#43e97b','#fa709a','#fee140','#30cfd0']
function onImgError(e, item) {
  const c = COLORS[item.id % COLORS.length]
  e.target.src = `data:image/svg+xml,${encodeURIComponent(`<svg xmlns="http://www.w3.org/2000/svg" width="500" height="400"><rect fill="${c}" width="500" height="400"/><text x="250" y="210" text-anchor="middle" fill="white" font-size="72" font-family="sans-serif">${(item.title||'?')[0]}</text><text x="250" y="260" text-anchor="middle" fill="rgba(255,255,255,0.7)" font-size="20" font-family="sans-serif">${item.category||''}</text></svg>`)}`
}

function getFirstImage(images) {
  if (!images) return ''
  return images.split(',').filter(Boolean)[0] || ''
}

function formatTime(time) {
  if (!time) return ''
  return time.substring(0, 10)
}
</script>

<style scoped>
.detail-page {
  min-height: calc(100vh - 88px);
  padding: 20px;
}

.detail-wrap {
  display: flex;
  gap: 30px;
  background: #fff;
  border-radius: 20px;
  padding: 30px;
  box-shadow: 0 2px 16px rgba(0,0,0,0.06);
}

/* 左侧图片 */
.detail-gallery {
  flex: 0 0 45%;
  min-width: 380px;
}

.main-img {
  position: relative;
  width: 100%;
  aspect-ratio: 4/3;
  border-radius: 16px;
  overflow: hidden;
  background: #f5f5f5;
}

.main-img img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.img-status {
  position: absolute;
  top: 16px;
  right: 16px;
  background: rgba(0,0,0,0.65);
  color: #fff;
  padding: 4px 16px;
  border-radius: 6px;
  font-size: 14px;
}

/* 右侧信息 */
.detail-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.d-title {
  font-size: 24px;
  font-weight: 700;
  color: #222;
  line-height: 1.4;
}

.d-price {
  padding: 16px 0;
  border-bottom: 1px solid #f0f0f0;
}

.price-symbol { font-size: 20px; color: #f56c6c; }
.price-num { font-size: 36px; font-weight: 800; color: #f56c6c; }

.d-meta {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14px;
}

.meta-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.meta-label { font-size: 13px; color: #999; }

.seller-name { font-size: 15px; color: #409EFF; font-weight: 500; }

.d-desc {
  flex: 1;
  padding: 16px;
  background: #f8f9fc;
  border-radius: 12px;
}

.d-desc h3 { font-size: 15px; margin-bottom: 8px; color: #333; }
.d-desc p { font-size: 14px; color: #666; line-height: 1.8; white-space: pre-wrap; }

.d-actions { padding-top: 10px; }

.buy-btn {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 14px 40px;
  font-size: 17px;
  font-weight: 700;
  color: #fff;
  background: linear-gradient(45deg, #f56c6c, #e74c3c);
  border: none;
  border-radius: 16px;
  cursor: pointer;
  box-shadow: rgba(245,108,108,0.4) 0px 15px 15px -8px;
  transition: all 0.2s;
}

.buy-btn:hover { transform: translateY(-2px); box-shadow: rgba(245,108,108,0.5) 0px 20px 20px -10px; }
.buy-btn:active { transform: scale(0.97); }
.buy-btn:disabled { opacity: 0.6; cursor: not-allowed; }

@media (max-width: 800px) {
  .detail-wrap { flex-direction: column; padding: 16px; }
  .detail-gallery { flex: none; min-width: auto; }
}
</style>

<template>
  <div class="publish-page">
    <div class="publish-card">
      <h2 class="page-heading">发布二手商品</h2>

      <el-form :model="form" :rules="rules" ref="formRef" label-position="top" class="pub-form">
        <!-- 标题 + 分类 + 价格 一行 -->
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="商品标题" prop="title">
              <el-input v-model="form.title" placeholder="例如：九成新 iPhone 14 256G 黑色"
                        maxlength="50" show-word-limit size="large" />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="分类" prop="category">
              <el-select v-model="form.category" placeholder="选择分类" size="large" style="width:100%">
                <el-option v-for="c in categories" :key="c" :label="c" :value="c" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="价格 (元)" prop="price">
              <el-input-number v-model="form.price" :min="0.01" :max="99999" :precision="2"
                               size="large" style="width:100%" placeholder="0.00" />
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 图片选择 — 你CSS文档里的文件按钮 -->
        <el-form-item label="商品图片">
          <div class="upload-area">
            <label class="file-label">
              <span class="file-label-text">选择图片文件</span>
              <input
                class="file-input"
                type="file"
                id="picture"
                accept="image/*"
                @change="onFileChange"
              />
            </label>
            <div class="preview-area" v-if="previews.length > 0">
              <div v-for="(p, i) in previews" :key="i" class="preview-item">
                <img :src="p.url" :alt="p.name" />
                <span class="preview-name">{{ p.name }}</span>
                <span class="preview-remove" @click="removeFile(i)">✕</span>
              </div>
            </div>
            <div class="upload-hint">支持 JPG、PNG、GIF、WebP 格式，可选择多张</div>
          </div>
        </el-form-item>

        <!-- 描述 -->
        <el-form-item label="商品描述">
          <el-input v-model="form.description" type="textarea" :rows="10"
                    placeholder="详细描述商品的使用情况、新旧程度、购买时间、出手原因等..."
                    maxlength="800" show-word-limit />
        </el-form-item>

        <!-- 提交 -->
        <el-form-item>
          <button class="pub-btn" @click.prevent="handlePublish" :disabled="submitting">
            <svg width="22" height="22" viewBox="0 0 256 256" fill="currentColor" style="vertical-align:middle;margin-right:6px">
              <line x1="128" y1="80" x2="128" y2="176" fill="none" stroke="currentColor" stroke-width="20" stroke-linecap="round"/>
              <line x1="80" y1="128" x2="176" y2="128" fill="none" stroke="currentColor" stroke-width="20" stroke-linecap="round"/>
            </svg>
            {{ submitting ? '发布中...' : '发布商品' }}
          </button>
          <el-button size="large" @click="$router.push('/')" style="margin-left:16px">取消</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import api from '../api'

const router = useRouter()
const formRef = ref(null)
const submitting = ref(false)
const categories = ['电子产品', '书籍教材', '生活用品', '服饰鞋包', '运动器材', '其他']
const previews = ref([])
const selectedFiles = ref([])

const form = reactive({ title: '', category: '', price: null, description: '' })

const rules = {
  title: [{ required: true, message: '请输入商品标题', trigger: 'blur' }],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }],
}

// 文件选择 — 预览 + 存储
function onFileChange(e) {
  const files = e.target.files
  if (!files.length) return

  for (const file of files) {
    if (!file.type.startsWith('image/')) { ElMessage.warning(`${file.name} 不是图片文件`); continue }
    if (file.size > 5 * 1024 * 1024) { ElMessage.warning(`${file.name} 超过5MB`); continue }

    selectedFiles.value.push(file)
    const reader = new FileReader()
    reader.onload = (ev) => previews.value.push({ url: ev.target.result, name: file.name })
    reader.readAsDataURL(file)
  }
  e.target.value = ''
}

function removeFile(i) { previews.value.splice(i, 1); selectedFiles.value.splice(i, 1) }

async function handlePublish() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    // 如果有选择图片，先上传获取URL
    let imageUrls = ''
    if (selectedFiles.value.length > 0) {
      const formData = new FormData()
      selectedFiles.value.forEach(f => formData.append('files', f))
      const uploadRes = await fetch('/api/file/upload-multi', {
        method: 'POST', body: formData, credentials: 'include'
      })
      const uploadData = await uploadRes.json()
      if (uploadData.code === 200) {
        const urls = uploadData.data
          .filter(r => r.url)
          .map(r => r.url)
        imageUrls = urls.join(',')
      }
    }

    const res = await api.publishProduct({
      title: form.title,
      category: form.category,
      price: form.price,
      images: imageUrls,
      description: form.description
    })

    if (res.data.code === 200) { ElMessage.success('发布成功！'); router.push('/') }
    else { ElMessage.error(res.data.message) }
  } catch (e) {
    ElMessage.error('发布失败')
  } finally { submitting.value = false }
}
</script>

<style scoped>
.publish-page {
  min-height: calc(100vh - 64px);
  padding: 20px;
  display: flex;
  align-items: stretch;
}

.publish-card {
  background: #fff;
  border-radius: 20px;
  padding: 36px 48px;
  box-shadow: 0 2px 16px rgba(0,0,0,0.06);
  width: 100%;
}

.page-heading {
  font-size: 28px;
  font-weight: 700;
  color: #333;
  margin-bottom: 28px;
  padding-bottom: 18px;
  border-bottom: 2px solid #f0f0f0;
}

.pub-form { width: 100%; }

/* 表单标签字体加大 */
.pub-form :deep(.el-form-item__label) {
  font-size: 17px !important;
  font-weight: 600 !important;
  color: #333 !important;
}

/* 你文档里的文件选择按钮样式 */
.upload-area { width: 100%; }

.file-label {
  display: inline-flex;
  align-items: center;
  cursor: pointer;
}

.file-label-text {
  font-size: 14px;
  color: #666;
  font-weight: 500;
  margin-right: 8px;
  padding: 10px 18px;
  background: #f0f5ff;
  border: 2px dashed #409EFF;
  border-radius: 10px;
  transition: all 0.2s;
}
.file-label:hover .file-label-text { background: #e6f0ff; border-color: #337ECC; }

.file-input {
  font-size: 14px;
  color: #666;
}
.file-input::file-selector-button {
  background: #409EFF;
  color: #fff;
  border: none;
  padding: 10px 20px;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  margin-right: 10px;
  transition: all 0.2s;
}
.file-input::file-selector-button:hover { background: #337ECC; }

.preview-area { display: flex; gap: 14px; flex-wrap: wrap; margin-top: 14px; }

.preview-item {
  position: relative;
  width: 140px; height: 140px;
  border-radius: 12px; overflow: hidden;
  border: 2px solid #e8e8e8;
}

.preview-item img { width: 100%; height: 100%; object-fit: cover; }
.preview-name {
  position: absolute; bottom: 0; left: 0; right: 0;
  background: rgba(0,0,0,0.5); color: #fff;
  font-size: 11px; padding: 3px 6px; text-align: center;
  white-space: nowrap; overflow: hidden; text-overflow: ellipsis;
}

.preview-remove {
  position: absolute; top: 4px; right: 4px;
  width: 22px; height: 22px;
  background: rgba(255,0,0,0.7); color: #fff;
  border-radius: 50%; display: flex; align-items: center; justify-content: center;
  font-size: 12px; cursor: pointer; transition: all 0.2s;
}
.preview-remove:hover { background: rgba(255,0,0,0.9); transform: scale(1.1); }

.upload-hint { font-size: 13px; color: #aaa; margin-top: 8px; }

/* 发布按钮 */
.pub-btn {
  display: inline-flex; align-items: center;
  padding: 14px 40px;
  font-size: 18px; font-weight: 700;
  color: #fff;
  background: linear-gradient(45deg, rgb(16,137,211) 0%, rgb(18,177,209) 100%);
  border: none; border-radius: 16px;
  cursor: pointer;
  box-shadow: rgba(133,189,215,0.6) 0px 15px 15px -8px;
  transition: all 0.2s;
}
.pub-btn:hover { transform: translateY(-2px); box-shadow: rgba(133,189,215,0.7) 0px 20px 15px -10px; }
.pub-btn:active { transform: scale(0.97); }
.pub-btn:disabled { opacity: 0.6; cursor: not-allowed; transform: none; }
</style>

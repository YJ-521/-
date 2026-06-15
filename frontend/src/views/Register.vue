<template>
  <div class="login-wrapper">
    <div class="bg-animated"></div>

    <div class="login-content">
      <!-- 品牌区 — 大字 -->
      <div class="brand-zone">
        <div class="brand-icon">🎉</div>
        <h1 class="brand-title">加入我们</h1>
        <p class="brand-sub">注册账号，开启二手交易之旅</p>
      </div>

      <!-- 卡片区 — 更宽更大 -->
      <div class="card-zone">
        <div class="login-card">
          <div class="heading">注册账号</div>
          <div class="subtitle">加入校园二手交易平台</div>
          <form class="form" @submit.prevent="handleRegister">
            <input v-model="form.username" class="input" type="text" placeholder="用户名（4-20位）" required />
            <input v-model="form.password" class="input" type="password" placeholder="密码（6-20位）" required />
            <input v-model="form.rePassword" class="input" type="password" placeholder="确认密码" required />
            <input v-model="form.phone" class="input" type="text" placeholder="手机号" required />
            <span class="forgot-password">
              <router-link to="/login">已有账号？去登录 →</router-link>
            </span>
            <button class="login-button" type="submit" :disabled="loading">
              {{ loading ? '注册中...' : '注 册' }}
            </button>
          </form>
        </div>
      </div>

      <!-- 特性标签 — 大字 -->
      <div class="feature-zone">
        <span>🛍️ 淘好物</span>
        <span>💸 卖闲置</span>
        <span>🤝 交朋友</span>
      </div>

      <!-- 底部 Share 社交栏 -->
      <div class="share-zone">
        <div class="tooltip-container">
          <div class="button-content">
            <span class="text">Share</span>
            <svg class="share-icon" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" width="24" height="24">
              <path d="M18 16.08c-.76 0-1.44.3-1.96.77L8.91 12.7c.05-.23.09-.46.09-.7s-.04-.47-.09-.7l7.05-4.11c.54.5 1.25.81 2.04.81 1.66 0 3-1.34 3-3s-1.34-3-3-3-3 1.34-3 3c0 .24.04.47.09.7L8.04 9.81C7.5 9.31 6.79 9 6 9c-1.66 0-3 1.34-3 3s1.34 3 3 3c.79 0 1.5-.31 2.04-.81l7.12 4.16c-.05.21-.08.43-.08.65 0 1.61 1.31 2.92 2.92 2.92s2.92-1.31 2.92-2.92c0-1.61-1.31-2.92-2.92-2.92zM18 4c.55 0 1 .45 1 1s-.45 1-1 1-1-.45-1-1 .45-1 1-1zM6 13c-.55 0-1-.45-1-1s.45-1 1-1 1 .45 1 1-.45 1-1 1zm12 7.02c-.55 0-1-.45-1-1s.45-1 1-1 1 .45 1 1-.45 1-1 1z"/>
            </svg>
          </div>
          <div class="tooltip-content">
            <div class="social-icons">
              <a href="#" class="social-icon twitter">
                <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" width="22" height="22">
                  <path d="M23.953 4.57a10 10 0 01-2.825.775 4.958 4.958 0 002.163-2.723c-.951.555-2.005.959-3.127 1.184a4.92 4.92 0 00-8.384 4.482C7.69 8.095 4.067 6.13 1.64 3.162a4.822 4.822 0 00-.666 2.475c0 1.71.87 3.213 2.188 4.096a4.904 4.904 0 01-2.228-.616v.06a4.923 4.923 0 003.946 4.827 4.996 4.996 0 01-2.212.085 4.936 4.936 0 004.604 3.417 9.867 9.867 0 01-6.102 2.105c-.39 0-.779-.023-1.17-.067a13.995 13.995 0 007.557 2.209c9.053 0 13.998-7.496 13.998-13.985 0-.21 0-.42-.015-.63A9.935 9.935 0 0024 4.59z"/>
                </svg>
              </a>
              <a href="#" class="social-icon facebook">
                <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" width="22" height="22">
                  <path d="M24 12.073c0-6.627-5.373-12-12-12s-12 5.373-12 12c0 5.99 4.388 10.954 10.125 11.854v-8.385H7.078v-3.47h3.047V9.43c0-3.007 1.792-4.669 4.533-4.669 1.312 0 2.686.235 2.686.235v2.953H15.83c-1.491 0-1.956.925-1.956 1.874v2.25h3.328l-.532 3.47h-2.796v8.385C19.612 23.027 24 18.062 24 12.073z"/>
                </svg>
              </a>
              <a href="#" class="social-icon linkedin">
                <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" width="22" height="22">
                  <path d="M20.447 20.452h-3.554v-5.569c0-1.328-.027-3.037-1.852-3.037-1.853 0-2.136 1.445-2.136 2.939v5.667H9.351V9h3.414v1.561h.046c.477-.9 1.637-1.85 3.37-1.85 3.601 0 4.267 2.37 4.267 5.455v6.286zM5.337 7.433c-1.144 0-2.063-.926-2.063-2.065 0-1.138.92-2.063 2.063-2.063 1.14 0 2.064.925 2.064 2.063 0 1.139-.925 2.065-2.064 2.065zm1.782 13.019H3.555V9h3.564v11.452zM22.225 0H1.771C.792 0 0 .774 0 1.729v20.542C0 23.227.792 24 1.771 24h20.451C23.2 24 24 23.227 24 22.271V1.729C24 .774 23.2 0 22.222 0h.003z"/>
                </svg>
              </a>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import api from '../api'

const router = useRouter()
const loading = ref(false)
const form = reactive({ username: '', password: '', rePassword: '', phone: '' })

async function handleRegister() {
  if (!form.username || !form.password || !form.phone) { ElMessage.warning('请填写所有必填项'); return }
  if (form.username.length < 4) { ElMessage.warning('用户名至少4位'); return }
  if (form.password.length < 6) { ElMessage.warning('密码至少6位'); return }
  if (form.password !== form.rePassword) { ElMessage.warning('两次密码不一致'); return }
  if (!/^1[3-9]\d{9}$/.test(form.phone)) { ElMessage.warning('请输入正确手机号'); return }
  loading.value = true
  try {
    const res = await api.register({ username: form.username, password: form.password, phone: form.phone })
    if (res.data.code === 200) { ElMessage.success('注册成功，请登录'); router.push('/login') }
    else { ElMessage.error(res.data.message) }
  } catch { ElMessage.error('注册失败') }
  finally { loading.value = false }
}
</script>

<style scoped>
.login-wrapper { position: relative; min-height: calc(100vh - 56px); overflow: hidden; background: lightblue; }
.bg-animated { position: absolute; inset: 0; }
.bg-animated::before {
  content: ""; position: absolute; top: -50%; left: -50%; width: 200%; height: 200%;
  background: radial-gradient(circle, #3498db 10%, transparent 20%),
              radial-gradient(circle, transparent 10%, #3498db 20%);
  background-size: 30px 30px; animation: moveBg 8s linear infinite;
}
@keyframes moveBg { 0% { transform: translate(0,0); } 100% { transform: translate(20%,20%); } }

.login-content {
  position: relative; z-index: 1;
  display: flex; flex-direction: column; align-items: center;
  justify-content: space-evenly; min-height: calc(100vh - 56px);
  padding: 26px 24px; gap: 8px;
}

.brand-zone { text-align: center; padding: 8px 0; }
.brand-icon { font-size: 60px; }
.brand-title { font-size: 38px; font-weight: 800; color: #fff; text-shadow: 2px 2px 6px rgba(0,0,0,0.25); margin: 8px 0 4px; letter-spacing: 3px; }
.brand-sub { font-size: 18px; color: rgba(255,255,255,0.9); }

.card-zone { width: 100%; display: flex; justify-content: center; padding: 8px 0; }

.login-card {
  width: 100%; max-width: 460px;
  background: linear-gradient(0deg, rgb(255,255,255) 0%, rgb(244,247,251) 100%);
  border-radius: 40px; padding: 32px 36px;
  border: 5px solid rgb(255,255,255);
  box-shadow: rgba(133,189,215,0.88) 0px 30px 30px -20px;
}

.heading { text-align: center; font-weight: 900; font-size: 30px; color: rgb(16,137,211); }
.subtitle { text-align: center; font-size: 15px; color: #999; margin-top: 8px; }
.form { margin-top: 22px; }

.input {
  width: 100%; background: white; border: none;
  padding: 15px 20px; border-radius: 22px; margin-top: 14px;
  box-shadow: #cff0ff 0px 10px 10px -5px;
  border-inline: 2px solid transparent; font-size: 16px;
  outline: none; transition: all 0.2s; box-sizing: border-box;
}
.input::placeholder { color: #aaa; }
.input:focus { border-inline: 2px solid #12B1D1; }

.forgot-password { display: block; margin-top: 16px; text-align: center; }
.forgot-password a { font-size: 14px; color: #0099ff; text-decoration: none; }

.login-button {
  display: block; width: 100%; font-weight: bold; font-size: 18px;
  background: linear-gradient(45deg, rgb(16,137,211) 0%, rgb(18,177,209) 100%);
  color: white; padding: 16px; margin: 20px auto 0; border-radius: 22px;
  box-shadow: rgba(133,189,215,0.88) 0px 20px 10px -15px;
  border: none; cursor: pointer; transition: all 0.2s;
}
.login-button:hover { transform: scale(1.03); }
.login-button:active { transform: scale(0.97); }
.login-button:disabled { opacity: 0.6; transform: none; }

.feature-zone { display: flex; gap: 20px; justify-content: center; flex-wrap: wrap; padding: 10px 0; }
.feature-zone span { background: rgba(255,255,255,0.85); padding: 10px 24px; border-radius: 22px; font-size: 17px; color: #444; font-weight: 500; backdrop-filter: blur(4px); }

.share-zone { padding: 10px 0 4px; }

.tooltip-container { position: relative; display: inline-flex; flex-direction: column; align-items: center; }

.button-content {
  display: inline-flex; align-items: center; gap: 10px;
  padding: 14px 34px; border-radius: 50px;
  background: linear-gradient(135deg, #6e8efb, #a777e3);
  color: #fff; border: none; cursor: pointer;
  font-size: 16px; font-weight: 600;
  box-shadow: 0 8px 20px rgba(110,142,251,0.3);
  transition: all 0.3s ease;
}

.button-content:hover { transform: translateY(-3px); box-shadow: 0 12px 28px rgba(110,142,251,0.4); }
.text { font-size: 17px; font-weight: 700; letter-spacing: 1px; }
.share-icon { fill: #fff; transition: transform 0.3s ease; }
.button-content:hover .share-icon { transform: rotate(15deg) scale(1.1); }

.tooltip-content {
  position: absolute; bottom: 110%; left: 50%;
  transform: translateX(-50%) scale(0.8);
  background: rgba(255,255,255,0.95); backdrop-filter: blur(10px);
  border-radius: 16px; padding: 16px 20px;
  box-shadow: 0 15px 35px rgba(0,0,0,0.15);
  opacity: 0; visibility: hidden;
  transition: all 0.35s cubic-bezier(0.68,-0.55,0.265,1.55);
  z-index: 100; white-space: nowrap;
}

.tooltip-container:hover .tooltip-content { opacity: 1; visibility: visible; transform: translateX(-50%) scale(1); bottom: calc(100% + 14px); }

.tooltip-content::before {
  content: ""; position: absolute; bottom: -10px; left: 50%; transform: translateX(-50%);
  border-width: 10px 10px 0 10px; border-style: solid;
  border-color: rgba(255,255,255,0.95) transparent transparent transparent;
}

.social-icons { display: flex; gap: 12px; }

.social-icon {
  display: flex; align-items: center; justify-content: center;
  width: 48px; height: 48px; border-radius: 50%; background: #f0f2f5;
  transition: all 0.3s ease;
}
.social-icon svg { fill: #555; transition: all 0.3s; }
.social-icon:hover { transform: translateY(-4px); }
.social-icon.twitter:hover { background: #1DA1F2; }
.social-icon.twitter:hover svg { fill: #fff; }
.social-icon.facebook:hover { background: #1877F2; }
.social-icon.facebook:hover svg { fill: #fff; }
.social-icon.linkedin:hover { background: #0A66C2; }
.social-icon.linkedin:hover svg { fill: #fff; }
</style>

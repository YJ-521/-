<template>
  <div id="app">
    <!-- 顶部导航栏 — 加高加宽 -->
    <header class="app-header">
      <div class="header-inner">
        <router-link to="/" class="logo">
          <span class="logo-icon">🔄</span>
          <span class="logo-text">校园二手交易</span>
        </router-link>

        <nav class="header-nav">
          <router-link to="/" class="nav-item" exact-active-class="nav-active">
            <svg class="nav-svg" viewBox="0 0 256 256" width="22" height="22">
              <path d="M213.3815,109.61945,133.376,36.88436a8,8,0,0,0-10.76339.00036l-79.9945,72.73477A8,8,0,0,0,40,115.53855V208a8,8,0,0,0,8,8H208a8,8,0,0,0,8-8V115.53887A8,8,0,0,0,213.3815,109.61945Z" fill="none" stroke="currentColor" stroke-width="16" stroke-linecap="round" stroke-linejoin="round"/>
            </svg>
            <span class="nav-label">首页</span>
          </router-link>

          <router-link v-if="isLoggedIn" to="/publish" class="nav-item" active-class="nav-active">
            <svg class="nav-svg" viewBox="0 0 256 256" width="22" height="22">
              <line x1="128" y1="80" x2="128" y2="176" fill="none" stroke="currentColor" stroke-width="18" stroke-linecap="round"/>
              <line x1="80" y1="128" x2="176" y2="128" fill="none" stroke="currentColor" stroke-width="18" stroke-linecap="round"/>
            </svg>
            <span class="nav-label">发布</span>
          </router-link>

          <template v-if="!isLoggedIn">
            <router-link to="/login" class="nav-item" active-class="nav-active">
              <svg class="nav-svg" viewBox="0 0 256 256" width="22" height="22">
                <circle cx="128" cy="96" r="64" fill="none" stroke="currentColor" stroke-width="16"/>
                <path d="M30.989,215.99064a112.03731,112.03731,0,0,1,194.02311.002" fill="none" stroke="currentColor" stroke-width="16" stroke-linecap="round" stroke-linejoin="round"/>
              </svg>
              <span class="nav-label">登录</span>
            </router-link>
            <router-link to="/register" class="nav-item nav-item-accent" active-class="nav-active">
              <span class="nav-label">注册</span>
            </router-link>
          </template>

          <template v-else>
            <el-dropdown @command="handleCommand" trigger="hover" popper-class="big-dropdown">
              <span class="user-btn">
                <svg class="nav-svg" viewBox="0 0 256 256" width="22" height="22">
                  <circle cx="128" cy="96" r="64" fill="none" stroke="currentColor" stroke-width="16"/>
                  <path d="M30.989,215.99064a112.03731,112.03731,0,0,1,194.02311.002" fill="none" stroke="currentColor" stroke-width="16" stroke-linecap="round" stroke-linejoin="round"/>
                </svg>
                <span class="username-text">{{ username }}</span>
                <svg width="14" height="14" viewBox="0 0 256 256"><polyline points="40 88 128 176 216 88" fill="none" stroke="currentColor" stroke-width="24" stroke-linecap="round" stroke-linejoin="round"/></svg>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="myProducts">
                    <span style="font-size:16px">📦 我的发布</span>
                  </el-dropdown-item>
                  <el-dropdown-item command="myOrders">
                    <span style="font-size:16px">📋 我的订单</span>
                  </el-dropdown-item>
                  <el-dropdown-item command="logout" divided>
                    <span style="font-size:16px">🚪 退出登录</span>
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
        </nav>
      </div>
    </header>

    <main class="app-main">
      <router-view @login-success="onLoginSuccess" />
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import api from './api'

const router = useRouter()
const isLoggedIn = ref(false)
const username = ref('')

onMounted(async () => {
  try {
    const res = await api.getCurrentUser()
    if (res.data.code === 200) { isLoggedIn.value = true; username.value = res.data.data.username }
  } catch {}
})

function onLoginSuccess(user) { isLoggedIn.value = true; username.value = user.username }

function handleCommand(cmd) {
  if (cmd === 'logout') { api.logout().then(() => { isLoggedIn.value = false; username.value = ''; router.push('/') }) }
  else if (cmd === 'myProducts') router.push('/my-products')
  else if (cmd === 'myOrders') router.push('/my-orders')
}
</script>

<style>
*, *::before, *::after { margin: 0; padding: 0; box-sizing: border-box; }
html, body, #app { height: 100%; width: 100%; overflow-x: hidden; scroll-padding-top: 64px; }
body {
  font-family: -apple-system, BlinkMacSystemFont, 'Microsoft YaHei', 'Segoe UI', sans-serif;
  --grid-color: #E1E1E1;
  background-color: #F3F3F3;
  background-image:
    linear-gradient(0deg, transparent 24%, var(--grid-color) 25%, var(--grid-color) 26%, transparent 27%, transparent 74%, var(--grid-color) 75%, var(--grid-color) 76%, transparent 77%, transparent),
    linear-gradient(90deg, transparent 24%, var(--grid-color) 25%, var(--grid-color) 26%, transparent 27%, transparent 74%, var(--grid-color) 75%, var(--grid-color) 76%, transparent 77%, transparent);
  background-size: 55px 55px;
  color: #333; line-height: 1.6;
}

/* 导航栏 — 加高 */
.app-header { position: sticky; top: 0; z-index: 1000; background: #fff; border-bottom: 1px solid #eee; box-shadow: 0 1px 8px rgba(0,0,0,0.06); }
.header-inner { display: flex; align-items: center; justify-content: space-between; height: 64px; padding: 0 32px; max-width: 100%; }
.logo { display: flex; align-items: center; gap: 10px; text-decoration: none; color: #333; font-size: 19px; font-weight: 700; }
.logo-icon { font-size: 26px; }
.header-nav { display: flex; align-items: center; gap: 6px; }

.nav-item {
  display: inline-flex; align-items: center; gap: 7px;
  padding: 10px 18px; border-radius: 12px;
  text-decoration: none; color: #555;
  font-size: 16px; font-weight: 500;
  transition: all 0.2s;
}
.nav-item:hover { background: #f0f2f5; color: #333; }
.nav-active { color: #409EFF; background: #ecf5ff; }
.nav-item-accent { background: linear-gradient(45deg, rgb(16,137,211), rgb(18,177,209)); color: #fff; }
.nav-item-accent:hover { opacity: 0.9; color: #fff; }
.nav-svg { flex-shrink: 0; }
.nav-label { font-size: 16px; }

/* 用户按钮 — 加大 */
.user-btn {
  display: inline-flex; align-items: center; gap: 8px;
  padding: 8px 18px; border-radius: 12px;
  cursor: pointer; font-size: 16px; color: #555;
  transition: all 0.2s;
}
.user-btn:hover { background: #f0f2f5; }
.username-text { font-size: 16px; font-weight: 500; }

/* 下拉菜单 — 加大 */
.big-dropdown .el-dropdown-menu__item {
  padding: 12px 20px !important;
  font-size: 16px !important;
  line-height: 1.6 !important;
}

.app-main { width: 100%; min-height: calc(100vh - 64px); }
</style>

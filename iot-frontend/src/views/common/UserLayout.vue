<template>
  <div class="layout">
    <el-container>
      <el-aside width="200px">
        <div class="logo">设备管理平台</div>
        <el-menu :default-active="route.path" router background-color="#304156" text-color="#bfcbd9" active-text-color="#409eff">
          <el-menu-item index="/user/devices"><el-icon><Monitor /></el-icon> 我的设备</el-menu-item>
          <el-menu-item index="/user/bindings"><el-icon><Connection /></el-icon> 绑定管理</el-menu-item>
          <el-menu-item index="/user/profile"><el-icon><User /></el-icon> 个人中心</el-menu-item>
        </el-menu>
      </el-aside>
      <el-container>
        <el-header>
          <span class="title">{{ route.meta.title }}</span>
          <div class="header-right">
            <span class="username">{{ userStore.user?.nickname }}</span>
            <el-button type="danger" size="small" @click="handleLogout">退出</el-button>
          </div>
        </el-header>
        <el-main><router-view /></el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../../stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

function handleLogout() {
  userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.layout { height: 100vh; }
.el-aside { background: #304156; overflow: hidden; }
.logo { height: 60px; line-height: 60px; text-align: center; color: #fff; font-size: 16px; font-weight: bold; background: #263445; }
.el-header {
  display: flex; align-items: center; justify-content: space-between;
  background: #fff; border-bottom: 1px solid #e6e6e6; padding: 0 20px;
}
.title { font-size: 16px; font-weight: bold; }
.header-right { display: flex; align-items: center; gap: 12px; }
.username { color: #606266; }
.el-main { background: #f0f2f5; padding: 20px; }
</style>

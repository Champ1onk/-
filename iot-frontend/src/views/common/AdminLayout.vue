<template>
  <div class="layout">
    <el-container>
      <el-aside width="220px">
        <div class="logo">物联网管理平台</div>
        <el-menu :default-active="route.path" router background-color="#304156" text-color="#bfcbd9" active-text-color="#409eff">
          <el-menu-item index="/admin/dashboard"><el-icon><DataAnalysis /></el-icon> 首页看板</el-menu-item>
          <el-menu-item index="/admin/devices"><el-icon><Cpu /></el-icon> 设备管理</el-menu-item>
          <el-menu-item index="/admin/groups"><el-icon><Collection /></el-icon> 设备分组</el-menu-item>
          <el-menu-item index="/admin/bindings"><el-icon><Link /></el-icon> 绑定审核</el-menu-item>
          <el-menu-item index="/admin/history"><el-icon><Clock /></el-icon> 历史数据</el-menu-item>
        </el-menu>
      </el-aside>
      <el-container>
        <el-header>
          <span class="title">{{ route.meta.title }}</span>
          <div class="header-right">
            <el-tag type="danger">管理员</el-tag>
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

<template>
  <div class="dashboard-container">
    <el-container>
      <el-header>
        <div class="header-content">
          <h2>网络货运平台控制台</h2>
          <div class="user-info">
            <span>欢迎, {{ userStore.userInfo.username || userStore.userInfo.mobile }}</span>
            <el-button type="danger" size="small" @click="logout" style="margin-left: 15px;">退出登录</el-button>
          </div>
        </div>
      </el-header>
      <el-container>
        <el-aside width="200px" style="background-color: #fff">
          <el-menu :default-active="activeMenu" class="el-menu-vertical-demo" router>
            <el-menu-item index="/dashboard">
              <el-icon><Menu /></el-icon>
              <span>首页</span>
            </el-menu-item>
            <el-sub-menu index="1">
              <template #title>
                <el-icon><Goods /></el-icon>
                <span>货源管理</span>
              </template>
              <el-menu-item index="/order/publish">发布货源</el-menu-item>
              <el-menu-item index="/order/list">我的货源</el-menu-item>
            </el-sub-menu>
            <el-sub-menu index="2">
              <template #title>
                <el-icon><Van /></el-icon>
                <span>运力管理</span>
              </template>
              <el-menu-item index="/driver/hall">接单大厅</el-menu-item>
              <el-menu-item index="/driver/orders">我的运单</el-menu-item>
            </el-sub-menu>
          </el-menu>
        </el-aside>
        <el-main>
          <router-view v-if="$route.path !== '/dashboard'" />
          <el-card v-else>
            <h3>欢迎使用</h3>
            <p>这是一个基于微服务的网络货运平台。</p>
            <p>您的ID: {{ userStore.userInfo.id }}</p>
            <div style="margin-top: 20px;">
              <el-button type="primary" @click="$router.push('/order/publish')">我是货主，去发货</el-button>
              <el-button type="success" @click="$router.push('/driver/hall')">我是司机，去接单</el-button>
            </div>
          </el-card>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Menu, Goods, Van } from '@element-plus/icons-vue'
import { useUserStore } from '../store/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const activeMenu = computed(() => route.path)

const logout = () => {
  userStore.logout()
  ElMessage.success('退出成功')
  router.push('/login')
}
</script>

<style scoped>
.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 60px;
  background-color: #409eff;
  color: white;
  padding: 0 20px;
}
.dashboard-container {
  height: 100vh;
}
.el-container {
  height: 100%;
}
.el-aside {
  border-right: 1px solid #dcdfe6;
}
</style>

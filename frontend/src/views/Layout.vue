<template>
  <el-container class="layout-container">
    <el-aside width="200px" class="sidebar">
      <div class="sidebar-header">
        <h1>✈️ 旅行管理系统</h1>
      </div>
      <el-menu
        :default-active="activeMenu"
        class="sidebar-menu"
        @select="handleMenuSelect"
        router
      >
        <el-menu-item index="/tr/admin/itineraries">
          <el-icon><List /></el-icon>
          <span>行程记录</span>
        </el-menu-item>
        <el-menu-item index="/tr/admin/contracts">
          <el-icon><Document /></el-icon>
          <span>旅游合同</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="main-header">
        <div class="header-content">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/tr/admin' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="currentTitle">{{ currentTitle }}</el-breadcrumb-item>
          </el-breadcrumb>
          <div class="user-info">
            <el-icon><User /></el-icon>
            <span>管理员</span>
          </div>
        </div>
      </el-header>
      <el-main class="main-content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { Document, List, User } from '@element-plus/icons-vue'

const route = useRoute()

const activeMenu = computed(() => route.path)

const currentTitle = computed(() => {
  if (route.path === '/tr/admin/itineraries') return '行程记录'
  if (route.path === '/tr/admin/contracts') return '旅游合同'
  return ''
})

const handleMenuSelect = (index) => {
  // 使用 router 属性后，el-menu 会自动导航，这里可以留空或添加额外逻辑
}
</script>

<style scoped>
.layout-container {
  height: 100vh;
  background-color: #f5f7fa;
}

.sidebar {
  background: linear-gradient(180deg, #667eea 0%, #764ba2 100%);
  display: flex;
  flex-direction: column;
}

.sidebar-header {
  padding: 20px 16px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.sidebar-header h1 {
  font-size: 18px;
  font-weight: 500;
  margin: 0;
  color: white;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.sidebar-menu {
  border-right: none;
  flex: 1;
  background: transparent;
}

.sidebar-menu .el-menu-item {
  color: rgba(255, 255, 255, 0.7);
  border-right: 3px solid transparent;
  transition: all 0.3s;
}

.sidebar-menu .el-menu-item:hover {
  color: white;
  background: rgba(255, 255, 255, 0.1) !important;
}

.sidebar-menu .el-menu-item.is-active {
  color: white;
  background: rgba(255, 255, 255, 0.15) !important;
  border-right-color: white;
}

.sidebar-menu .el-menu-item .el-icon {
  color: rgba(255, 255, 255, 0.7);
  transition: all 0.3s;
}

.sidebar-menu .el-menu-item.is-active .el-icon,
.sidebar-menu .el-menu-item:hover .el-icon {
  color: white;
}

.main-header {
  background: white;
  border-bottom: 1px solid #e4e7ed;
  padding: 0 20px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.header-content {
  display: flex;
  align-items: center;
  gap: 20px;
  width: 100%;
}

.main-content {
  background-color: #f5f7fa;
  padding: 20px;
  overflow-y: auto;
}

.el-breadcrumb {
  font-size: 14px;
}

.el-breadcrumb__inner a,
.el-breadcrumb__inner.is-link {
  color: #606266;
  font-weight: 400;
}

.el-breadcrumb__inner.is-link {
  color: #303133;
  font-weight: 500;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #606266;
  font-size: 14px;
}

.user-info .el-icon {
  color: #909399;
}

@media (max-width: 768px) {
  .sidebar {
    width: 60px;
  }
  
  .sidebar-header h1 {
    text-align: center;
  }
  
  .sidebar-menu .el-menu-item span {
    display: none;
  }
  
  .sidebar-menu .el-menu-item {
    text-align: center;
    padding: 0 !important;
  }
  
  .sidebar-menu .el-menu-item .el-icon {
    margin-right: 0;
  }
  
  .el-breadcrumb {
    display: none;
  }
  
  .user-info span {
    display: none;
  }
}
</style>

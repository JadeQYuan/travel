<template>
  <el-container>
    <el-header>
      <div class="header-content">
        <h1>✈️ 旅行管理系统</h1>
        <el-menu
          mode="horizontal"
          :default-active="activeMenu"
          class="header-menu"
          @select="handleMenuSelect"
        >
          <!-- <el-menu-item index="/dashboard">
            <el-icon><HomeFilled /></el-icon>
            <span>首页</span>
          </el-menu-item>
          <el-menu-item index="/itineraries">
            <el-icon><List /></el-icon>
            <span>行程记录</span>
          </el-menu-item> -->
        </el-menu>
      </div>
    </el-header>
    <el-main>
      <router-view />
    </el-main>
  </el-container>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Document, List, HomeFilled } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()

const activeMenu = computed(() => route.path)

const handleMenuSelect = (index) => {
  router.push(index)
}
</script>

<style scoped>
.el-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  display: flex;
  align-items: center;
  padding: 0 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
  gap: 12px;
  flex-wrap: wrap;
}

.header-content h1 {
  font-size: 24px;
  font-weight: 500;
  margin: 0;
}

.header-menu {
  background: transparent;
  border: none;
}

.header-menu .el-menu-item {
  color: white;
  border-bottom: 2px solid transparent;
}

.header-menu .el-menu-item:hover {
  background: rgba(255, 255, 255, 0.1);
}

.header-menu .el-menu-item.is-active {
  color: white;
  border-bottom-color: white;
  background: rgba(255, 255, 255, 0.1);
}

@media (max-width: 768px) {
  .el-header {
    padding: 10px 12px;
  }
  .header-content h1 {
    font-size: 20px;
  }
  .header-menu {
    width: 100%;
    justify-content: flex-start;
  }
}

.el-main {
  background-color: #f5f7fa;
  min-height: calc(100vh - 60px);
  padding: 20px;
}
</style>
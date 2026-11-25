<template>
  <div class="sidebar">
    <div class="logo">
      <el-icon :size="24" color="#1677ff"><Reading /></el-icon>
      <span v-show="!isCollapse" class="logo-text">图书漂流平台</span>
    </div>
    <el-menu
      :default-active="activeMenu"
      :collapse="isCollapse"
      background-color="#001529"
      text-color="rgba(255,255,255,0.65)"
      active-text-color="#fff"
      :collapse-transition="false"
      router
      class="sidebar-menu"
    >
      <template v-for="menu in menus" :key="menu.id">
        <!-- 有子菜单 -->
        <el-sub-menu v-if="menu.children && menu.children.length" :index="menu.path || String(menu.id)">
          <template #title>
            <el-icon><component :is="menu.icon || 'Menu'" /></el-icon>
            <span>{{ menu.menuName }}</span>
          </template>
          <el-menu-item
            v-for="child in menu.children"
            :key="child.id"
            :index="child.path"
          >
            <el-icon><component :is="child.icon || 'Document'" /></el-icon>
            <span>{{ child.menuName }}</span>
          </el-menu-item>
        </el-sub-menu>
        <!-- 无子菜单 -->
        <el-menu-item v-else :index="menu.path">
          <el-icon><component :is="menu.icon || 'Menu'" /></el-icon>
          <template #title>{{ menu.menuName }}</template>
        </el-menu-item>
      </template>
    </el-menu>
  </div>
</template>

<script setup>
import { computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '../store/index'
import { getUserMenuTree } from '../api/menu'

const props = defineProps({ isCollapse: Boolean })
const route = useRoute()
const userStore = useUserStore()

const activeMenu = computed(() => route.path)
const menus = computed(() => userStore.menus)

onMounted(async () => {
  if (!userStore.menuLoaded) {
    const res = await getUserMenuTree()
    if (res.code === 200) {
      userStore.setMenus(res.data)
    }
  }
})
</script>

<style scoped>
.sidebar {
  height: 100%;
  display: flex;
  flex-direction: column;
}
.logo {
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}
.logo-text {
  color: #fff;
  font-size: 16px;
  font-weight: 600;
  white-space: nowrap;
}
.sidebar-menu {
  flex: 1;
  border-right: none;
  overflow-y: auto;
}
.sidebar-menu:not(.el-menu--collapse) {
  width: 220px;
}
:deep(.el-menu-item.is-active) {
  background-color: #1677ff !important;
}
:deep(.el-sub-menu .el-menu-item.is-active) {
  background-color: #1677ff !important;
}
</style>

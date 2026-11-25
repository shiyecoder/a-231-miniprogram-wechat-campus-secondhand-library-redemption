<template>
  <div class="page-container">
    <el-table :data="menuTree" row-key="id" stripe default-expand-all>
      <el-table-column prop="menuName" label="菜单名称" />
      <el-table-column prop="path" label="路径" />
      <el-table-column prop="icon" label="图标" />
      <el-table-column prop="sortOrder" label="排序" />
      <el-table-column label="类型">
        <template #default="{ row }">
          <el-tag :type="row.menuType === 0 ? 'primary' : 'success'">{{ row.menuType === 0 ? '目录' : '菜单' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="可见">
        <template #default="{ row }">
          <el-tag :type="row.visible === 1 ? 'success' : 'info'">{{ row.visible === 1 ? '是' : '否' }}</el-tag>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getMenuTree } from '../../api/menu'

const menuTree = ref([])

onMounted(async () => {
  const res = await getMenuTree()
  if (res.code === 200) menuTree.value = res.data
})
</script>

<style scoped>
.page-container { background: #fff; padding: 20px; border-radius: 8px; }
</style>

<template>
  <router-view />
</template>

<style>
/* 全局样式 - 专业蓝色主题 */
:root {
  --primary-color: #1677ff;
  --primary-light: #e6f4ff;
  --primary-dark: #0958d9;
  --success-color: #52c41a;
  --warning-color: #faad14;
  --danger-color: #ff4d4f;
  --text-primary: #1f2937;
  --text-secondary: #6b7280;
  --bg-color: #f0f2f5;
  --border-color: #e5e7eb;
}

* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
  color: var(--text-primary);
  background-color: var(--bg-color);
}

/* Element Plus 主题覆盖 */
.el-button--primary {
  --el-button-bg-color: var(--primary-color);
  --el-button-border-color: var(--primary-color);
  --el-button-hover-bg-color: var(--primary-dark);
  --el-button-hover-border-color: var(--primary-dark);
}

/* 搜索区域下拉框统一宽度 */
.el-select {
  min-width: 140px;
  max-width: 220px;
}

/* 表格样式优化 */
.el-table th.el-table__cell {
  background-color: #fafafa;
  color: var(--text-primary);
  font-weight: 600;
}

/* 分页居中 */
.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 16px;
}
</style>

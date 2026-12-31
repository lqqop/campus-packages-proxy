<script setup>
</script>
<template>
  <router-view />
</template>

<style>
:root {
  /* 设计 Token：简约清爽风 */
  --c-bg: #f5f7fa;
  --c-surface: #ffffff;
  --c-border: #e4e7ed;
  --c-text: #303133;
  --c-text-secondary: #606266;
  --c-text-muted: #909399;
  --c-primary: #409eff;
  --c-success: #67c23a;
  --c-warning: #e6a23c;
  --c-danger: #f56c6c;
  --radius: 8px;
  --shadow-sm: 0 1px 3px rgba(0, 0, 0, 0.04);
  --shadow-md: 0 2px 8px rgba(0, 0, 0, 0.06);
}

* {
  box-sizing: border-box;
}

html, body {
  margin: 0;
  padding: 0;
  /* 先铺一层半透明白色蒙层弱化背景图，再叠背景图本身 */
  background-color: var(--c-bg);
  background-image:
      linear-gradient(rgba(255, 255, 255, 0.55), rgba(255, 255, 255, 0.55)),
      url('/background.png');
  background-repeat: no-repeat;
  background-position: center center;
  background-attachment: fixed;
  background-size: cover;
  color: var(--c-text);
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", "PingFang SC",
  "Hiragino Sans GB", "Microsoft YaHei", sans-serif;
  font-size: 14px;
  /* 撑满视口高度，让 el-main 的 flex 链路能拿到完整高度 */
  height: 100%;
}
#app {
  height: 100%;
}

/* 页面容器统一：所有业务页内容最大宽度 + 居中 + 间距 */
.el-container {
  height: 100%;
}
.el-main {
  background: transparent;
  padding: 24px;
}

/* 卡片化页面容器 */
.page-card {
  background: var(--c-surface);
  border: 1px solid var(--c-border);
  border-radius: var(--radius);
  padding: 24px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
  margin-bottom: 16px;
}

/* 列表表格固定高度：按每页 10 条数据算（表头 40px + 10 行 × 48px + 边框） */
.page-card .el-table {
  height: 520px;
}
/* 空态提示居中占满 */
.page-card .el-table .el-table__empty-block {
  min-height: 460px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.page-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--c-text);
  margin: 0 0 16px 0;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--c-border);
}

/* 表格行 hover 与斑马纹 */
.el-table {
  border-radius: var(--radius);
  overflow: hidden;
}
.el-table th.el-table__cell {
  background: #fafafa !important;
  color: var(--c-text-secondary);
  font-weight: 600;
}

/* 按钮圆角 */
.el-button {
  border-radius: 6px !important;
}

/* 输入框圆角 */
.el-input__wrapper {
  border-radius: 6px !important;
}

/* 对话框圆角 */
.el-dialog {
  border-radius: var(--radius) !important;
}

/* 链接默认色 */
a {
  color: var(--c-primary);
  text-decoration: none;
}
</style>

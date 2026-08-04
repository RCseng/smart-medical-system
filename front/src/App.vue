<template>
  <router-view v-slot="{ Component, route }">
    <transition name="fade-page" mode="out-in">
      <component :is="Component" :key="route.path" />
    </transition>
  </router-view>
</template>

<script setup>
</script>

<style>
/* ===== 全局 CSS 变量 ===== */
:root {
  --c-primary: #6366f1;
  --c-primary-light: #818cf8;
  --c-primary-dark: #4f46e5;
  --c-accent: #f59e0b;
  --c-success: #10b981;
  --c-danger: #ef4444;
  --c-warning: #f59e0b;
  --c-bg: #f1f5f9;
  --c-bg-card: #ffffff;
  --c-text: #1e293b;
  --c-text-secondary: #64748b;
  --c-border: #e2e8f0;
  --c-sidebar: #1e1b4b;
  --c-sidebar-hover: #312e81;
  --shadow-sm: 0 1px 3px rgba(0,0,0,.06), 0 1px 2px rgba(0,0,0,.04);
  --shadow-md: 0 4px 12px rgba(0,0,0,.08), 0 2px 4px rgba(0,0,0,.04);
  --shadow-lg: 0 10px 30px rgba(0,0,0,.1), 0 4px 8px rgba(0,0,0,.05);
  --radius-sm: 8px;
  --radius-md: 12px;
  --radius-lg: 16px;
  --transition: 0.25s cubic-bezier(0.4, 0, 0.2, 1);
}

/* ===== 全局重置 ===== */
* { margin: 0; padding: 0; box-sizing: border-box; }
html, body, #app { height: 100%; font-family: 'Inter', 'PingFang SC', 'Microsoft YaHei', sans-serif; }

/* ===== Element Plus 主题覆盖 ===== */
:root {
  --el-color-primary: var(--c-primary);
  --el-color-primary-light-3: var(--c-primary-light);
  --el-color-primary-dark-2: var(--c-primary-dark);
  --el-color-success: var(--c-success);
  --el-color-warning: var(--c-warning);
  --el-color-danger: var(--c-danger);
  --el-border-radius-base: var(--radius-sm);
  --el-border-radius-round: 40px;
  --el-box-shadow-light: var(--shadow-sm);
  --el-box-shadow: var(--shadow-md);
  --el-bg-color-page: var(--c-bg);
  --el-bg-color: var(--c-bg-card);
  --el-text-color-primary: var(--c-text);
  --el-text-color-regular: var(--c-text);
  --el-text-color-secondary: var(--c-text-secondary);
}

/* ===== Element Plus 组件增强 ===== */
/* 卡片 */
.el-card {
  border-radius: var(--radius-md) !important;
  border: none !important;
  box-shadow: var(--shadow-sm) !important;
  transition: box-shadow var(--transition);
  overflow: hidden;
}
.el-card:hover { box-shadow: var(--shadow-md) !important; }
.el-card__header {
  border-bottom: 1px solid var(--c-border) !important;
  padding: 16px 20px !important;
  font-weight: 700;
  font-size: 15px;
  color: var(--c-text);
  background: #fff;
  position: relative;
}
.el-card__header::before {
  content: '';
  position: absolute;
  left: 0; top: 50%; transform: translateY(-50%);
  width: 4px; height: 20px;
  background: linear-gradient(180deg, var(--c-primary), var(--c-primary-light));
  border-radius: 0 3px 3px 0;
}

/* 按钮 */
.el-button {
  border-radius: var(--radius-sm) !important;
  font-weight: 500;
  transition: all var(--transition);
  letter-spacing: 0.3px;
}
.el-button--primary {
  background: linear-gradient(135deg, var(--c-primary), var(--c-primary-dark)) !important;
  border: none !important;
  box-shadow: 0 2px 8px rgba(99,102,241,.35);
}
.el-button--primary:hover {
  box-shadow: 0 4px 16px rgba(99,102,241,.5);
  transform: translateY(-1px);
}
.el-button--primary:active { transform: translateY(0); }
.el-button--danger { box-shadow: 0 2px 8px rgba(239,68,68,.25); }
.el-button--danger:hover { box-shadow: 0 4px 16px rgba(239,68,68,.4); transform: translateY(-1px); }
.el-button--danger:active { transform: translateY(0); }
.el-button--warning { box-shadow: 0 2px 8px rgba(245,158,11,.25); }

/* 表格 */
.el-table {
  border-radius: var(--radius-sm) !important;
  --el-table-border-color: transparent;
  --el-table-tr-bg-color: transparent;
}
/* 去掉 el-table border 属性的双边框 */
.el-table--border::after,
.el-table--border::before,
.el-table--border .el-table__inner-wrapper::after {
  display: none;
}
.el-table--border .el-table__cell {
  border-right: none !important;
  border-bottom: 1px solid var(--c-border) !important;
}
.el-table th.el-table__cell {
  background: #f8fafc !important;
  color: var(--c-text-secondary);
  font-weight: 600;
  font-size: 12px;
  text-transform: uppercase;
  letter-spacing: 0.8px;
  border-bottom: 2px solid var(--c-border) !important;
  padding: 12px 0 !important;
}
.el-table .el-table__row:hover > td.el-table__cell {
  background: #eef2ff !important;
}
.el-table td.el-table__cell {
  border-bottom: 1px solid var(--c-border) !important;
  padding: 10px 0 !important;
}

/* 对话框 */
.el-dialog {
  border-radius: var(--radius-md) !important;
  box-shadow: var(--shadow-lg) !important;
}
.el-dialog__header {
  border-bottom: 1px solid var(--c-border);
  margin-right: 0 !important;
  padding: 20px 24px !important;
}
.el-dialog__title { font-weight: 700; font-size: 17px; color: var(--c-text); }
.el-dialog__body { padding: 24px !important; }
.el-dialog__footer { padding: 16px 24px !important; border-top: 1px solid var(--c-border); }

/* 输入框 */
.el-input__wrapper {
  border-radius: var(--radius-sm) !important;
  box-shadow: none !important;
  border: 1px solid var(--c-border);
  transition: all var(--transition);
}
.el-input__wrapper:hover { border-color: var(--c-primary-light); }
.el-input.is-focus .el-input__wrapper { border-color: var(--c-primary); box-shadow: 0 0 0 3px rgba(99,102,241,.12) !important; }
.el-select .el-input__wrapper { border-radius: var(--radius-sm) !important; }
.el-textarea__inner { border-radius: var(--radius-sm); border-color: var(--c-border); }
.el-textarea__inner:focus { border-color: var(--c-primary); box-shadow: 0 0 0 3px rgba(99,102,241,.12); }

/* 分页 */
.el-pagination { font-weight: 500; }
.el-pagination .el-pager li.is-active {
  background: var(--c-primary) !important;
  border-radius: var(--radius-sm) !important;
}

/* 标签 */
.el-tag { border-radius: 6px !important; font-weight: 500; }

/* 面包屑 */
.el-breadcrumb { font-size: 14px; }
.el-breadcrumb__inner { color: var(--c-text-secondary) !important; font-weight: 500; }
.el-breadcrumb__item:last-child .el-breadcrumb__inner { color: var(--c-text) !important; font-weight: 600; }

/* 消息提示 */
.el-message { border-radius: var(--radius-sm) !important; box-shadow: var(--shadow-md) !important; }

/* 加载 */
.el-loading-mask { border-radius: var(--radius-md); }

/* ===== 页面过渡动画 ===== */
.fade-page-enter-active,
.fade-page-leave-active { transition: opacity 0.2s ease, transform 0.2s ease; }
.fade-page-enter-from { opacity: 0; transform: translateY(8px); }
.fade-page-leave-to { opacity: 0; transform: translateY(-8px); }

/* ===== 公共页面容器 ===== */
.page-container {
  padding: 0;
  animation: pageIn 0.35s ease;
}
@keyframes pageIn {
  from { opacity: 0; transform: translateY(12px); }
  to { opacity: 1; transform: translateY(0); }
}
.card-header { display: flex; justify-content: space-between; align-items: center; }
.header-right { display: flex; gap: 10px; align-items: center; }

/* ===== 滚动条美化 ===== */
::-webkit-scrollbar { width: 6px; height: 6px; }
::-webkit-scrollbar-track { background: transparent; }
::-webkit-scrollbar-thumb { background: #cbd5e1; border-radius: 3px; }
::-webkit-scrollbar-thumb:hover { background: #94a3b8; }
</style>

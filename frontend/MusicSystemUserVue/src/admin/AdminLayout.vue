<template>
  <div class="admin-shell">
    <admin-header />
    <div class="admin-main">
      <admin-aside />
      <section class="admin-content">
        <router-view />
      </section>
    </div>
  </div>
</template>

<script>
import AdminHeader from './AdminHeader';
import AdminAside from './AdminAside';

export default {
  name: 'AdminLayout',
  components: {
    AdminHeader,
    AdminAside
  }
};
</script>

<style scoped>
.admin-shell {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background:
    radial-gradient(circle at top right, rgba(59, 130, 246, 0.08), transparent 24%),
    linear-gradient(180deg, #f8fafc 0%, #eef2ff 100%);
}

.admin-main {
  display: grid;
  grid-template-columns: 240px minmax(0, 1fr);
  flex: 1;
  gap: 24px;
  padding: 24px;
  align-items: start;
}

.admin-content {
  min-width: 0;
  min-height: calc(100vh - 128px);
  padding: 28px;
  border: 1px solid rgba(148, 163, 184, 0.18);
  border-radius: 28px;
  background: rgba(255, 255, 255, 0.82);
  box-shadow: 0 24px 60px rgba(15, 23, 42, 0.08);
  backdrop-filter: blur(10px);
}

@media (max-width: 960px) {
  .admin-main {
    grid-template-columns: 1fr;
  }

  .admin-content {
    min-height: auto;
  }
}
</style>

<style lang="scss">
.admin-shell .toolbar {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 20px;
  margin-bottom: 24px;
  padding: 24px 28px;
  border: 1px solid rgba(148, 163, 184, 0.18);
  border-radius: 24px;
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.94), rgba(239, 246, 255, 0.88));
  box-shadow: 0 18px 38px rgba(15, 23, 42, 0.06);
}

.admin-shell .toolbar h2 {
  margin: 0;
  font-size: 28px;
  line-height: 1.2;
  color: #0f172a;
}

.admin-shell .toolbar p {
  margin: 10px 0 0;
  color: #64748b;
  line-height: 1.6;
}

.admin-shell .toolbar-actions {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: flex-end;
  gap: 12px;
}

.admin-shell .search-input {
  min-width: 240px;
}

.admin-shell .el-input__inner,
.admin-shell .el-textarea__inner,
.admin-shell .el-date-editor.el-input__inner {
  border-radius: 14px;
  border-color: rgba(148, 163, 184, 0.28);
  background: rgba(255, 255, 255, 0.9);
  transition: border-color 0.2s ease, box-shadow 0.2s ease, background-color 0.2s ease;
}

.admin-shell .el-input__inner,
.admin-shell .el-date-editor.el-input__inner {
  height: 42px;
  line-height: 42px;
}

.admin-shell .el-input__inner:focus,
.admin-shell .el-textarea__inner:focus {
  border-color: rgba(59, 130, 246, 0.65);
  box-shadow: 0 0 0 4px rgba(59, 130, 246, 0.12);
}

.admin-shell .el-button,
.admin-shell .el-button--mini,
.admin-shell .el-button--small {
  height: 40px;
  min-width: 72px;
  padding: 0 18px;
  border-radius: 12px;
  font-size: 14px;
  font-weight: 600;
  line-height: 1;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  transition: transform 0.2s ease, box-shadow 0.2s ease, background-color 0.2s ease, border-color 0.2s ease;
}

.admin-shell .toolbar .el-button,
.admin-shell .el-dialog__footer .el-button,
.admin-shell .admin-actions .el-button {
  min-width: 96px;
}

.admin-shell .el-table .el-button,
.admin-shell .el-upload .el-button {
  min-width: 72px;
  padding: 0 14px;
}

.admin-shell .el-button [class*="el-icon-"] {
  display: none;
}

.admin-shell .el-button > i,
.admin-shell .el-button [class*="icon-"],
.admin-shell .el-button [class*="icon-"]::before,
.admin-shell .el-button [class*="el-icon-"]::before,
.admin-shell .el-button--danger::before {
  display: none !important;
  content: none !important;
}

.admin-shell .el-button:hover {
  transform: translateY(-1px);
}

.admin-shell .el-button--default {
  color: #334155;
  border-color: rgba(148, 163, 184, 0.3);
  background: rgba(255, 255, 255, 0.88);
}

.admin-shell .el-button--primary {
  border-color: #2563eb;
  background: linear-gradient(135deg, #2563eb, #3b82f6);
  box-shadow: 0 14px 28px rgba(37, 99, 235, 0.2);
}

.admin-shell .el-button--success {
  border-color: #0f9f6e;
  background: linear-gradient(135deg, #059669, #10b981);
  box-shadow: 0 14px 28px rgba(5, 150, 105, 0.18);
}

.admin-shell .el-button--danger {
  border-color: #dc2626;
  background: linear-gradient(135deg, #dc2626, #ef4444);
  box-shadow: 0 14px 28px rgba(220, 38, 38, 0.16);
}

.admin-shell .el-button--danger.is-plain {
  color: #dc2626;
  border-color: rgba(248, 113, 113, 0.42);
  background: rgba(254, 242, 242, 0.96);
  box-shadow: none;
}

.admin-shell .el-upload {
  display: inline-flex;
}

.admin-shell .el-table {
  overflow: hidden;
  border: 1px solid rgba(148, 163, 184, 0.18);
  border-radius: 22px;
  background: rgba(255, 255, 255, 0.92);
  box-shadow: 0 18px 38px rgba(15, 23, 42, 0.06);
}

.admin-shell .el-table::before,
.admin-shell .el-table__fixed::before,
.admin-shell .el-table__fixed-right::before {
  display: none;
}

.admin-shell .el-table th {
  background: #f8fafc;
}

.admin-shell .el-table th > .cell {
  color: #475569;
  font-weight: 700;
}

.admin-shell .el-table td,
.admin-shell .el-table th {
  padding: 10px 0;
}

.admin-shell .el-table .cell {
  line-height: 1.6;
}

.admin-shell .thumb {
  border-radius: 16px;
  box-shadow: 0 14px 28px rgba(15, 23, 42, 0.1);
}

.admin-shell .el-dialog {
  border-radius: 24px;
  overflow: hidden;
}

.admin-shell .el-dialog__header {
  padding: 22px 24px 18px;
  border-bottom: 1px solid rgba(148, 163, 184, 0.14);
  background: linear-gradient(180deg, #f8fafc 0%, #ffffff 100%);
}

.admin-shell .el-dialog__title {
  color: #0f172a;
  font-weight: 700;
}

.admin-shell .el-dialog__body {
  padding: 24px;
}

.admin-shell .el-dialog__footer {
  padding: 16px 24px 24px;
  border-top: 1px solid rgba(148, 163, 184, 0.14);
}

.admin-shell .el-form-item__label {
  color: #475569;
  font-weight: 600;
}

.admin-shell .el-radio-group {
  display: flex;
  flex-wrap: wrap;
  gap: 14px;
}

.admin-shell .el-radio {
  margin-right: 0;
}

@media (max-width: 960px) {
  .admin-shell .toolbar {
    flex-direction: column;
    padding: 20px;
  }

  .admin-shell .toolbar-actions {
    width: 100%;
    justify-content: flex-start;
  }

  .admin-shell .search-input {
    min-width: 0;
    width: 100%;
  }
}
</style>

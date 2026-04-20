<template>
  <aside class="admin-aside">
    <div class="admin-aside__title">控制台</div>
    <el-menu
      class="admin-menu"
      :default-active="activeMenu"
      background-color="#111827"
      text-color="#d1d5db"
      active-text-color="#fff"
      router
    >
      <el-menu-item
        v-for="item in items"
        :key="item.path"
        :index="item.path"
      >
        <span>{{ item.label }}</span>
      </el-menu-item>
    </el-menu>
  </aside>
</template>

<script>
export default {
  name: 'AdminAside',
  data() {
    return {
      items: [
        { path: '/admin/info', label: '系统首页' },
        { path: '/admin/consumers', label: '用户管理' },
        { path: '/admin/singers', label: '歌手管理' },
        { path: '/admin/song-lists', label: '歌单管理' }
      ]
    };
  },
  computed: {
    activeMenu() {
      const path = this.$route.path;
      if (path.startsWith('/admin/consumers')) return '/admin/consumers';
      if (path.startsWith('/admin/singers')) return '/admin/singers';
      if (path.startsWith('/admin/song-lists')) return '/admin/song-lists';
      return '/admin/info';
    }
  }
};
</script>

<style scoped>
.admin-aside {
  width: 100%;
  min-height: calc(100vh - 128px);
  padding: 20px 16px;
  border-radius: 28px;
  background: linear-gradient(180deg, #0f172a 0%, #111827 100%);
  box-shadow: 0 24px 48px rgba(15, 23, 42, 0.18);
}

.admin-aside__title {
  margin-bottom: 16px;
  padding: 0 12px;
  color: rgba(255, 255, 255, 0.92);
  font-size: 13px;
  font-weight: 700;
  letter-spacing: 0.12em;
  text-transform: uppercase;
}

.admin-menu {
  border-right: 0;
  background: transparent !important;
}

.admin-aside ::v-deep .el-menu-item {
  height: 52px;
  line-height: 52px;
  margin-bottom: 8px;
  border-radius: 16px;
  font-size: 15px;
  font-weight: 600;
  transition: background-color 0.2s ease, transform 0.2s ease;
}

.admin-aside ::v-deep .el-menu-item:hover {
  background: rgba(255, 255, 255, 0.08) !important;
  transform: translateX(4px);
}

.admin-aside ::v-deep .el-menu-item.is-active {
  background: linear-gradient(135deg, #2563eb, #3b82f6) !important;
  box-shadow: 0 12px 24px rgba(37, 99, 235, 0.28);
}

@media (max-width: 960px) {
  .admin-aside {
    min-height: auto;
    padding: 16px;
  }
}
</style>

<template>
  <header class="admin-header">
    <div>
      <h1>音乐后台管理</h1>
    </div>
    <div class="admin-actions">
      <span class="admin-name">{{ displayName }}</span>
      <el-button @click="handleLogout">退出登录</el-button>
    </div>
  </header>
</template>

<script>
import { logout as logoutRequest } from '../api/index';

export default {
  name: 'AdminHeader',
  computed: {
    displayName() {
      return this.$store.getters.username || '管理员';
    }
  },
  methods: {
    async handleLogout() {
      try {
        await logoutRequest();
      } catch (e) {
      }
      this.$store.commit('setLoginIn', false);
      this.$store.commit('setIsActive', false);
      this.$store.commit('clearUserInfo');
      this.$store.commit('setActiveName', '首页');
      this.$router.replace('/');
    }
  }
};
</script>

<style scoped>
.admin-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 24px 0;
  color: #0f172a;
}

.admin-header h1 {
  margin: 0;
  font-size: 30px;
  font-weight: 700;
}

.admin-actions {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 14px;
  border: 1px solid rgba(148, 163, 184, 0.24);
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.72);
  box-shadow: 0 10px 24px rgba(15, 23, 42, 0.06);
}

.admin-name {
  color: #334155;
  font-size: 16px;
  font-weight: 700;
}

@media (max-width: 768px) {
  .admin-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
}
</style>

<template>
  <div class="the-header">
    <div class="header-shell">
      <div class="header-logo" @click="goHome">
        <span class="logo-mark">M</span>
        <div class="logo-copy">
          <strong>音乐</strong>
          <span>沉浸式音乐空间</span>
        </div>
      </div>
      <ul class="navbar">
        <li
          v-for="item in navMsg"
          :key="item.path"
          :class="{ active: isNavActive(item) }"
          @click="goPage(item.path, item.name)"
        >
          {{ item.name }}
        </li>
      </ul>
      <div class="header-actions">
        <div class="header-search">
          <input v-model="keywords" type="text" placeholder="搜索音乐" @keyup.enter="goSearch()">
          <div class="search-btn" @click="goSearch()">
            <i class="iconfont icon-r-find"></i>
          </div>
        </div>
        <ul v-show="!loginIn" class="auth-links">
          <li
            v-for="item in loginMsg"
            :key="item.path"
            :class="{ active: isNavActive(item) }"
            @click="goPage(item.path, item.name)"
          >
            {{ item.name }}
          </li>
        </ul>
        <div v-show="loginIn" class="header-right">
          <div id="user">
            <img :src="attachImageUrl(avator)">
          </div>
          <ul class="menu">
            <li v-for="(item, index) in menuList" :key="index" @click="goMenuList(item.path)">
              {{ item.name }}
            </li>
          </ul>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { mapGetters } from 'vuex';
import { logout as logoutRequest } from '../api/index';

export default {
  name: 'the-header',
  data() {
    return {
      navMsg: [
        { name: '首页', path: '/' },
        { name: '歌单', path: '/song-list' },
        { name: '歌手', path: '/singer' },
        { name: '我的音乐', path: '/my-music' },
        { name: '音频转谱', path: '/audio-to-score' }
      ],
      keywords: '',
      loginMsg: [
        { name: '登录', path: '/login-in' },
        { name: '注册', path: '/sign-up' }
      ],
      menuList: [
        { name: '设置', path: '/setting' },
        { name: '退出登录', path: 0 }
      ]
    };
  },
  watch: {
    $route: {
      immediate: true,
      handler(route) {
        if (route.path === '/search') {
          this.keywords = (route.query.keywords || '').trim();
          return;
        }
        this.keywords = '';
      }
    }
  },
  computed: {
    ...mapGetters([
      'activeName',
      'loginIn',
      'avator'
    ])
  },
  mounted() {
    const user = document.querySelector('#user');
    const menu = document.querySelector('.menu');
    if (!user || !menu) {
      return;
    }
    user.addEventListener('click', function(e) {
      menu.classList.add('show');
      e.stopPropagation();
    }, false);
    menu.addEventListener('click', function(e) {
      e.stopPropagation();
    }, false);
    document.addEventListener('click', function() {
      menu.classList.remove('show');
    }, false);
  },
  methods: {
    notify(title, type) {
      this.$notify({
        title,
        type
      });
    },
    isNavActive(item) {
      return this.$route.path === item.path || item.name === this.activeName;
    },
    goHome() {
      this.$store.commit('setActiveName', '首页');
      this.$router.push({ path: '/' });
    },
    goPage(path, name) {
      if (!this.loginIn && path === '/my-music') {
        this.notify('请先登录', 'warning');
      } else {
        this.$store.commit('setActiveName', name);
        this.$router.push({ path });
      }
    },
    goSearch() {
      const keywords = this.keywords.trim();
      this.$router.push({ path: '/search', query: { keywords } });
    },
    attachImageUrl(srcUrl) {
      return srcUrl ? this.$store.state.configure.HOST + srcUrl : '../assets/img/user.jpg';
    },
    async goMenuList(path) {
      if (path === 0) {
        try {
          await logoutRequest();
        } catch (e) {
        }
        this.$store.commit('setLoginIn', false);
        this.$store.commit('setIsActive', false);
        this.$store.commit('clearUserInfo');
        this.$store.commit('setActiveName', '首页');
        this.$router.replace('/');
      } else {
        this.$router.push({ path });
      }
    }
  }
};
</script>

<style lang="scss" scoped>
@import '../assets/css/the-header.scss';
</style>

<template>
  <div id="app" :class="appClass">
    <router-view v-if="isAdminRoute" />
    <template v-else>
      <the-header />
      <router-view class="music-content" />
      <template v-if="!isAuthRoute">
        <song-audio />
        <the-aside />
        <play-bar ref="playBar" />
        <scroll-top />
        <the-footer />
      </template>
    </template>
  </div>
</template>

<script>
import TheHeader from './components/TheHeader';
import ScrollTop from './components/ScrollTop';
import TheFooter from './components/TheFooter';
import SongAudio from './components/SongAudio';
import TheAside from './components/TheAside';
import PlayBar from './components/PlayBar';

export default {
  name: 'App',
  components: {
    TheHeader,
    ScrollTop,
    SongAudio,
    TheAside,
    TheFooter,
    PlayBar
  },
  computed: {
    appClass() {
      if (this.isAdminRoute) {
        return 'app-admin';
      }

      if (this.isAuthRoute) {
        return 'app-auth';
      }

      return 'app-default';
    },
    isAdminRoute() {
      return this.$route.matched.some(record => record.meta && record.meta.adminRoute);
    },
    isAuthRoute() {
      return this.$route.matched.some(record => record.meta && record.meta.authRoute);
    }
  }
};
</script>

<style lang="scss">
@import './assets/css/app.scss';
</style>

import Vue from 'vue';
import Router from 'vue-router';
import Home from '@/pages/Home';
import MyMusic from '@/pages/MyMusic';
import Singer from '@/pages/Singer';
import SongList from '@/pages/SongList';
import Search from '@/pages/Search';
import Lyric from '@/pages/Lyric';
import SignUp from '@/pages/SignUp';
import LoginIn from '@/pages/LoginIn';
import Setting from '@/pages/Setting';
import SingerAlbum from '@/pages/SingerAlbum';
import SongListAlbum from '@/pages/SongListAlbum';
import AudioToScore from '@/pages/AudioToScore';
import AdminLayout from '@/admin/AdminLayout';
import AdminInfoPage from '@/admin/AdminInfoPage';
import AdminConsumerPage from '@/admin/AdminConsumerPage';
import AdminSingerPage from '@/admin/AdminSingerPage';
import AdminSongListPage from '@/admin/AdminSongListPage';
import AdminSongPage from '@/admin/AdminSongPage';
import AdminListSongPage from '@/admin/AdminListSongPage';
import AdminCollectPage from '@/admin/AdminCollectPage';
import AdminCommentPage from '@/admin/AdminCommentPage';
import store from '@/store/index';
import { getLoginStatus } from '@/api/index';

Vue.use(Router);

const router = new Router({
  routes: [
    { path: '/', name: 'home', component: Home },
    { path: '/my-music', name: 'my-music', component: MyMusic },
    { path: '/singer', name: 'singer', component: Singer },
    { path: '/song-list', name: 'song-list', component: SongList },
    { path: '/search', name: 'search', component: Search },
    { path: '/lyric', name: 'lyric', component: Lyric },
    { path: '/sign-up', name: 'sign-up', component: SignUp, meta: { authRoute: true } },
    { path: '/login-in', name: 'login-in', component: LoginIn, meta: { authRoute: true } },
    { path: '/setting', name: 'setting', component: Setting },
    { path: '/singer-album/:id', name: 'singer-album', component: SingerAlbum },
    { path: '/song-list-album/:id', name: 'song-list-album', component: SongListAlbum },
    { path: '/audio-to-score', name: 'audio-to-score', component: AudioToScore },
    {
      path: '/admin',
      component: AdminLayout,
      meta: { requiresAdmin: true, adminRoute: true },
      children: [
        { path: '', redirect: 'info' },
        { path: 'info', component: AdminInfoPage, meta: { requiresAdmin: true, adminRoute: true } },
        { path: 'consumers', component: AdminConsumerPage, meta: { requiresAdmin: true, adminRoute: true } },
        { path: 'consumers/:id/collects', component: AdminCollectPage, meta: { requiresAdmin: true, adminRoute: true } },
        { path: 'singers', component: AdminSingerPage, meta: { requiresAdmin: true, adminRoute: true } },
        { path: 'singers/:id/songs', component: AdminSongPage, meta: { requiresAdmin: true, adminRoute: true } },
        { path: 'song-lists', component: AdminSongListPage, meta: { requiresAdmin: true, adminRoute: true } },
        { path: 'song-lists/:id/songs', component: AdminListSongPage, meta: { requiresAdmin: true, adminRoute: true } },
        { path: 'song-lists/:id/comments', component: AdminCommentPage, meta: { requiresAdmin: true, adminRoute: true } }
      ]
    }
  ],
  scrollBehavior() {
    return { x: 0, y: 0 };
  }
});

function clearAuthState() {
  store.commit('setLoginIn', false);
  store.commit('setIsActive', false);
  store.commit('clearUserInfo');
}

function applyAuthState(userMsg) {
  const role = Number((userMsg && userMsg.role) || 0);
  store.commit('setLoginIn', true);
  store.commit('setUserId', userMsg.id);
  store.commit('setUsername', userMsg.username);
  store.commit('setAvator', userMsg.avator || '/img/user.jpg');
  store.commit('setRole', role);
  return role;
}

function resolveRoute(to, next, loginIn, role) {
  const isAdmin = role === 1;
  const isAdminRoute = to.matched.some(record => record.meta && record.meta.adminRoute);
  const requiresAdmin = to.matched.some(record => record.meta && record.meta.requiresAdmin);

  if (requiresAdmin && (!loginIn || !isAdmin)) {
    next('/login-in');
    return;
  }

  if (to.path === '/login-in' && loginIn) {
    next(isAdmin ? '/admin/info' : '/');
    return;
  }

  if (loginIn && isAdmin && !isAdminRoute) {
    next('/admin/info');
    return;
  }

  next();
}

router.beforeEach((to, from, next) => {
  getLoginStatus()
    .then(res => {
      let loginIn = false;
      let role = null;

      if (res && res.code === 1 && res.userMsg) {
        loginIn = true;
        role = applyAuthState(res.userMsg);
      } else {
        clearAuthState();
      }

      resolveRoute(to, next, loginIn, role);
    })
    .catch(() => {
      clearAuthState();
      resolveRoute(to, next, false, null);
    });
});

export default router;

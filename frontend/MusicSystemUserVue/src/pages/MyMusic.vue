<template>
  <div class="my-music module-page">
    <section class="module-hero">
      <span class="module-hero__kicker">个人空间</span>
      <div class="module-hero__row">
        <div>
          <h1 class="module-hero__title">我的音乐</h1>
        </div>
        <div class="module-hero__stats">
          <span class="module-hero__stat-value">{{ displaySongs.length }}</span>
          <span class="module-hero__stat-label">{{ currentCountLabel }}</span>
        </div>
      </div>
    </section>
    <div class="module-shell profile-shell">
      <div class="profile-side">
        <div class="album-slide">
          <div class="album-img">
            <img :src="attachImageUrl(avator)">
          </div>
          <ul class="album-info">
            <li><span class="info-label">昵称</span><span class="info-value">{{ username }}</span></li>
            <li><span class="info-label">性别</span><span class="info-value">{{ userSex }}</span></li>
            <li><span class="info-label">生日</span><span class="info-value">{{ birth }}</span></li>
            <li><span class="info-label">地区</span><span class="info-value">{{ location }}</span></li>
          </ul>
        </div>

        <div class="playlist-panel">
          <div class="playlist-panel__header">
            <div>
              <span class="playlist-panel__kicker">歌单管理</span>
              <h3 class="playlist-panel__title">我的歌单</h3>
            </div>
            <button class="playlist-panel__create" @click="createSongList">新建</button>
          </div>

          <ul class="playlist-panel__list">
            <li
              class="playlist-panel__item"
              :class="{ active: selectedTab === 'collect' }"
              @click="selectCollectList"
            >
              <div class="playlist-panel__entry">
                <span class="playlist-panel__name">我的收藏</span>
                <span class="playlist-panel__meta">{{ collectList.length }} 首</span>
              </div>
            </li>
            <li
              v-for="item in userSongLists"
              :key="item.id"
              class="playlist-panel__item"
              :class="{ active: activeSongList && activeSongList.id === item.id }"
            >
              <div class="playlist-panel__entry" @click="selectUserSongList(item)">
                <span class="playlist-panel__name">{{ item.title }}</span>
              </div>
              <button class="playlist-panel__delete" @click.stop="deleteSongList(item)">
                删除
              </button>
            </li>
          </ul>
        </div>
      </div>

      <div class="album-content">
        <div class="album-title">
          <span class="album-title__kicker">{{ currentDescriptionKicker }}</span>
          <p>{{ currentDescription }}</p>
        </div>
        <div class="songs-body">
          <album-content :songList="displaySongs">
            <template slot="title">{{ currentViewTitle }}</template>
          </album-content>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { mixin } from '../mixins';
import { mapGetters } from 'vuex';
import {
  createUserSongList,
  deleteUserSongList,
  getCollectOfUserId,
  getUserOfId,
  getUserSongListOfUserId,
  getUserSongListSongDetail,
  songOfSongId
} from '../api/index';
import AlbumContent from "../components/AlbumContent";

export default {
  name: 'my-music',
  mixins: [mixin],
  components: {
    AlbumContent
  },
  data() {
    return {
      avator: '',
      username: '',
      userSex: '',
      birth: '',
      location: '',
      introduction: '',
      collection: [],
      collectList: [],
      userSongLists: [],
      selectedTab: 'collect',
      activeSongList: null,
      playlistSongs: [],
    }
  },
  computed: {
    ...mapGetters([
      'userId',
    ]),
    displaySongs() {
      return this.selectedTab === 'collect' ? this.collectList : this.playlistSongs;
    },
    currentViewTitle() {
      return this.selectedTab === 'collect'
        ? '我的收藏'
        : (this.activeSongList ? this.activeSongList.title : '我的歌单');
    },
    currentCountLabel() {
      return this.selectedTab === 'collect' ? '收藏歌曲数' : '歌单歌曲数';
    },
    currentDescriptionKicker() {
      return this.selectedTab === 'collect' ? '个性签名' : '当前歌单';
    },
    currentDescription() {
      if (this.selectedTab === 'collect') {
        return this.introduction || '这个人很酷，还没有留下签名。';
      }
      if (!this.activeSongList) {
        return '请选择一个歌单查看其中的歌曲。';
      }
      return `正在查看「${this.activeSongList.title}」中的歌曲。`;
    }
  },
  mounted() {
    this.getMsg(this.userId);
    this.getCollection(this.userId);
    this.getUserSongLists(this.userId);
  },
  methods: {
    getMsg(userId) {
      getUserOfId(userId)
        .then(res => {
          this.avator = res.avator;
          this.username = res.username;
          if (res.sex === 0) {
            this.userSex = '女';
          } else if (res.sex === 1) {
            this.userSex = '男';
          } else {
            this.userSex = '未知';
          }
          this.birth = res.birth ? this.attachBirth(res.birth) : '';
          this.location = res.location;
          this.introduction = res.introduction;
        })
        .catch(err => {
          console.log(err);
        })
    },
    async getCollection(userId) {
      try {
        const res = await getCollectOfUserId(userId);
        this.collection = res || [];
        const songRequests = this.collection
          .filter(item => item.songId)
          .map(item => songOfSongId(item.songId));
        this.collectList = await Promise.all(songRequests);
      } catch (err) {
        console.log(err);
      }
    },
    async getUserSongLists(userId) {
      try {
        const res = await getUserSongListOfUserId(userId);
        this.userSongLists = res || [];
        if (this.selectedTab === 'playlist' && this.activeSongList) {
          const matched = this.userSongLists.find(item => item.id === this.activeSongList.id);
          if (matched) {
            this.activeSongList = matched;
          } else {
            this.selectCollectList();
          }
        }
      } catch (err) {
        console.log(err);
      }
    },
    selectCollectList() {
      this.selectedTab = 'collect';
      this.activeSongList = null;
      this.playlistSongs = [];
    },
    async selectUserSongList(item) {
      try {
        const res = await getUserSongListSongDetail(item.id);
        this.selectedTab = 'playlist';
        this.activeSongList = item;
        this.playlistSongs = res || [];
      } catch (err) {
        console.log(err);
      }
    },
    async createSongList() {
      try {
        const { value } = await this.$prompt('请输入歌单名称', '创建歌单', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          inputPattern: /\S+/,
          inputErrorMessage: '歌单名称不能为空'
        });
        const title = value.trim();
        const params = new URLSearchParams();
        params.append('userId', this.userId);
        params.append('title', title);
        const res = await createUserSongList(params);
        if (res.code === 1) {
          this.notify('歌单创建成功', 'success');
          await this.getUserSongLists(this.userId);
          const matched = this.userSongLists.find(item => item.title === title);
          if (matched) {
            await this.selectUserSongList(matched);
          }
        } else if (res.code === 2) {
          this.notify('歌单名称已存在', 'warning');
        } else {
          this.notify('歌单创建失败', 'error');
        }
      } catch (err) {
        if (err !== 'cancel') {
          console.log(err);
        }
      }
    },
    deleteSongList(item) {
      this.$confirm(`确定删除歌单「${item.title}」吗？`, '删除歌单', {
        confirmButtonText: '删除',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        const res = await deleteUserSongList(item.id, this.userId);
        if (res.code === 1) {
          if (this.activeSongList && this.activeSongList.id === item.id) {
            this.selectCollectList();
          }
          await this.getUserSongLists(this.userId);
          this.notify('歌单删除成功', 'success');
        } else {
          this.notify('歌单删除失败', 'error');
        }
      }).catch(() => {});
    }
  }
}
</script>

<style lang="scss" scoped>
@import '../assets/css/my-music.scss';
</style>

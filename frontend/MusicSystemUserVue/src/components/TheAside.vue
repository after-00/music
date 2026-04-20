<template>
  <transition name="slide-fade">
    <div class="the-aside" v-if="showAside" @click.stop>
      <div class="aside-header">
        <div>
          <h2 class="title">
            播放列表
            <span>{{ playList.length }} 首</span>
          </h2>
        </div>
        <button type="button" class="close-btn" @click="closeAside">{{ closeButtonLabel }}</button>
      </div>

      <div class="aside-meta" v-if="title">
        <span class="current-tip">
          当前：{{ title }}
        </span>
      </div>

      <ul
        class="menus"
        :class="{ 'menus--scrollable': playList.length > 2 }"
        v-if="playList.length"
      >
        <li
          v-for="(item, index) in playList"
          :key="item.id"
          :class="{ 'is-play': id === item.id }"
          @click="playAt(index)"
        >
          <div class="song-main">
            <span class="song-index">{{ formatIndex(index) }}</span>
            <div class="song-copy">
              <span class="song-name">{{ replaceFName(item.name) }}</span>
              <span class="song-artist">{{ replaceLName(item.name) }}</span>
            </div>
          </div>
          <div class="song-actions">
            <button
              type="button"
              class="playlist-action-btn playlist-action-btn--add"
              @click.stop="openSongListDialog(item)"
            >
              <span class="playlist-action-btn__label">{{ addButtonLabel }}</span>
            </button>
            <button
              type="button"
              class="playlist-action-btn playlist-action-btn--remove"
              @click.stop="removeAt(index)"
            >
              <span class="playlist-action-btn__label">{{ removeButtonLabel }}</span>
            </button>
          </div>
        </li>
      </ul>

      <div v-else class="empty-tip">
        暂无歌曲，去歌单里点一首开始播放吧。
      </div>

      <div class="footer-btn" v-if="playList.length">
        <button type="button" class="ghost-btn" @click="closeAside">收起</button>
        <button type="button" class="primary-btn" @click="clearList">清空列表</button>
      </div>

      <el-dialog
        title="添加到我的歌单"
        :visible.sync="songListDialogVisible"
        width="420px"
        append-to-body
      >
        <div class="playlist-picker">
          <div class="playlist-picker__header">
            <span class="playlist-picker__tip">
              {{ activeSong ? `将《${replaceFName(activeSong.name)}》添加到：` : '请选择歌单' }}
            </span>
            <button class="playlist-picker__create" @click="createSongList">新建歌单</button>
          </div>
          <ul v-if="userSongLists.length" class="playlist-picker__list">
            <li v-for="item in userSongLists" :key="item.id" class="playlist-picker__item">
              <span class="playlist-picker__name">{{ item.title }}</span>
              <button class="playlist-picker__add" @click="addCurrentSongToList(item)">添加</button>
            </li>
          </ul>
          <div v-else class="playlist-picker__empty">
            还没有自建歌单，先创建一个吧。
          </div>
        </div>
      </el-dialog>
    </div>
  </transition>
</template>

<script>
import { mapGetters } from "vuex"
import {
  addSongToUserSongList,
  createUserSongList,
  getUserSongListOfUserId
} from "../api/index"

export default {
  name: "the-aside",
  data() {
    return {
      songListDialogVisible: false,
      userSongLists: [],
      activeSong: null,
      closeButtonLabel: "\u5173\u95ed",
      addButtonLabel: "\u52a0\u5165\u6b4c\u5355",
      removeButtonLabel: "\u79fb\u9664"
    }
  },
  computed: {
    ...mapGetters({
      showAside: "showAside",
      playList: "playList",
      id: "id",
      listIndex: "listIndex",
      title: "title",
      loginIn: "loginIn",
      userId: "userId"
    })
  },
  mounted() {
    document.addEventListener("click", this.handleOutsideClick, true)
  },
  beforeDestroy() {
    document.removeEventListener("click", this.handleOutsideClick, true)
  },
  methods: {
    handleOutsideClick(event) {
      if (this.songListDialogVisible) {
        return
      }

      if (this.$el && this.$el.contains(event.target)) {
        return
      }

      this.closeAside()
    },
    closeAside() {
      this.$store.commit("setShowAside", false)
    },
    replaceLName(name) {
      const arr = name.split("-")
      return arr[0]
    },
    replaceFName(name) {
      const arr = name.split("-")
      return arr[1] || name
    },
    formatIndex(index) {
      return `${index + 1}`.padStart(2, "0")
    },
    playAt(index) {
      const playBar = this.$root.$refs.playBar

      if (playBar && playBar.playQueueIndex) {
        playBar.playQueueIndex(index)
        return
      }

      const item = this.playList[index]
      if (!item) {
        return
      }

      this.$store.commit("setId", item.id)
      this.$store.commit("setUrl", this.$store.state.configure.HOST + item.url)
      this.$store.commit("setPicUrl", this.$store.state.configure.HOST + item.pic)
      this.$store.commit("setListIndex", index)
      this.$store.commit("setTitle", this.replaceFName(item.name))
      this.$store.commit("setArtist", this.replaceLName(item.name))
      this.$store.commit("setIsPlay", true)
    },
    removeAt(index) {
      const playBar = this.$root.$refs.playBar
      if (playBar && playBar.removeFromPlayList) {
        playBar.removeFromPlayList(index)
        return
      }

      this.$store.commit("removeFromPlayList", index)
    },
    clearList() {
      const playBar = this.$root.$refs.playBar
      if (playBar && playBar.clearPlayList) {
        playBar.clearPlayList()
        return
      }

      this.$store.commit("clearPlayList")
      this.$store.commit("setId", "")
      this.$store.commit("setUrl", "")
      this.$store.commit("setPicUrl", "")
      this.$store.commit("setTitle", "")
      this.$store.commit("setArtist", "")
      this.$store.commit("setLyric", [])
      this.$store.commit("setIsPlay", false)
      this.$store.commit("setListIndex", null)
    },
    async fetchUserSongLists() {
      const res = await getUserSongListOfUserId(this.userId)
      this.userSongLists = [...(res || [])]
    },
    async openSongListDialog(item) {
      if (!this.loginIn) {
        this.$notify({
          title: "请先登录",
          type: "warning"
        })
        return
      }

      this.activeSong = item
      await this.fetchUserSongLists()
      this.songListDialogVisible = true
    },
    async createSongList() {
      try {
        const { value } = await this.$prompt("请输入歌单名称", "创建歌单", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          inputPattern: /\S+/,
          inputErrorMessage: "歌单名称不能为空"
        })
        const params = new URLSearchParams()
        params.append("userId", this.userId)
        params.append("title", value.trim())
        const res = await createUserSongList(params)
        if (res.code === 1) {
          await this.fetchUserSongLists()
          this.$forceUpdate()
          this.$notify({
            title: "歌单创建成功",
            type: "success"
          })
        } else if (res.code === 2) {
          this.$notify({
            title: "歌单名称已存在",
            type: "warning"
          })
        } else {
          this.$notify({
            title: "歌单创建失败",
            type: "error"
          })
        }
      } catch (err) {
        if (err !== "cancel") {
          console.log(err)
        }
      }
    },
    async addCurrentSongToList(item) {
      if (!this.activeSong) {
        return
      }

      const params = new URLSearchParams()
      params.append("userId", this.userId)
      params.append("songListId", item.id)
      params.append("songId", this.activeSong.id)
      const res = await addSongToUserSongList(params)
      if (res.code === 1) {
        this.$notify({
          title: "已添加到歌单",
          type: "success"
        })
        this.songListDialogVisible = false
      } else if (res.code === 2) {
        this.$notify({
          title: "歌曲已在歌单中",
          type: "warning"
        })
      } else {
        this.$notify({
          title: "添加失败",
          type: "error"
        })
      }
    }
  }
}
</script>

<style lang="scss" scoped>
@import "../assets/css/the-aside.scss";
</style>

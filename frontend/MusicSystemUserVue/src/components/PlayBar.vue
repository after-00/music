<template>
  <div class="play-bar" :class="{ show: !toggle }">
    <div
      class="item-up"
      :class="{ turn: toggle }"
      @click="toggle = !toggle"
    >
      <svg class="icon">
        <use xlink:href="#icon-jiantou-shang-cuxiantiao"></use>
      </svg>
    </div>
    <div class="kongjian">
      <div class="transport-group">
        <div class="item" @click="prev">
          <svg class="icon">
            <use xlink:href="#icon-ziyuanldpi"></use>
          </svg>
        </div>
        <div class="item item-main" @click="togglePlay">
          <svg class="icon">
            <use :xlink:href="playButtonUrl"></use>
          </svg>
        </div>
        <div class="item" @click="next">
          <svg class="icon">
            <use xlink:href="#icon-ziyuanldpi1"></use>
          </svg>
        </div>
      </div>

      <div class="item-img" @click="toLyric">
        <img :src="coverSrc" alt="当前歌曲封面" />
      </div>

      <div class="playing-speed">
        <div class="current-time">{{ nowTime }}</div>
        <div class="progress-box">
          <div class="item-song-title">
            <div>{{ title || "未选择歌曲" }}</div>
            <div>{{ artist || "点击列表开始播放" }}</div>
          </div>
          <div
            ref="progress"
            class="progress"
            @mousemove="mousemove"
            @mouseleave="mouseup"
          >
            <div ref="bg" class="bg" @click="updatemove">
              <div
                ref="curProgress"
                class="cur-progress"
                :style="{ width: `${curLength}%` }"
              ></div>
            </div>
            <div
              ref="idot"
              class="idot"
              :style="{ left: `${curLength}%` }"
              @mousedown="mousedown"
              @mouseup="mouseup"
            ></div>
          </div>
        </div>
        <div class="left-time">{{ songTime }}</div>
      </div>

      <div class="toolbar-group">
        <button
          class="item item-mode"
          :class="[playMode]"
          @click="togglePlayMode"
        >
          <span class="mode-chip">{{ playModeText }}</span>
          <span class="mode-caption">{{ playModeCaption }}</span>
        </button>

        <div class="item item-volume" @click.stop="toggleVolumePanel">
          <svg v-if="volumePercent === 0" class="icon">
            <use xlink:href="#icon-yinliangjingyinheix"></use>
          </svg>
          <svg v-else class="icon">
            <use xlink:href="#icon-yinliang1"></use>
          </svg>
          <el-slider
            v-model="volumePercent"
            class="volume"
            :class="{ 'show-volume': showVolume }"
            :vertical="true"
          ></el-slider>
        </div>

        <div class="item" @click="collection">
          <svg :class="{ active: isActive }" class="icon">
            <use xlink:href="#icon-xihuan-shi"></use>
          </svg>
        </div>

        <div class="item" @click="share">
          <svg
            width="16"
            height="19"
            xmlns="http://www.w3.org/2000/svg"
            class="bi bi-share-fill"
          >
            <g class="layer">
              <path
                d="m11,2.5a2.5,2.5 0 1 1 0.6,1.63l-6.72,3.12a2.5,2.5 0 0 1 0,1.5l6.72,3.12a2.5,2.5 0 1 1 -0.48,0.88l-6.72,-3.12a2.5,2.5 0 1 1 0,-3.26l6.72,-3.12a2.5,2.5 0 0 1 -0.12,-0.75z"
              />
            </g>
          </svg>
        </div>

        <div class="item" @click="download">
          <svg class="icon">
            <use xlink:href="#icon-xiazai"></use>
          </svg>
        </div>

        <div class="item item-list" @click="changeAside">
          <svg class="icon">
            <use xlink:href="#icon-liebiao"></use>
          </svg>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { mapGetters } from "vuex"
import { download, setCollect, getCollectOfUserId } from "../api/index"

export default {
  name: "play-bar",
  data() {
    return {
      nowTime: "00:00",
      songTime: "00:00",
      curLength: 0,
      progressLength: 0,
      mouseStartX: 0,
      tag: false,
      volumePercent: 50,
      toggle: true,
      showVolume: false
    }
  },
  computed: {
    ...mapGetters({
      id: "id",
      url: "url",
      isPlay: "isPlay",
      playButtonUrl: "playButtonUrl",
      picUrl: "picUrl",
      title: "title",
      artist: "artist",
      duration: "duration",
      curTime: "curTime",
      showAside: "showAside",
      listIndex: "listIndex",
      playList: "playList",
      autoNext: "autoNext",
      loginIn: "loginIn",
      userId: "userId",
      isActive: "isActive",
      storedVolume: "volume",
      playMode: "playMode"
    }),
    coverSrc() {
      return this.picUrl || `${this.$store.state.configure.HOST}/img/unmusic.jpg`
    },
    playModeText() {
      return this.playMode === "shuffle" ? "随机播放" : "顺序播放"
    }
  },
  watch: {
    isPlay(value) {
      this.$store.commit("setPlayButtonUrl", value ? "#icon-zanting" : "#icon-bofang")
    },
    curTime() {
      this.nowTime = this.formatSeconds(this.curTime)
      this.songTime = this.formatSeconds(this.duration)
      this.curLength = this.duration ? (this.curTime / this.duration) * 100 : 0
    },
    volumePercent(value) {
      this.$store.commit("setVolume", value / 100)
    },
    storedVolume: {
      immediate: true,
      handler(value) {
        const nextValue = typeof value === "number" ? value : 0.5
        this.volumePercent = Math.round(nextValue * 100)
      }
    },
    autoNext() {
      this.next({ silent: true })
    }
  },
  mounted() {
    this.progressLength = this.$refs.progress.getBoundingClientRect().width
    document.addEventListener("click", this.handleDocumentClick, false)
  },
  beforeDestroy() {
    document.removeEventListener("click", this.handleDocumentClick, false)
  },
  methods: {
    handleDocumentClick() {
      this.showVolume = false
    },
    toggleVolumePanel() {
      this.showVolume = !this.showVolume
    },
    share() {
      if (!this.id) {
        this.notify("当前还没有选中的歌曲。", "error")
        return
      }

      const shareText = `分享一首《${this.title}》：${window.location.origin}/#/lyric?songId=${this.id}`
      this.copyToClip(shareText)
    },
    copyToClip(content) {
      if (navigator.clipboard && navigator.clipboard.writeText) {
        navigator.clipboard.writeText(content)
          .then(() => {
            this.notify("歌曲链接已复制。", "success")
          })
          .catch(() => {
            this.copyWithInput(content)
          })
        return
      }

      this.copyWithInput(content)
    },
    copyWithInput(content) {
      const input = document.createElement("input")
      input.setAttribute("value", content)
      document.body.appendChild(input)
      input.select()
      document.execCommand("copy")
      document.body.removeChild(input)
      this.notify("歌曲链接已复制。", "success")
    },
    notify(title, type) {
      this.$notify({
        title,
        type
      })
    },
    togglePlay() {
      if (!this.id) {
        if (!this.playList.length) {
          this.notify("播放列表为空，请先选择歌曲。", "warning")
          return
        }

        this.playQueueIndex(this.resolveCurrentIndex())
        return
      }

      this.$store.commit("setIsPlay", !this.isPlay)
    },
    togglePlayMode() {
      const nextMode = this.playMode === "shuffle" ? "sequence" : "shuffle"
      this.$store.commit("setPlayMode", nextMode)
      this.notify(`已切换到${nextMode === "shuffle" ? "随机播放" : "顺序播放"}`, "success")
    },
    formatSeconds(value) {
      const totalSeconds = parseInt(value, 10) || 0
      const hour = parseInt(totalSeconds / 3600, 10)
      const minute = parseInt((totalSeconds / 60) % 60, 10)
      const second = parseInt(totalSeconds % 60, 10)
      const hourText = hour > 0 ? `${hour < 10 ? "0" : ""}${hour}:` : ""
      const minuteText = `${minute < 10 ? "0" : ""}${minute}:`
      const secondText = `${second < 10 ? "0" : ""}${second}`

      return `${hourText}${minuteText}${secondText}`
    },
    mousedown(event) {
      if (!this.id) {
        return
      }

      this.mouseStartX = event.clientX
      this.tag = true
    },
    mouseup() {
      this.tag = false
    },
    mousemove(event) {
      if (!this.duration || !this.tag) {
        return
      }

      const movementX = event.clientX - this.mouseStartX
      const currentWidth = this.$refs.curProgress.getBoundingClientRect().width
      let newPercent = ((movementX + currentWidth) / this.progressLength) * 100
      newPercent = Math.max(0, Math.min(newPercent, 100))
      this.curLength = newPercent
      this.mouseStartX = event.clientX
      this.updateChangeTime(newPercent)
    },
    updateChangeTime(percent) {
      const newCurTime = percent * 0.01 * this.duration
      this.$store.commit("setChangeTime", newCurTime)
    },
    updatemove(event) {
      if (!this.id || this.tag) {
        return
      }

      const bgLeft = this.$refs.bg.offsetLeft
      let newPercent = ((event.clientX - bgLeft) / this.progressLength) * 100
      newPercent = Math.max(0, Math.min(newPercent, 100))
      this.curLength = newPercent
      this.updateChangeTime(newPercent)
    },
    changeAside() {
      this.$store.commit("setShowAside", true)
    },
    resolveCurrentIndex() {
      if (!this.playList.length) {
        return -1
      }

      if (
        typeof this.listIndex === "number" &&
        this.listIndex >= 0 &&
        this.listIndex < this.playList.length &&
        this.playList[this.listIndex] &&
        this.playList[this.listIndex].id === this.id
      ) {
        return this.listIndex
      }

      const matchedIndex = this.playList.findIndex(item => item.id === this.id)
      return matchedIndex === -1 ? 0 : matchedIndex
    },
    getRandomIndex(excludeIndex) {
      if (this.playList.length <= 1) {
        return excludeIndex > -1 ? excludeIndex : 0
      }

      let nextIndex = excludeIndex
      while (nextIndex === excludeIndex) {
        nextIndex = Math.floor(Math.random() * this.playList.length)
      }
      return nextIndex
    },
    playQueueIndex(index) {
      const targetSong = this.playList[index]
      if (!targetSong) {
        return
      }

      if (targetSong.id === this.id && this.$root.$refs && this.$root.$refs.player) {
        this.$root.$refs.player.currentTime = 0
      }

      this.$store.commit("setListIndex", index)
      this.loadSong(targetSong)
    },
    prev(options = {}) {
      if (!this.playList.length) {
        if (!options.silent) {
          this.notify("播放列表为空。", "warning")
        }
        return
      }

      const currentIndex = this.resolveCurrentIndex()
      let newIndex

      if (this.playMode === "shuffle") {
        newIndex = this.getRandomIndex(currentIndex)
      } else if (currentIndex <= 0) {
        newIndex = this.playList.length - 1
      } else {
        newIndex = currentIndex - 1
      }

      this.playQueueIndex(newIndex)
    },
    next(options = {}) {
      if (!this.playList.length) {
        if (!options.silent) {
          this.notify("播放列表为空。", "warning")
        }
        return
      }

      const currentIndex = this.resolveCurrentIndex()
      let newIndex

      if (this.playMode === "shuffle") {
        newIndex = this.getRandomIndex(currentIndex)
      } else if (currentIndex >= this.playList.length - 1) {
        newIndex = 0
      } else {
        newIndex = currentIndex + 1
      }

      this.playQueueIndex(newIndex)
    },
    loadSong(song) {
      const songId = song.id

      this.$store.commit("setId", songId)
      this.$store.commit("setUrl", this.$store.state.configure.HOST + song.url)
      this.$store.commit("setPicUrl", this.$store.state.configure.HOST + song.pic)
      this.$store.commit("setTitle", this.replaceFName(song.name))
      this.$store.commit("setArtist", this.replaceLName(song.name))
      this.$store.commit("setLyric", this.parseLyric(song.lyric))
      this.$store.commit("setCurTime", 0)
      this.$store.commit("setChangeTime", 0)
      this.$store.commit("setIsActive", false)
      this.$store.commit("setIsPlay", true)

      if (this.loginIn) {
        getCollectOfUserId(this.userId).then((response) => {
          const collected = response.some(item => item.songId === songId)
          this.$store.commit("setIsActive", collected)
        })
      }
    },
    toplay(song) {
      let index = this.playList.findIndex(item => item.id === song.id)

      if (index === -1) {
        this.$store.commit("addToPlayList", song)
        index = this.$store.getters.playList.findIndex(item => item.id === song.id)
      }

      this.playQueueIndex(index)
    },
    resetCurrentSong() {
      this.$store.commit("clearPlayList")
      this.$store.commit("setId", "")
      this.$store.commit("setUrl", "")
      this.$store.commit("setPicUrl", "")
      this.$store.commit("setTitle", "")
      this.$store.commit("setArtist", "")
      this.$store.commit("setLyric", [])
      this.$store.commit("setCurTime", 0)
      this.$store.commit("setChangeTime", 0)
      this.$store.commit("setDuration", 0)
      this.$store.commit("setIsPlay", false)
      this.$store.commit("setListIndex", null)
    },
    removeFromPlayList(index) {
      if (!this.playList.length) {
        return
      }

      const isCurrent = index === this.resolveCurrentIndex()

      if (this.playList.length === 1) {
        this.resetCurrentSong()
        this.notify("播放列表已清空。", "success")
        return
      }

      this.$store.commit("removeFromPlayList", index)

      if (isCurrent) {
        const nextIndex = index >= this.playList.length ? 0 : index
        this.playQueueIndex(nextIndex)
      } else if (typeof this.listIndex === "number" && index < this.listIndex) {
        this.$store.commit("setListIndex", this.listIndex - 1)
      }

      this.notify("已从播放列表移除。", "success")
    },
    clearPlayList() {
      if (!this.playList.length) {
        return
      }

      this.resetCurrentSong()
      this.notify("播放列表已清空。", "success")
    },
    replaceLName(name) {
      const arr = name.split("-")
      return arr[0]
    },
    replaceFName(name) {
      const arr = name.split("-")
      return arr[1] || name
    },
    parseLyric(text) {
      if (!text) {
        return []
      }

      let lines = text.split("\n")
      const pattern = /\[\d{2}:\d{2}.(\d{3}|\d{2})\]/g
      const result = []

      if (!/\[.+\]/.test(text)) {
        return [[0, text]]
      }

      while (lines.length && !pattern.test(lines[0])) {
        lines = lines.slice(1)
      }

      for (const item of lines) {
        const time = item.match(pattern)
        const value = item.replace(pattern, "")
        if (!time || !value) {
          continue
        }

        for (const currentTime of time) {
          const durationArr = currentTime.slice(1, -1).split(":")
          result.push([
            parseInt(durationArr[0], 10) * 60 + parseFloat(durationArr[1]),
            value
          ])
        }
      }

      result.sort((prev, next) => prev[0] - next[0])
      return result
    },
    toLyric() {
      this.$router.push({ path: "/lyric" })
    },
    download() {
      if (!this.id) {
        this.notify("当前还没有选中的歌曲。", "error")
        return
      }

      download(this.url)
        .then((response) => {
          const content = response.data
          const link = document.createElement("a")
          link.download = `${this.artist}-${this.title}.mp3`
          link.style.display = "none"
          const blob = new Blob([content])
          link.href = URL.createObjectURL(blob)
          document.body.appendChild(link)
          link.click()
          document.body.removeChild(link)
        })
        .catch((error) => {
          console.log(error)
        })
    },
    collection() {
      if (!this.id) {
        this.notify("当前还没有选中的歌曲。", "error")
        return
      }

      if (!this.loginIn) {
        this.notify("请先登录。", "warning")
        return
      }

      const params = new URLSearchParams()
      params.append("userId", this.userId)
      params.append("type", 0)
      params.append("songId", this.id)

      setCollect(params).then((response) => {
        if (response.code === 1) {
          this.$store.commit("setIsActive", true)
          this.notify("收藏成功。", "success")
        } else if (response.code === 2) {
          this.$store.commit("setIsActive", false)
          this.notify("已取消收藏。", "warning")
        } else {
          this.notify("收藏失败。", "error")
        }
      })
    }
  }
}
</script>

<style lang="scss" scoped>
@import "../assets/css/play-bar.scss";

.play-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  width: 100%;
  z-index: 9999 !important;
}
</style>

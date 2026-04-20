<template>
    <section class="swiper">
        <div class="hero-grid">
            <div class="hero-stage">
                <div class="hero-stage__glow"></div>
                <img class="hero-stage__image" :src="currentVisual.picImg" alt="hero" />
                <div class="hero-story">
                    <span class="hero-story__tag">{{ currentStory.tag }}</span>
                    <h3 class="hero-story__title">{{ currentStory.title }}</h3>
                    <p class="hero-story__text">{{ currentStory.text }}</p>
                </div>
                <div class="hero-dots">
                    <button
                        v-for="(item, index) in swiperList"
                        :key="index"
                        class="hero-dots__item"
                        :class="{ active: index === activeIndex }"
                        @click="setActive(index)"
                    ></button>
                </div>
            </div>
            <div class="hero-panel">
                <span class="hero-panel__eyebrow">自由电台</span>
                <h1 class="hero-panel__title">信息概况</h1>

                <div class="hero-stats">
                    <div class="hero-stat">
                        <span class="hero-stat__label">歌单</span>
                        <strong class="hero-stat__value">{{ playlistList.length || 10 }}</strong>
                    </div>
                    <div class="hero-stat">
                        <span class="hero-stat__label">歌手</span>
                        <strong class="hero-stat__value">{{ singerList.length || 10 }}</strong>
                    </div>
                    <div class="hero-stat">
                        <span class="hero-stat__label">氛围</span>
                        <strong class="hero-stat__value">粉白</strong>
                    </div>
                </div>
                <div class="hero-actions">
                    <button class="hero-btn hero-btn--primary" @click="goPage('/song-list', '歌单')">查看歌单</button>
                    <button class="hero-btn hero-btn--secondary" @click="goPage('/singer', '歌手')">查看歌手</button>
                </div>
                <div class="hero-thumbs">
                    <button
                        v-for="(item, index) in swiperList"
                        :key="`thumb-${index}`"
                        class="hero-thumb"
                        :class="{ active: index === activeIndex }"
                        @click="setActive(index)"
                    >
                        <img :src="item.picImg" alt="thumb" />
                    </button>
                </div>
            </div>
        </div>
    </section>
</template>

<script>
import {swiperList} from '../assets/data/swiper'
export default {
  name: 'swiper',
  props: {
    playlistList: {
      type: Array,
      default: () => []
    },
    singerList: {
      type: Array,
      default: () => []
    }
  },
  data () {
    return {
      swiperList: [],
      activeIndex: 0,
      timer: null,
      stories: [
        {
          tag: '深夜上新',
          title: '沉浸式推荐面板',
          text: '封面旁边增加信息面板，让首页首屏更像完整的音乐产品页面。'
        },
        {
          tag: '城市流行',
          title: '高对比配色',
          text: '深色底和柔和粉紫边缘光，让旧版偏平的页面更有层次。'
        },
        {
          tag: '精选视觉',
          title: '封面成为主视觉',
          text: '放大封面图、玻璃面板和深阴影，能更快建立音乐站的质感。'
        },
        {
          tag: '歌手聚焦',
          title: '滚动节奏更顺',
          text: '歌单与歌手区共用同一套卡片语言，向下浏览时更自然。'
        },
        {
          tag: '玻璃播放器',
          title: '悬浮底部控制栏',
          text: '播放器改成悬浮玻璃条后，整体效果更接近你给的参考图。'
        }
      ]
    }
  },
  created () {
    this.swiperList = swiperList
  },
  computed: {
    currentVisual () {
      return this.swiperList[this.activeIndex] || {}
    },
    currentStory () {
      return this.stories[this.activeIndex] || this.stories[0]
    }
  },
  mounted () {
    this.timer = setInterval(() => {
      if (!this.swiperList.length) {
        return
      }
      this.activeIndex = (this.activeIndex + 1) % this.swiperList.length
    }, 5000)
  },
  beforeDestroy () {
    clearInterval(this.timer)
  },
  methods: {
    setActive (index) {
      this.activeIndex = index
    },
    goPage (path, name) {
      this.$store.commit('setActiveName', name)
      this.$router.push({ path })
    }
  }
}
</script>

<style lang="scss" scoped>
@import '../assets/css/swiper.scss';
</style>

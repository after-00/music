<template>
  <div class="content">
    <div class="title">
      <div class="title-copy">

        <h2 class="title-main">
          <slot name="title"></slot>
        </h2>
      </div>
    </div>
    <ul>
      <li>
        <div class="song-item song-item--head">
          <span class="item-index"></span>
          <span class="item-title">歌曲</span>
          <span class="item-name">歌手</span>
          <span class="item-intro">专辑</span>
        </div>
      </li>
      <li v-for="(item,index) in songList" :key="item.id">
        <div class="song-item" @click="playSong(item)">
          <span class="item-index">
            {{index + 1}}
          </span>
          <span class="item-title">{{replaceFName(item.name)}}</span>
          <span class="item-name">{{replaceLName(item.name)}}</span>
          <span class="item-intro">{{item.introduction}}</span>
        </div>
      </li>
    </ul>
  </div>
</template>

<script>
import {mixin} from '../mixins'

export default {
  name: 'album-content',
  mixins: [mixin],
  props: ['songList'],
  methods: {
    playSong(item) {
      const playList = this.$store.getters.playList;
      const exists = playList.findIndex(i => i.id === item.id);

      if (exists === -1) {
        this.$store.commit('addToPlayList', item);
      }

      const playIndex = this.$store.getters.playList.findIndex(i => i.id === item.id);
      this.toplay(item.id, item.url, item.pic, playIndex, item.name, item.lyric);
    }
  }
}
</script>

<style lang="scss" scoped>
@import '../assets/css/album-content.scss';
</style>

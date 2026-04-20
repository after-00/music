<template>
  <div class="home">
    <swiper
      :playlist-list="songsList[0].list"
      :singer-list="songsList[1].list"
    />
    <section class="highlight-board">
      <article
        class="highlight-card"
        v-for="(card, index) in summaryCards"
        :key="index"
      >
        <span class="highlight-card__label">{{ card.label }}</span>
        <strong class="highlight-card__value">{{ card.value }}</strong>
        <p class="highlight-card__desc">{{ card.desc }}</p>
      </article>
    </section>
    <section class="brand-banner">
      <span class="brand-banner__ghost">MUSIC</span>
      <span class="brand-banner__title">音乐</span>
    </section>
    <div class="section" v-for="(item, index) in songsList" :key="index">
      <div class="section-header">
        <div class="section-copy">
          <span class="section-kicker">{{ sectionMeta[index].kicker }}</span>
          <h2 class="section-title">{{ item.name }}</h2>
          <p class="section-desc">{{ sectionMeta[index].desc }}</p>
        </div>
        <span class="section-outline">{{ sectionMeta[index].outline }}</span>
      </div>
      <content-list
        :contentList="item.list"
        :section-label="sectionMeta[index].cardLabel"
      ></content-list>
    </div>
  </div>
</template>

<script>
import Swiper from "../components/Swiper";
import contentList from "../components/ContentList";
import { getAllSinger, getAllSongList } from "../api/index";

export default {
  name: "home",
  components: {
    Swiper,
    contentList,
  },
  data() {
    return {
      songsList: [
        { name: "歌单", list: [] },
        { name: "歌手", list: [] },
      ],
    };
  },
  computed: {

    sectionMeta() {
      return [
        {
          kicker: "精选歌单",
          outline: "歌单",
          cardLabel: "精选歌单",
        },
        {
          kicker: "推荐歌手",
          outline: "歌手",
          cardLabel: "热门歌手",
        },
      ];
    },
  },
  created() {
    this.getSongList();
    this.getSinger();
  },
  methods: {
    getSongList() {
      getAllSongList()
        .then((res) => {
          this.songsList[0].list = res.slice(0, 10);
        })
        .catch((e) => {
          if (e.data == undefined) {
            if (
              e ==
              "TypeError: Cannot read properties of undefined (reading 'status')"
            ) {
              e = "网络错误";
            }
            this.$message({
              showClose: true,
              message: e,
              type: "error",
              duration: 5000,
            });
          } else {
            this.$message({
              showClose: true,
              message: e.data,
              type: "error",
              duration: 5000,
            });
          }
        });
    },
    getSinger() {
      getAllSinger()
        .then((res) => {
          this.songsList[1].list = res.slice(0, 10);
        })
        .catch((e) => {
          if (e.data == undefined) {
            if (
              e ==
              "TypeError: Cannot read properties of undefined (reading 'status')"
            ) {
              e = "网络错误";
            }
            this.$message({
              showClose: true,
              message: e,
              type: "error",
              duration: 5000,
            });
          } else {
            this.$message({
              showClose: true,
              message: e.data,
              type: "error",
              duration: 5000,
            });
          }
        });
    },
  },
};
</script>

<style lang="scss" scoped>
@import "../assets/css/home.scss";
</style>

<template>
    <div class="search">
        <button class="search-close" type="button" aria-label="关闭搜索" title="关闭搜索" @click="handleClose">关闭</button>
        <nav class="searchList-nav" ref="change">
            <span :class="{isActive: toggle=='Songs'}" @click="handleChangeView('Songs')">歌曲</span>
            <span :class="{isActive: toggle=='SongLists'}" @click="handleChangeView('SongLists')">歌单</span>
        </nav>
        <component :is="currentView" :key="currentViewKey"></component>
    </div>
</template>
<script>
import searchSongs from '../components/search/SearchSongs'
import searchSongLists from '../components/search/SearchSongLists'

export default {
   name: 'search',
   components: {
       searchSongs,
       searchSongLists
   },
   computed: {
       currentViewKey() {
           const keywords = (this.$route.query.keywords || '').trim();
           return `${this.currentView}-${keywords}`;
       }
   },
   data(){
       return {
           toggle: 'Songs',
           currentView: 'searchSongs'
       }
   },
   methods:{
       handleChangeView(component){
           this.currentView = 'search'+component;
           this.toggle = component;
       },
       handleClose() {
           if (window.history.length > 1) {
               this.$router.go(-1);
               return;
           }
           this.$router.push({ path: '/' });
       }
   } 
}
</script>
<style lang="scss" scoped>
@import '../assets/css/search.scss';
</style>

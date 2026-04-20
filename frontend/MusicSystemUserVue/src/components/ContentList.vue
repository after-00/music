<template>
    <div class="content-list">
        <ul class="section-content">
            <li class="content-item" v-for="(item,index) in contentList" :key="index">
                <div class="item-cover" @click="goAlbum(item)">
                    <span class="item-order">{{ formatIndex(index) }}</span>
                    <div class="kuo">
                        <img class="item-img" :src="attachImageUrl(item.pic)">
                    </div>
                </div>
                <div class="item-meta">
                    <span class="item-badge">{{ sectionLabel || defaultLabel(item) }}</span>
                    <p class="item-name">{{item.name||item.title}}</p>
                </div>
            </li>
        </ul>
    </div>
</template>
<script>
import {mixin} from '../mixins';
export default {
    name: 'content-list',
    mixins: [mixin],
    props: {
        contentList: {
            type: Array,
            default: () => [],
        },
        sectionLabel: {
            type: String,
            default: "",
        },
    },
    methods: {
        formatIndex(index) {
            const order = index + 1;
            return order < 10 ? `0${order}` : `${order}`;
        },
        defaultLabel(item) {
            return item.name ? "热门歌手" : "精选歌单";
        },
        goAlbum(item){
            this.$store.commit("setTempList",item);
            if(item.name){
                this.$router.push({path:`singer-album/${item.id}`});
            }else{
                this.$router.push({path:`song-list-album/${item.id}`});
            }
        }
    }
}
</script>
<style lang="scss" scoped>
@import '../assets/css/content-list.scss';
</style>

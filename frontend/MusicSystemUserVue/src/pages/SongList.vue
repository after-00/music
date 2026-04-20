<template>
    <div class="song-list module-page">
        <section class="module-hero">
            <span class="module-hero__kicker">精选曲库</span>
            <div class="module-hero__row">
                <div>
                    <h1 class="module-hero__title">歌单广场</h1>

                </div>
                <div class="module-hero__stats">
                    <span class="module-hero__stat-value">{{ albumDatas.length }}</span>
                    <span class="module-hero__stat-label">当前歌单数</span>
                </div>
            </div>
        </section>
        <div class="module-shell">
            <div class="module-filter-bar">
                <span class="module-filter-label">分类</span>
                <ul class="song-list-header">
                    <li
                        v-for="(item,index) in songStyle"
                        :key="index"
                        @click="handleChangeView(item.name)"
                        :class="{active:item.name==activeName}"
                    >
                        {{item.name}}
                    </li>
                </ul>
            </div>
            <div class="module-content">
                <content-list :contentList="data" section-label="精选歌单"></content-list>
                <div class="pagination module-pagination">
                    <el-pagination
                        @current-change="handleCurrentChange"
                        background
                        layout="total,prev,pager,next"
                        :current-page="currentPage"
                        :page-size="pageSize"
                        :total="albumDatas.length"
                    >
                    </el-pagination>
                </div>
            </div>
        </div>
    </div>
</template>
<script>
import ContentList from '../components/ContentList';
import { getAllSongList, getSongListOfLikeStyle } from '../api/index';
import { songStyle } from '../assets/data/songList';

export default {
    name: 'song-list',
    components: {
        ContentList
    },
    data() {
        return {
            albumDatas: [],
            pageSize: 15,
            currentPage: 1,
            songStyle: [],
            activeName: ''
        }
    },
    computed: {
        data() {
            return this.albumDatas.slice((this.currentPage - 1) * this.pageSize, this.currentPage * this.pageSize)
        },
        allStyleName() {
            return this.songStyle.length ? this.songStyle[0].name : ''
        }
    },
    mounted() {
        this.songStyle = songStyle;
        this.activeName = this.allStyleName;
        this.getSongList();
    },
    methods: {
        getSongList() {
            getAllSongList()
                .then(res => {
                    this.currentPage = 1;
                    this.albumDatas = res;
                })
        },
        handleCurrentChange(val) {
            this.currentPage = val;
        },
        handleChangeView(name) {
            this.activeName = name;
            this.albumDatas = [];
            if (name == this.allStyleName) {
                this.getSongList();
            } else {
                this.goSongListOfStyle(name)
            }
        },
        goSongListOfStyle(style) {
            getSongListOfLikeStyle(style)
                .then(res => {
                    this.currentPage = 1;
                    this.albumDatas = res;
                })
        },
    }
}
</script>

<style lang="scss" scoped>
@import '../assets/css/song-list.scss';
</style>

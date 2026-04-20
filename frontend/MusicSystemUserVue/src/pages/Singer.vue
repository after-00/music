<template>
    <div class="singer module-page">
        <section class="module-hero">
            <span class="module-hero__kicker">歌手聚焦</span>
            <div class="module-hero__row">
                <div>
                    <h1 class="module-hero__title">歌手广场</h1>

                </div>
                <div class="module-hero__stats">
                    <span class="module-hero__stat-value">{{ albumDatas.length }}</span>
                    <span class="module-hero__stat-label">当前歌手数</span>
                </div>
            </div>
        </section>
        <div class="module-shell">
            <div class="module-filter-bar">
                <span class="module-filter-label">分类</span>
                <ul class="singer-header">
                    <li
                        v-for="(item,index) in singerStyle"
                        :key="index"
                        @click="handleChangeView(item)"
                        :class="{active:item.name==activeName}"
                    >
                        {{item.name}}
                    </li>
                </ul>
            </div>
            <div class="module-content">
                <content-list :contentList="data" section-label="热门歌手"></content-list>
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
import { getAllSinger, getSingerOfSex } from '../api/index';
import { singerStyle } from '../assets/data/singer';

export default {
    name: 'singer',
    components: {
        ContentList
    },
    data() {
        return {
            albumDatas: [],
            pageSize: 15,
            currentPage: 1,
            singerStyle: [],
            activeName: ''
        }
    },
    computed: {
        data() {
            return this.albumDatas.slice((this.currentPage - 1) * this.pageSize, this.currentPage * this.pageSize)
        },
        allCategoryName() {
            return this.singerStyle.length ? this.singerStyle[0].name : ''
        }
    },
    mounted() {
        this.singerStyle = singerStyle;
        this.activeName = this.allCategoryName;
        this.getSingerList();
    },
    methods: {
        getSingerList() {
            getAllSinger()
                .then(res => {
                    this.currentPage = 1;
                    this.albumDatas = res;
                })
        },
        handleCurrentChange(val) {
            this.currentPage = val;
        },
        handleChangeView(item) {
            this.activeName = item.name;
            this.albumDatas = [];
            if (item.name == this.allCategoryName) {
                this.getSingerList();
            } else {
                this.fetchSingerOfSex(item.type)
            }
        },
        fetchSingerOfSex(sex) {
            getSingerOfSex(sex)
                .then(res => {
                    this.currentPage = 1;
                    this.albumDatas = res;
                })
        },
    }
}
</script>

<style lang="scss" scoped>
@import '../assets/css/singer.scss';
</style>

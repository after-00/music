<template>
    <div class="singer-album">
        <div class="album-slide">
            <div class="singer-img">
                <img :src="attachImageUrl(singer.pic)" />
            </div>
            <ul class="info">
                <li v-if="singer.sex == 0 || singer.sex == 1">
                    {{ attachSex(singer.sex) }}
                </li>
                <li>生日：{{ singer.birth | dateFormat }}</li>
                <li>地区：{{ singer.location }}</li>
            </ul>
        </div>
        <div class="album-content">
            <div class="intro">
                <span class="detail-eyebrow">歌手详情</span>
                <h2>{{ singer.name }}</h2>
                <span>{{ singer.introduction }}</span>
            </div>
            <div class="songs-panel">
                <album-content :songList="listOfSongs">
                    <template slot="title">歌曲列表</template>
                </album-content>
            </div>
        </div>
    </div>
</template>
<script>
import { mixin } from "../mixins";
import { mapGetters } from "vuex";
import { songOfSingerId } from "../api/index";
import AlbumContent from "../components/AlbumContent";
export default {
    name: "singer-album",
    mixins: [mixin],
    components: {
        AlbumContent,
    },
    data() {
        return {
            singerId: "",
            singer: {
                name: "",
                introduction: "",
                birth: "",
                sex: "",
                pic: "",
            },
        };
    },
    computed: {
        ...mapGetters([
            "listOfSongs",
            "tempList",
            "loginIn",
            "userId",
        ]),
    },
    created() {
        this.singerId = this.$route.params.id;
        this.singer = this.tempList;
        this.getSongOfSingerId();
    },
    methods: {
        getSongOfSingerId() {
            songOfSingerId(this.singerId)
                .then((res) => {
                    this.$store.commit("setListOfSongs", res);
                })
                .catch((err) => {
                    console.log(err);
                });
        },
        attachSex(value) {
            if (value == 0) {
                return "女";
            } else if (value == 1) {
                return "男";
            }
            return "";
        },
    },
    filters: {
        dateFormat(value) {
            if (!value) return "";
            const date = new Date(value);
            const year = date.getFullYear();
            let month = date.getMonth() + 1;
            let day = date.getDate();

            month = month < 10 ? "0" + month : month;
            day = day < 10 ? "0" + day : day;
            return year + "-" + month + "-" + day;
        },
    },
};
</script>

<style lang="scss" scoped>
@import "../assets/css/singer-album.scss";
</style>

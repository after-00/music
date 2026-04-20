<template>
    <div class="comment-panel">
        <div class="comment">
            <div class="comment-title">
                <i class="iconfont icon-r-team" style="font-size: 36px"></i>
                <b style="font-size: 24px"> 评论</b>
            </div>
            <div class="comment-msg">
                <div class="comment-img">
                    <img :src="attachImageUrl(avator)" />
                </div>
                <el-input
                    class="comment-input"
                    type="textarea"
                    :rows="2"
                    placeholder="写点什么吧..."
                    v-model="textarea"
                >
                </el-input>
            </div>
            <el-button type="primary" class="sub-btn" @click="postComment" style="font-size: 20px">
                <i class="iconfont icon-r-yes" style="font-size: 22px"></i> 发布
            </el-button>
        </div>
        <p class="comment-summary">评论 {{ commentList.length }}</p>
        <ul class="popular" v-for="(item, index) in commentList" :key="index">
            <li>
                <div class="popular-img">
                    <img :src="attachImageUrl(userPic[index])" />
                </div>
                <div class="popular-msg">
                    <ul>
                        <li class="name">{{ userName[index] }}</li>
                        <li class="time">{{ item.createTime }}</li>
                        <li class="content">{{ item.content }}</li>
                    </ul>
                </div>
                <div
                    class="up"
                    ref="up"
                    @click="postUp(item.id, item.up, index)"
                >
                    <svg class="icon">
                        <use xlink:href="#icon-zan"></use>
                    </svg>
                    {{ item.up }}
                </div>
            </li>
        </ul>
    </div>
</template>

<script>
import { mixin } from "../mixins";
import { mapGetters } from "vuex";
import { setComment, setLike, getAllComment, getUserOfId } from "../api/index";

export default {
    name: "comment",
    mixins: [mixin],
    props: [
        "playId",
        "type",
    ],
    computed: {
        ...mapGetters([
            "id",
            "loginIn",
            "userId",
            "avator",
        ]),
    },
    data() {
        return {
            textarea: "",
            commentList: [],
            userPic: [],
            userName: [],
        };
    },
    mounted() {
        this.getComment();
    },
    methods: {
        postComment() {
            if (this.loginIn) {
                let params = new URLSearchParams();
                if (this.type == 0) {
                    params.append("songId", this.playId);
                } else {
                    params.append("songListId", this.playId);
                }
                params.append("userId", this.userId);
                params.append("type", this.type);
                params.append("content", this.textarea);
                setComment(params)
                    .then((res) => {
                        if (res.code == 1) {
                            this.notify("评论成功", "success");
                            this.textarea = "";
                            this.getComment();
                        } else {
                            this.notify("评论失败", "error");
                        }
                    })
                    .catch(() => {
                        this.notify("评论失败", "error");
                    });
            } else {
                this.rank = null;
                this.notify("请先登录", "warning");
            }
        },
        getComment() {
            getAllComment(this.type, this.playId)
                .then((res) => {
                    this.commentList = res;
                    this.userPic = [];
                    this.userName = [];
                    for (let item of res) {
                        this.getUsers(item.userId);
                    }
                })
                .catch(() => {
                    this.notify("加载评论失败", "error");
                });
        },
        getUsers(id) {
            getUserOfId(id)
                .then((res) => {
                    this.userPic.push(res.avator);
                    this.userName.push(res.username);
                })
                .catch(() => {
                    this.notify("加载用户信息失败", "error");
                });
        },
        postUp(id, up, index) {
            if (this.loginIn) {
                let params = new URLSearchParams();
                params.append("id", id);
                params.append("up", up + 1);
                setLike(params)
                    .then((res) => {
                        if (res.code == 1) {
                            this.$refs.up[index].children[0].style.color = "#de78a2";
                            this.getComment();
                        } else {
                            this.notify("点赞失败", "error");
                        }
                    })
                    .catch(() => {
                        this.notify("点赞失败", "error");
                    });
            } else {
                this.rank = null;
                this.notify("请先登录", "warning");
            }
        },
    },
};
</script>
<style lang="scss" scoped>
@import "../assets/css/comment.scss";
</style>

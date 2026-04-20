<template>
    <div class="upload">
        <p class="title">修改头像</p>
        <hr/>
        <div class="section">
            <el-upload drag :action="uploadUrl()" :show-file-list="false" :on-success="handleAvatorSuccess"
                :before-upload="beforeAvatorUpload">
                <i class="el-icon-upload"></i>
                <div>
                    将文件拖到此处，或<span style="color:blue">点击上传头像</span>
                </div>
                <div slot="tip">只能上传 JPG/PNG 文件，且不能超过 10MB</div>
            </el-upload>
        </div>
    </div>
</template>
<script>
import {mapGetters} from 'vuex'
import {mixin} from '../mixins'

export default {
    name: 'upload',
    mixins: [mixin],
    computed:{
        ...mapGetters([
            'userId'
        ])
    },
    methods:{
        uploadUrl(){
            return `${this.$store.state.configure.HOST}/consumer/updateConsumerPic?id=${this.userId}`
        },
        handleAvatorSuccess(res){
            if(res.code == 1){
                this.$store.commit('setAvator',res.avator);
                this.notify('修改成功','success');
            }else{
                this.notify(res.msg || '修改失败','error');
            }
        },
        beforeAvatorUpload(file){
            const isImage = file.type === 'image/jpeg' || file.type === 'image/png';
            const isLt10M = file.size /1024/1024<10;
            if(!isImage){
                this.notify('上传头像图片只能是 JPG/PNG 格式','error');
                return false;
            }
            if(!isLt10M){
                this.notify('上传头像图片不能大于 10MB','error');
                return false;
            }
            return true;
        }
    }
}
</script>
<style lang="scss" scoped>
@import '../assets/css/upload.scss';
</style>

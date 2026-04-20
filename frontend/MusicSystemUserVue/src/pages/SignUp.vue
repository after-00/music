<template>
<div class="bg">
    <div class="signUp">
        <div class="signUp-head">
            <span>用户注册</span>
        </div>
        <el-form :model="registerForm" ref="registerForm" label-width="70px" class="demo-ruleForm" :rules="rules">
            <el-form-item prop="username" label="用户名">
                <el-input v-model="registerForm.username" placeholder="用户名"></el-input>
            </el-form-item>
            <el-form-item prop="password" label="密码">
                <el-input type="password" v-model="registerForm.password" placeholder="密码"></el-input>
            </el-form-item>
            <el-form-item prop="sex" label="性别">
                <el-radio-group v-model="registerForm.sex">
                    <el-radio :label="0">女</el-radio>
                    <el-radio :label="1">男</el-radio>
                </el-radio-group>
            </el-form-item>
            <el-form-item prop="phoneNum" label="手机">
                <el-input v-model="registerForm.phoneNum" placeholder="手机" @keyup.enter.native="handleSignUp"></el-input>
            </el-form-item>
            <el-form-item prop="email" label="邮箱">
                <el-input v-model="registerForm.email" placeholder="邮箱" @keyup.enter.native="handleSignUp"></el-input>
            </el-form-item>
            <el-form-item prop="birth" label="生日">
                <el-date-picker v-model="registerForm.birth" placeholder="选择日期" style="width: 100%;" @keyup.enter.native="handleSignUp"></el-date-picker>
            </el-form-item>
            <el-form-item prop="introduction" label="签名">
                <el-input v-model="registerForm.introduction" placeholder="签名" @keyup.enter.native="handleSignUp"></el-input>
            </el-form-item>
            <el-form-item prop="location" label="地区">
                <el-select v-model="registerForm.location" placeholder="地区" style="width: 100%;" @keyup.enter.native="handleSignUp">
                    <el-option v-for="item in cities" :key="item.value" :label="item.label" :value="item.value"></el-option>
                </el-select>
            </el-form-item>
            <div class="login-btn">
                <el-button @click="goback(-1)" style="font-size: 20px;">取消</el-button>
                <el-button type="primary" @click="handleSignUp" style="font-size: 20px;">确定</el-button>
            </div>
        </el-form>
    </div>
</div>
</template>
<script>
import {rules,cities} from '../assets/data/form'
import {mixin} from '../mixins'
import {SignUp as signUpRequest} from '../api/index'

export default {
    name: 'sign-up',
    mixins: [mixin],
    data() {
        return {
            registerForm: {
                username: '',
                password: '',
                sex: '',
                phoneNum: '',
                email: '',
                birth: '',
                introduction: '',
                location: ''
            },
            cities: [],
            rules: {}
        }
    },
    created() {
        this.rules = rules;
        this.cities = cities;
    },
    methods:{
        handleSignUp(){
            if (!this.registerForm.birth) {
                this.notify('请选择生日','warning');
                return;
            }
            let _this = this;
            let d = this.registerForm.birth;
            let datetime = d.getFullYear() + '-' +(d.getMonth() + 1) +'-' + d.getDate();
            let params = new URLSearchParams();
            params.append('username',this.registerForm.username);
            params.append('password',this.registerForm.password);
            params.append('sex',this.registerForm.sex);
            params.append('phoneNum',this.registerForm.phoneNum);
            params.append('email',this.registerForm.email);
            params.append('birth',datetime);
            params.append('introduction',this.registerForm.introduction);
            params.append('location',this.registerForm.location);
            params.append('avator','/img/user.jpg');
            signUpRequest(params)
                .then(res => {
                    if(res.code == 1){
                        _this.notify('注册成功','success');
                        setTimeout(function(){
                            _this.$router.push({path: '/'});
                        },2000);
                    }else{
                        _this.notify(res.msg || '注册失败','error');
                    }
                })
                .catch(() => {
                    _this.notify('注册失败','error');
                })
        },
        goback(index){
            this.$router.go(index);
        }
    }
}
</script>

<style lang="scss" scoped>
@import "../assets/css/var.scss";
@import "../assets/css/global.scss";

.bg {
  position: relative;
  min-height: calc(100vh - 98px);
  padding: 56px 16px 72px;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  background:
    linear-gradient(180deg, rgba(11, 11, 13, 0.62), rgba(11, 11, 13, 0.82)),
    url("~@/assets/img/bg.jpg") center/cover no-repeat;
}

.bg::before {
  content: "";
  position: absolute;
  inset: 0;
  background:
    radial-gradient(circle at top left, rgba(242, 193, 216, 0.18), transparent 28%),
    radial-gradient(circle at bottom right, rgba(211, 180, 255, 0.16), transparent 30%);
  pointer-events: none;
}

.signUp {
  position: relative;
  z-index: 1;
  width: 100%;
  max-width: 560px;
  margin: 0 auto;
  padding: 34px 32px 30px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 30px;
  background: linear-gradient(180deg, rgba(34, 32, 36, 0.9), rgba(18, 18, 21, 0.92));
  box-shadow: 0 28px 70px rgba(0, 0, 0, 0.42);
  backdrop-filter: blur(18px);

  .signUp-head {
    text-align: center;
    margin-bottom: 18px;
    font-size: 32px;
    font-weight: 700;
    color: #ffffff;
    letter-spacing: 0.04em;
  }

  .demo-ruleForm /deep/ .el-form-item__label {
    color: rgba(255, 255, 255, 0.82);
    font-weight: 600;
  }

  .demo-ruleForm /deep/ .el-input__inner,
  .demo-ruleForm /deep/ .el-select .el-input__inner,
  .demo-ruleForm /deep/ .el-date-editor.el-input__inner {
    height: 48px;
    border: 1px solid rgba(255, 255, 255, 0.1);
    border-radius: 14px;
    background: rgba(255, 255, 255, 0.94);
    color: #1f2937;
    box-shadow: none;
  }

  .demo-ruleForm /deep/ .el-input__inner:focus {
    border-color: #d08ad8;
  }

  .demo-ruleForm /deep/ .el-radio__label {
    color: rgba(255, 255, 255, 0.78);
  }

  .demo-ruleForm /deep/ .el-radio__input.is-checked .el-radio__inner {
    border-color: #d08ad8;
    background: #d08ad8;
  }

  .demo-ruleForm /deep/ .el-radio__input.is-checked + .el-radio__label {
    color: #ffffff;
  }

  .login-btn {
    display: flex;
    gap: 14px;
    margin-top: 8px;
    @include layout(space-between);
  }

  .login-btn button {
    flex: 1;
    height: 50px;
    border-radius: 999px;
    border: 1px solid transparent;
    font-size: 16px;
    font-weight: 700;
    letter-spacing: 0.08em;
    transition: transform 0.2s ease, box-shadow 0.2s ease, opacity 0.2s ease;
  }

  .login-btn button:hover {
    transform: translateY(-1px);
  }

  .login-btn button:first-child {
    color: #ffffff;
    background: rgba(255, 255, 255, 0.08);
    border-color: rgba(255, 255, 255, 0.12);
  }

  .login-btn button:last-child {
    background: linear-gradient(135deg, #f1768f, #d08ad8);
    box-shadow: 0 14px 30px rgba(219, 123, 165, 0.28);
  }
}

@media (max-width: 640px) {
  .signUp {
    padding: 28px 20px 24px;
    border-radius: 24px;
  }

  .signUp .signUp-head {
    font-size: 28px;
  }

  .signUp .demo-ruleForm /deep/ .el-form-item__label {
    width: 84px !important;
  }
}
</style>

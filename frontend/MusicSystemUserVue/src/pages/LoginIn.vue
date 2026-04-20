<template>
  <div class="bg">
    <div class="signin">
      <div class="sign-head">
        <h2>账号登录</h2>
        <p></p>
      </div>
      <el-form :model="loginForm" label-width="90px">
        <el-form-item label="用户名">
          <el-input v-model="loginForm.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="请输入密码"
            @keyup.enter.native="handleLoginIn"
          />
        </el-form-item>
        <div class="login-btn">
          <el-button @click="goSignUp">注册</el-button>
          <el-button type="primary" @click="handleLoginIn">登录</el-button>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script>
import { loginIn } from '../api/index';

export default {
  name: 'login-in',
  data() {
    return {
      loginForm: {
        username: '',
        password: ''
      }
    };
  },
  methods: {
    notify(title, type) {
      this.$notify({ title, type });
    },
    handleLoginIn() {
      const username = this.loginForm.username.trim();
      const password = this.loginForm.password.trim();

      if (!username || !password) {
        this.notify("请输入用户名和密码", "warning");
        return;
      }

      const params = new URLSearchParams();
      params.append('username', username);
      params.append('password', password);

      loginIn(params)
        .then(res => {
          if (res.code !== 1) {
            this.notify(res.msg || "登录失败，请检查账号或密码", "error");
            return;
          }

          const userMsg = res.userMsg || {};
          const role = Number(userMsg.role || 0);

          this.$store.commit('setLoginIn', true);
          this.$store.commit('setUserId', userMsg.id);
          this.$store.commit('setUsername', userMsg.username);
          this.$store.commit('setAvator', userMsg.avator || '/img/user.jpg');
          this.$store.commit('setRole', role);

          if (role === 1) {
            this.notify("管理员登录成功", "success");
            this.$router.replace('/admin/info');
            return;
          }

          this.notify("登录成功", "success");
          this.$store.commit('setActiveName', '首页');
          this.$router.replace('/');
        })
        .catch(err => {
          const message = (err && err.data && err.data.msg) || (err && err.message) || "网络错误，请稍后重试";
          this.notify(message, "error");
        });
    },
    goSignUp() {
      this.$router.push('/sign-up');
    }
  }
};
</script>

<style lang="scss" scoped>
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

.signin {
  position: relative;
  z-index: 1;
  width: 100%;
  max-width: 540px;
  padding: 36px 34px 32px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 30px;
  background: linear-gradient(180deg, rgba(34, 32, 36, 0.9), rgba(18, 18, 21, 0.92));
  box-shadow: 0 28px 70px rgba(0, 0, 0, 0.42);
  backdrop-filter: blur(18px);
}

.sign-head h2 {
  margin: 0;
  color: #ffffff;
  font-size: 34px;
  line-height: 1.1;
}

.sign-head p {
  margin: 12px 0 28px;
  color: rgba(255, 255, 255, 0.72);
  line-height: 1.7;
}

.signin /deep/ .el-form-item__label {
  color: rgba(255, 255, 255, 0.82);
  font-weight: 600;
}

.signin /deep/ .el-input__inner {
  height: 48px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.94);
  color: #1f2937;
  box-shadow: none;
}

.signin /deep/ .el-input__inner:focus {
  border-color: #d08ad8;
}

.login-btn {
  display: flex;
  gap: 14px;
  margin-top: 8px;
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
  border-color: rgba(255, 255, 255, 0.14);
}

.login-btn button:last-child {
  color: #1b1220;
  background: linear-gradient(135deg, #f2c1d8 0%, #d3b4ff 100%);
  box-shadow: 0 14px 28px rgba(211, 180, 255, 0.24);
}

@media (max-width: 768px) {
  .bg {
    min-height: calc(100vh - 88px);
    padding: 32px 12px 48px;
  }

  .signin {
    padding: 28px 20px 24px;
    border-radius: 24px;
  }

  .sign-head h2 {
    font-size: 28px;
  }

  .login-btn {
    flex-direction: column;
  }
}
</style>

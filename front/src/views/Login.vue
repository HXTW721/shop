<template>
  <div class="outside">
    <div class="particles">
      <div class="particle" v-for="i in 10" :key="i"></div>
    </div>
    <div class="box">
      <el-form>
        <h2>AI辅助体育教学平台</h2>
        <el-form-item>
          <el-input
            type="text"
            v-model="loginForm.username"
            placeholder="账号"
            class="custom-input"
          ></el-input>
        </el-form-item>
        <el-form-item>
          <el-input
            type="password"
            v-model="loginForm.password"
            placeholder="密码"
            @keyup.enter.native="login(loginForm)"
            class="custom-input"
          ></el-input>
        </el-form-item>
        <el-form-item>
          <el-radio-group v-model="loginForm.identity" class="custom-radio">
            <el-radio label="学生"></el-radio>
            <el-radio label="教师"></el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="login(loginForm)" class="custom-button">
            登录
          </el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script>
import { login } from '@/request/api'
export default {
  data() {
    return {
      loginForm: {
        username: '2001',
        password: '123456',
        identity: '教师',
      },
    }
  },
  methods: {
    async login(loginForm) {
      let data = await login(loginForm)
      console.log(data.data)
      if (data.code == 200) {
        var d = new Date()
        var hour = d.getHours() // 得到小时数
        var minute = d.getMinutes() // 得到分钟数
        var second = d.getSeconds() // 得到秒数
        console.log(hour + ':' + minute + ':' + second)
        this.successMessage('登录成功')

        window.sessionStorage.setItem('token', JSON.stringify(data.data))
        if (data.data[0].identity == '教师') {
          this.$router.push({ path: '/tchViews/stu' })

          setTimeout(function () {
            window.location.reload()
          }, 500)
        } else if (data.data[0].identity == '学生') {
          this.$router.push({ path: '/stuViews/cur' })

          setTimeout(function () {
            window.location.reload()
          }, 500)
        }
      } else {
        this.errorMessage(data.msg)
      }
    },
    successMessage(msg) {
      this.$message({
        showClose: true,
        message: msg,
        type: 'success',
        center: true,
        duration: 1500,
      })
    },
    errorMessage(msg) {
      this.$message({
        showClose: true,
        message: msg,
        type: 'error',
        center: true,
        duration: 1500,
      })
    },
  },
}
</script>

<style scoped>
h2 {
  font-size: 28px;
  color: #ffffff;
  text-align: center;
  margin: 0 auto 40px auto;
  text-shadow: 0 0 10px rgba(76, 182, 172, 0.5);
}

.outside {
  width: 100%;
  height: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #1a2a3a, #2c5364);
  overflow: hidden;
  position: relative;
  animation: backgroundShift 20s linear infinite;
}

@keyframes backgroundShift {
  0% { background-position: 0% 50%; }
  50% { background-position: 100% 50%; }
  100% { background-position: 0% 50%; }
}

.particles {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  overflow: hidden;
  pointer-events: none;
}

.particle {
  position: absolute;
  background: rgba(76, 182, 172, 0.5);
  border-radius: 50%;
  animation: particleFloat 10s ease-in-out infinite;
}

.particle:nth-child(1) {
  width: 15px;
  height: 15px;
  top: 10%;
  left: 20%;
  animation-delay: 0s;
  animation-duration: 8s;
}

.particle:nth-child(2) {
  width: 20px;
  height: 20px;
  top: 60%;
  left: 70%;
  animation-delay: 2s;
  animation-duration: 12s;
}

.particle:nth-child(3) {
  width: 10px;
  height: 10px;
  top: 30%;
  left: 50%;
  animation-delay: 4s;
  animation-duration: 10s;
}

.particle:nth-child(4) {
  width: 25px;
  height: 25px;
  top: 80%;
  left: 80%;
  animation-delay: 6s;
  animation-duration: 14s;
}

.particle:nth-child(5) {
  width: 12px;
  height: 12px;
  top: 50%;
  left: 30%;
  animation-delay: 8s;
  animation-duration: 11s;
}

.particle:nth-child(6) {
  width: 18px;
  height: 18px;
  top: 70%;
  left: 40%;
  animation-delay: 10s;
  animation-duration: 9s;
}

.particle:nth-child(7) {
  width: 22px;
  height: 22px;
  top: 40%;
  left: 60%;
  animation-delay: 12s;
  animation-duration: 13s;
}

.particle:nth-child(8) {
  width: 14px;
  height: 14px;
  top: 90%;
  left: 90%;
  animation-delay: 14s;
  animation-duration: 15s;
}

.particle:nth-child(9) {
  width: 16px;
  height: 16px;
  top: 20%;
  left: 10%;
  animation-delay: 16s;
  animation-duration: 16s;
}

.particle:nth-child(10) {
  width: 24px;
  height: 24px;
  top: 50%;
  left: 80%;
  animation-delay: 18s;
  animation-duration: 17s;
}

@keyframes particleFloat {
  0% {
    transform: translate(0, 0) scale(1);
    opacity: 0.5;
  }
  50% {
    transform: translate(-50px, -50px) scale(1.2);
    opacity: 0.8;
  }
  100% {
    transform: translate(0, 0) scale(1);
    opacity: 0.5;
  }
}

.box {
  width: 400px;
  padding: 40px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 15px;
  box-shadow: 0 15px 35px rgba(0, 0, 0, 0.3);
  border: 1px solid rgba(76, 182, 172, 0.4);
  transition: transform 0.3s, box-shadow 0.3s;
  z-index: 2;
  animation: fadeIn 0.6s ease-out;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.box:hover {
  transform: translateY(-10px);
  box-shadow: 0 20px 40px rgba(76, 182, 172, 0.5);
}

.custom-input ::v-deep .el-input__inner {
  height: 45px;
  width: 100%;
  color: #fff;
  background-color: rgba(255, 255, 255, 0.15);
  border: 1px solid rgba(76, 182, 172, 0.4);
  border-radius: 8px;
  transition: all 0.3s;
  caret-color: #4db6ac;
}

.custom-input ::v-deep .el-input__inner::placeholder {
  color: rgba(255, 255, 255, 0.6);
}

.custom-input ::v-deep .el-input__inner:focus {
  border-color: #4db6ac;
  box-shadow: 0 0 10px rgba(76, 182, 172, 0.6);
}

.custom-radio {
  display: flex;
  justify-content: center;
}

.custom-radio ::v-deep .el-radio__label {
  color: #eee;
}

.custom-button {
  width: 100%;
  height: 48px;
  background: linear-gradient(135deg, #4db6ac, #357f8a);
  border: none;
  border-radius: 8px;
  color: #fff;
  font-size: 18px;
  letter-spacing: 2px;
  transition: all 0.3s;
  box-shadow: 0 5px 15px rgba(76, 182, 172, 0.4);
  position: relative;
  overflow: hidden;
}

.custom-button::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: rgba(255, 255, 255, 0.2);
  transition: 0.5s;
}

.custom-button:hover::before {
  left: 100%;
}

.custom-button:hover {
  background: linear-gradient(135deg, #5dc6bc, #458f9a);
  transform: translateY(-3px);
  box-shadow: 0 10px 20px rgba(76, 182, 172, 0.6);
}

.custom-button:active {
  transform: translateY(0);
}
</style>

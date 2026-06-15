<template>
  <div class="login-container">
    <div class="login-box">
      <div
        style="padding: 50px 30px;border-radius: 5px;background-color: white;border: 1px solid blue;box-shadow: 0 0 10px rgba(0,0,0,0.1)">
        <div style="margin-bottom: 30px;font-size: 24px;color: #0742b1;font-weight: bold;text-align: center">
          欢迎登录校园二手物品交易系统</div>
        <el-form ref="formref" :rules="data.rules"  :model="data.form" style="width: 400px">
          <el-form-item prop="username">
            <el-input size="large" v-model="data.form.username" placeholder="请输入账号" :prefix-icon="User"></el-input>
          </el-form-item>
          <el-form-item prop="password">
            <el-input size="large" show-password v-model="data.form.password" placeholder="请输入密码" :prefix-icon="Lock"></el-input>
          </el-form-item>
          <div style="margin-bottom:20px;display:flex;justify-content: center;width: 100%">
            <el-button @click="login"  type="primary" size="large" style="width: 50%;">登录</el-button>
          </div>
          <div style="text-align: right">还没有账号?请<a style="color: #0742b1;text-decoration: none" href="/register">注册</a>
          </div>
        </el-form>
      </div>
    </div>
  </div>
</template>
<script setup="">
import { reactive, ref } from "vue";
import { User } from "@element-plus/icons-vue";
import { Lock } from "@element-plus/icons-vue";
import request from "@/utils/request";
import { ElMessage } from "element-plus";
import router from "@/router";
const formref = ref(null)

// 用于存储后端返回的错误信息
const serverError = reactive({ username: '', password: '' })

// 自定义校验器：检查服务器返回的错误
const checkServerError = (field) => (rule, value, callback) => {
  if (serverError[field]) {
    callback(new Error(serverError[field]))
  } else {
    callback()
  }
}

const data = reactive({
  form: {},
  rules:{
    username: [
      { required: true, message: "请输入账号", trigger: "blur" },
      { validator: checkServerError('username'), trigger: 'change' }
    ],
    password: [
      { required: true, message: "请输入密码", trigger: "blur" },
      { validator: checkServerError('password'), trigger: 'change' }
    ],
  }
})

const login = () => {
  // 清除之前的服务器错误
  serverError.username = ''
  serverError.password = ''
  formref.value.clearValidate()

  formref.value.validate((valid) => {
    if (valid) {
      request.post("/login", data.form).then((res) => {
        if (res.code === '200') {
          localStorage.setItem('user',JSON.stringify(res.data))
          ElMessage.success("登录成功");
          router.push('/home/homepage');
        } else {
          // 根据错误信息判断是哪个字段出错
          if (res.msg.includes('账号') || res.msg.includes('用户名')) {
            serverError.username = res.msg
          } else {
            serverError.password = res.msg
          }
          // 重新触发校验，显示红色边框和错误提示
          formref.value.validate()
        }
      })
    }
  })
}
</script>
<style scoped>
.login-container {
  height: 100vh;
  overflow: hidden;
  background-image: url("@/assets/login_bg.jpg");
  background-size: 100% 100%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.login-box {
  position: absolute;
  width: 50%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
}
</style>

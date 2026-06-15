<template>
  <div class="login-container">
    <div class="login-box">
      <div
        style="padding: 50px 30px;border-radius: 5px;background-color: white;border: 1px solid blue;box-shadow: 0 0 10px rgba(0,0,0,0.1)">
        <div style="margin-bottom: 30px;font-size: 24px;color: #0742b1;font-weight: bold;text-align: center">
          注册</div>
        <el-form ref="formref" :rules="data.rules" :model="data.form" style="width: 400px">
          <el-form-item prop="username">
            <el-input size="large" v-model="data.form.username" placeholder="请输入账号" :prefix-icon="User"></el-input>
          </el-form-item>
          <el-form-item prop="password">
            <el-input size="large" show-password v-model="data.form.password" placeholder="请输入密码"
              :prefix-icon="Lock"></el-input>
          </el-form-item>
          <el-form-item prop="password2">
            <el-input size="large" show-password v-model="data.form.password2" placeholder="请确认密码"
              :prefix-icon="Lock"></el-input>
          </el-form-item>
          <div style="margin-bottom:20px;display:flex;justify-content: center;width: 100%">
            <el-button @click="adduser" type="primary" size="large" style="width: 50%;">注册</el-button>
          </div>
          <div style="text-align: right">已有账号?去<a style="color: #0742b1;text-decoration: none" href="/login">登录</a>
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
const formref = ref(null)
const validatePass = (rule, value, callback) => {
  if (!value) {
    callback(new Error("请再次确认密码"));
  } else if (value !== data.form.password) {
    callback(new Error("两次密码不一致"));
  } else {
    callback();
  }
};

// 密码格式校验：至少8位且包含英文字母
const validatePassword = (rule, value, callback) => {
  if (!value) {
    callback(new Error("请输入密码"));
  } else if (value.length < 8) {
    callback(new Error("密码长度至少为8位"));
  } else if (!/[a-zA-Z]/.test(value)) {
    callback(new Error("密码必须包含英文字母"));
  } else {
    callback();
  }
};

const data = reactive({
  form: {
    
  },
  rules: {
    username: [
      { required: true, message: "请输入账号", trigger: "blur" }
    ],
    password: [
      { validator: validatePassword, trigger: "blur" }
    ],
    password2: [
      { validator: validatePass, trigger: "blur" }
    ],
  },
})
const adduser = () => {
  formref.value.validate((valid) => {
    if (valid) {
      request.post("/adduser", data.form).then((res) => {
        if (res.code === '200') {
          console.log(res.data);
          ElMessage.success("注册成功");
          location.href = '/login';
        } else {
          ElMessage.error(res.msg)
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
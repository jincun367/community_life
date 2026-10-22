<template>
  <div class="dowebok" :class="{ 's--signup': isSignUp }">
    <div class="form sign-in">
      <h2>欢迎回来</h2>
      <label>
        <span>邮箱</span>
        <input type="email" v-model="loginForm.email" />
      </label>
      <label>
        <span>密码</span>
        <input type="password" v-model="loginForm.password" />
      </label>
      <p class="forgot-pass"><a href="javascript:">忘记密码？</a></p>
      <button type="button" class="submit" @click="handleLogin">登 录</button>
      <button type="button" class="fb-btn">使用 <span>微信</span> 帐号登录</button>
      <p v-if="loginError" class="error">{{ loginError }}</p>
    </div>
    <div class="sub-cont">
      <div class="img">
        <div class="img__text m--up">
          <h2>还未注册？</h2>
          <p>立即注册，发现大量机会！</p>
        </div>
        <div class="img__text m--in">
          <h2>已有帐号？</h2>
          <p>有帐号就登录吧，好久不见了！</p>
        </div>
        <div class="img__btn" @click="toggleForm">
          <span class="m--up">注 册</span>
          <span class="m--in">登 录</span>
        </div>
      </div>
      <div class="form sign-up">
        <h2>立即注册</h2>
        <label>
          <span>用户名</span>
          <input type="text" v-model="registerForm.username" />
        </label>
        <label>
          <span>邮箱</span>
          <input type="email" v-model="registerForm.email" />
        </label>
        <label>
          <span>密码</span>
          <input type="password" v-model="registerForm.password" />
        </label>
        <button type="button" class="submit" @click="handleRegister">注 册</button>
        <button type="button" class="fb-btn">使用 <span>微信</span> 帐号注册</button>
        <p v-if="registerError" class="error">{{ registerError }}</p>
        <p v-if="registerSuccess" class="success">{{ registerSuccess }}</p>
      </div>
    </div>
  </div>
</template>
<script setup>
import { ref, reactive } from "vue";
import { useRouter } from "vue-router";
import request from "@/API/request";
import { useUserStore } from "@/stores/user";

const router = useRouter();
const userStore = useUserStore();

const loginForm = reactive({
  email: "",
  password: ""
});

const registerForm = reactive({
  username: "",
  email: "",
  password: ""
});

const loginError = ref("");
const registerError = ref("");
const registerSuccess = ref("");
const isSignUp = ref(false);

const toggleForm = () => {
  isSignUp.value = !isSignUp.value;
  loginError.value = "";
  registerError.value = "";
  registerSuccess.value = "";
};

const handleLogin = async () => {
  loginError.value = "";
  if (!loginForm.email || !loginForm.password) {
    loginError.value = "请填写完整信息";
    return;
  }

  try {
    const data = await request.post('/user/login', {
      email: loginForm.email,
      password: loginForm.password
    });

    if (data.code === 200 && data.data) {
      userStore.setToken(data.data.token);
      userStore.setUsername(data.data.username);
      localStorage.setItem("role", data.data.role || "user");
      router.push('/');
    } else {
      loginError.value = data.msg || '登录失败';
    }
  } catch (error) {
    loginError.value = '网络错误，请稍后重试';
    console.error(error);
  }
};

const handleRegister = async () => {
  registerError.value = "";
  registerSuccess.value = "";

  if (!registerForm.username || !registerForm.email || !registerForm.password) {
    registerError.value = "请填写完整信息";
    return;
  }

  try {
    const data = await request.post('/user/register', {
      username: registerForm.username,
      email: registerForm.email,
      password: registerForm.password
    });

    if (data.code === 200) {
      registerSuccess.value = '注册成功，请登录';
      registerForm.username = "";
      registerForm.email = "";
      registerForm.password = "";
      setTimeout(() => {
        toggleForm();
      }, 1500);
    } else {
      registerError.value = data.msg || '注册失败';
    }
  } catch (error) {
    registerError.value = '网络错误，请稍后重试';
    console.error(error);
  }
};
</script>
<style scoped>
*, *:before, *:after {
  box-sizing: border-box;
  margin: 0;
  padding: 0;
}

body {
  font-family: 'Open Sans', Helvetica, Arial, sans-serif;
  background: #0D1117;
}

input, button {
  border: none;
  outline: none;
  background: none;
  font-family: 'Open Sans', Helvetica, Arial, sans-serif;
}

.tip {
  font-size: 20px;
  margin: 40px auto 50px;
  text-align: center;
}

.dowebok {
  padding:5px;
  border: 1px solid #30363D;
  overflow: hidden;
  position: absolute;
  left: 50%;
  top: 50%;
  width: 900px;
  height: 550px;
  margin: -300px 0 0 -450px;
  background: #161B22;
}

.form {
  position: relative;
  width: 640px;
  height: 100%;
  transition: -webkit-transform 0.6s ease-in-out;
  transition: transform 0.6s ease-in-out;
  transition: transform 0.6s ease-in-out, -webkit-transform 0.6s ease-in-out;
  padding: 50px 30px 0;
}

.sub-cont {
  overflow: hidden;
  position: absolute;
  left: 640px;
  top: 0;
  width: 900px;
  height: 100%;
  padding-left: 260px;
  background: #161B22;
  transition: -webkit-transform 0.6s ease-in-out;
  transition: transform 0.6s ease-in-out;
  transition: transform 0.6s ease-in-out, -webkit-transform 0.6s ease-in-out;
}

.dowebok.s--signup .sub-cont {
  -webkit-transform: translate3d(-640px, 0, 0);
  transform: translate3d(-640px, 0, 0);
}

button {
  display: block;
  margin: 0 auto;
  width: 260px;
  height: 36px;
  border-radius: 30px;
  color: #fff;
  font-size: 15px;
  cursor: pointer;
}

.img {
  overflow: hidden;
  z-index: 2;
  position: absolute;
  left: 0;
  top: 0;
  width: 260px;
  height: 100%;
  padding-top: 360px;
}

.img:before {
  content: '';
  position: absolute;
  right: 0;
  top: 0;
  width: 900px;
  height: 100%;
  background-image: url(https://images.unsplash.com/photo-1506905925346-21bda4d32df4?w=900&h=550&fit=crop);
  background-size: cover;
  transition: -webkit-transform 0.6s ease-in-out;
  transition: transform 0.6s ease-in-out;
  transition: transform 0.6s ease-in-out, -webkit-transform 0.6s ease-in-out;
}

.img:after {
  content: '';
  position: absolute;
  left: 0;
  top: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.6);
}

.dowebok.s--signup .img:before {
  -webkit-transform: translate3d(640px, 0, 0);
  transform: translate3d(640px, 0, 0);
}

.img__text {
  z-index: 2;
  position: absolute;
  left: 0;
  top: 50px;
  width: 100%;
  padding: 0 20px;
  text-align: center;
  color: #fff;
  transition: -webkit-transform 0.6s ease-in-out;
  transition: transform 0.6s ease-in-out;
  transition: transform 0.6s ease-in-out, -webkit-transform 0.6s ease-in-out;
}

.img__text h2 {
  margin-bottom: 10px;
  font-weight: normal;
}

.img__text p {
  font-size: 14px;
  line-height: 1.5;
}

.dowebok.s--signup .img__text.m--up {
  -webkit-transform: translateX(520px);
  transform: translateX(520px);
}
.img__text.m--in {
  -webkit-transform: translateX(-520px);
  transform: translateX(-520px);
}

.dowebok.s--signup .img__text.m--in {
  -webkit-transform: translateX(0);
  transform: translateX(0);
}

.img__btn {
  overflow: hidden;
  z-index: 2;
  position: relative;
  width: 100px;
  height: 36px;
  margin: 0 auto;
  background: transparent;
  color: #fff;
  text-transform: uppercase;
  font-size: 15px;
  cursor: pointer;
}
.img__btn:after {
  content: '';
  z-index: 2;
  position: absolute;
  left: 0;
  top: 0;
  width: 100%;
  height: 100%;
  border: 2px solid #fff;
  border-radius: 30px;
}

.img__btn span {
  position: absolute;
  left: 0;
  top: 0;
  display: flex;
  justify-content: center;
  align-items: center;
  width: 100%;
  height: 100%;
  transition: -webkit-transform 0.6s;
  transition: transform 0.6s;
  transition: transform 0.6s, -webkit-transform 0.6s;
}

.img__btn span.m--in {
  -webkit-transform: translateY(-72px);
  transform: translateY(-72px);
}

.dowebok.s--signup .img__btn span.m--in {
  -webkit-transform: translateY(0);
  transform: translateY(0);
}

.dowebok.s--signup .img__btn span.m--up {
  -webkit-transform: translateY(72px);
  transform: translateY(72px);
}

h2 {
  width: 100%;
  font-size: 26px;
  text-align: center;
  color: #E6EDF3;
}

label {
  display: block;
  width: 260px;
  margin: 25px auto 0;
  text-align: center;
}

label span {
  font-size: 12px;
  color: #8B949E;
  text-transform: uppercase;
}

input {
  display: block;
  width: 100%;
  margin-top: 5px;
  padding-bottom: 5px;
  font-size: 16px;
  border-bottom: 1px solid #30363D;
  text-align: center;
  color: #E6EDF3;
}

input::placeholder {
  color: #6E7681;
}

.forgot-pass {
  margin-top: 15px;
  text-align: center;
  font-size: 12px;
  color: #8B949E;
}

.forgot-pass a {
  color: #8B949E;
}

.submit {
  margin-top: 40px;
  margin-bottom: 20px;
  background: #4D6BFE;
  text-transform: uppercase;
}

.submit:hover {
  background: #3D5BEE;
}

.fb-btn {
  border: 2px solid #30363D;
  color: #8B949E;
}
.fb-btn span {
  font-weight: bold;
  color: #E6EDF3;
}

.sign-in {
  transition-timing-function: ease-out;
}
.dowebok.s--signup .sign-in {
  transition-timing-function: ease-in-out;
  transition-duration: 0.6s;
  -webkit-transform: translate3d(640px, 0, 0);
  transform: translate3d(640px, 0, 0);
}

.sign-up {
  -webkit-transform: translate3d(-900px, 0, 0);
  transform: translate3d(-900px, 0, 0);
}
.dowebok.s--signup .sign-up {
  -webkit-transform: translate3d(0, 0, 0);
  transform: translate3d(0, 0, 0);
}

.error {
  color: #F85149;
  text-align: center;
  margin-top: 10px;
  font-size: 12px;
}

.success {
  color: #3FB950;
  text-align: center;
  margin-top: 10px;
  font-size: 12px;
}
</style>

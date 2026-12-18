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

<template>
  <div class="login-page">
    <div class="login-card">
      <aside class="signboard">
        <div class="signboard-inner">
          <div class="signboard-brand">
            <span class="lamp" aria-hidden="true"></span>
            <span>社区生活圈</span>
          </div>
          <p class="signboard-title">街角有灯，<br />邻里有人。</p>
          <p class="signboard-desc">
            在这里买卖闲置、聊聊日常，也让每一件小纠纷都有公开的裁决。
          </p>
        </div>
      </aside>

      <div class="form-panel">
        <div class="form-tabs" role="tablist" aria-label="登录或注册">
          <button
            type="button"
            role="tab"
            class="form-tab"
            :class="{ active: !isSignUp }"
            :aria-selected="!isSignUp"
            @click="isSignUp && toggleForm()"
          >
            登录
          </button>
          <button
            type="button"
            role="tab"
            class="form-tab"
            :class="{ active: isSignUp }"
            :aria-selected="isSignUp"
            @click="!isSignUp && toggleForm()"
          >
            注册
          </button>
        </div>

        <form v-if="!isSignUp" class="form" @submit.prevent="handleLogin">
          <h2 class="form-title">欢迎回来</h2>
          <p class="form-hint">用邮箱和密码，回到社区。</p>

          <div class="form-field">
            <label for="login-email">邮箱</label>
            <input
              id="login-email"
              v-model="loginForm.email"
              type="email"
              class="control"
              placeholder="name@example.com"
              autocomplete="email"
            />
          </div>
          <div class="form-field">
            <label for="login-password">密码</label>
            <input
              id="login-password"
              v-model="loginForm.password"
              type="password"
              class="control"
              placeholder="请输入密码"
              autocomplete="current-password"
            />
          </div>

          <p v-if="loginError" class="note note-error" role="alert">{{ loginError }}</p>

          <button type="submit" class="btn btn-primary submit-btn">登录</button>
        </form>

        <form v-else class="form" @submit.prevent="handleRegister">
          <h2 class="form-title">加入社区</h2>
          <p class="form-hint">创建账号，今晚就开张。</p>

          <div class="form-field">
            <label for="register-username">用户名</label>
            <input
              id="register-username"
              v-model="registerForm.username"
              type="text"
              class="control"
              placeholder="街坊们怎么称呼你"
              autocomplete="username"
            />
          </div>
          <div class="form-field">
            <label for="register-email">邮箱</label>
            <input
              id="register-email"
              v-model="registerForm.email"
              type="email"
              class="control"
              placeholder="name@example.com"
              autocomplete="email"
            />
          </div>
          <div class="form-field">
            <label for="register-password">密码</label>
            <input
              id="register-password"
              v-model="registerForm.password"
              type="password"
              class="control"
              placeholder="设置登录密码"
              autocomplete="new-password"
            />
          </div>

          <p v-if="registerError" class="note note-error" role="alert">{{ registerError }}</p>
          <p v-if="registerSuccess" class="note note-success">{{ registerSuccess }}</p>

          <button type="submit" class="btn btn-primary submit-btn">注册</button>
        </form>
      </div>
    </div>
  </div>
</template>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 32px 20px;
  background:
    radial-gradient(560px 360px at 82% 12%, rgba(242, 153, 74, 0.14), transparent 70%),
    var(--bg);
}

.login-card {
  width: min(920px, 100%);
  display: grid;
  grid-template-columns: minmax(0, 0.95fr) minmax(0, 1.05fr);
  background: var(--surface);
  border: 1px solid var(--line-strong);
  border-radius: 22px;
  overflow: hidden;
  box-shadow: var(--shadow);
}

.signboard {
  position: relative;
  background:
    linear-gradient(180deg, rgba(14, 20, 32, 0.55), rgba(14, 20, 32, 0.92)),
    url("/homeback.png") 62% center / cover no-repeat;
  padding: 44px 36px;
  display: flex;
  align-items: flex-end;
  min-height: 460px;
}

.signboard-inner {
  position: relative;
  z-index: 1;
}

.signboard-brand {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  font-family: var(--font-display);
  font-size: 18px;
  font-weight: 700;
  letter-spacing: 0.1em;
  color: var(--text);
}

.lamp {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: var(--orange);
  box-shadow: 0 0 0 3px var(--orange-soft), 0 0 16px rgba(242, 153, 74, 0.8);
}

.signboard-title {
  margin-top: 40px;
  font-family: var(--font-display);
  font-size: clamp(32px, 4vw, 44px);
  font-weight: 700;
  line-height: 1.25;
  letter-spacing: 0.06em;
  color: var(--text);
}

.signboard-desc {
  margin-top: 16px;
  max-width: 22em;
  color: var(--muted);
  font-size: 14px;
  line-height: 1.8;
}

.form-panel {
  padding: 36px 40px 40px;
}

.form-tabs {
  display: inline-flex;
  padding: 4px;
  background: var(--well);
  border: 1px solid var(--line);
  border-radius: 10px;
  margin-bottom: 28px;
}

.form-tab {
  padding: 8px 24px;
  border: none;
  border-radius: 8px;
  background: transparent;
  color: var(--muted);
  font-size: 14px;
  transition: background-color 0.15s ease, color 0.15s ease;
}

.form-tab:hover {
  color: var(--text);
}

.form-tab.active {
  background: var(--orange);
  color: var(--orange-ink);
  font-weight: 600;
}

.form-title {
  font-family: var(--font-display);
  font-size: 26px;
  font-weight: 700;
  letter-spacing: 0.04em;
  color: var(--text);
}

.form-hint {
  margin: 6px 0 24px;
  color: var(--muted);
  font-size: 14px;
}

.submit-btn {
  width: 100%;
  padding: 12px 20px;
  margin-top: 8px;
  font-size: 15px;
}

.form .note {
  margin: -6px 0 12px;
}

@media (max-width: 760px) {
  .login-card {
    grid-template-columns: 1fr;
  }

  .signboard {
    min-height: 200px;
    padding: 26px 22px;
  }

  .signboard-title {
    margin-top: 18px;
    font-size: 28px;
  }

  .signboard-desc {
    display: none;
  }

  .form-panel {
    padding: 26px 22px 30px;
  }
}
</style>

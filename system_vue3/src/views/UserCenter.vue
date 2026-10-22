<script setup>
import { ref, onMounted } from "vue";
import { useUserStore } from "@/stores/user";
import { updateUserInfo, updatePassword } from "@/untils/UserRequest";

const userStore = useUserStore();
const activeTab = ref("info");

const editForm = ref({
  username: "",
  phone: "",
  bio: "",
});
const isEditing = ref(false);
const editMsg = ref("");

const passwordForm = ref({
  oldPassword: "",
  newPassword: "",
  confirmPassword: "",
});
const passwordMsg = ref("");
const passwordSuccess = ref("");

const tabs = [
  { key: "info", label: "基本信息" },
  { key: "password", label: "修改密码" },
];

onMounted(async () => {
  await userStore.fetchUserInfo();
  if (userStore.userInfo) {
    editForm.value.username = userStore.userInfo.username || "";
    editForm.value.phone = userStore.userInfo.phone || "";
    editForm.value.bio = userStore.userInfo.bio || "";
  }
});

const startEdit = () => {
  isEditing.value = true;
  editMsg.value = "";
};

const cancelEdit = () => {
  isEditing.value = false;
  editMsg.value = "";
  if (userStore.userInfo) {
    editForm.value.username = userStore.userInfo.username || "";
    editForm.value.phone = userStore.userInfo.phone || "";
    editForm.value.bio = userStore.userInfo.bio || "";
  }
};

const submitEdit = async () => {
  if (!editForm.value.username.trim()) {
    editMsg.value = "用户名不能为空";
    return;
  }
  try {
    const res = await updateUserInfo({
      username: editForm.value.username,
      phone: editForm.value.phone,
      bio: editForm.value.bio,
    });
    if (res.code === 200) {
      editMsg.value = "更新成功";
      userStore.setUsername(editForm.value.username);
      await userStore.fetchUserInfo();
      isEditing.value = false;
    } else {
      editMsg.value = res.msg || "更新失败";
    }
  } catch {
    editMsg.value = "网络错误，请稍后重试";
  }
};

const submitPassword = async () => {
  passwordMsg.value = "";
  passwordSuccess.value = "";

  if (!passwordForm.value.oldPassword) {
    passwordMsg.value = "请输入原密码";
    return;
  }
  if (!passwordForm.value.newPassword) {
    passwordMsg.value = "请输入新密码";
    return;
  }
  if (passwordForm.value.newPassword !== passwordForm.value.confirmPassword) {
    passwordMsg.value = "两次密码输入不一致";
    return;
  }

  try {
    const res = await updatePassword({
      oldPassword: passwordForm.value.oldPassword,
      newPassword: passwordForm.value.newPassword,
    });
    if (res.code === 200) {
      passwordSuccess.value = "密码修改成功";
      passwordForm.value = {
        oldPassword: "",
        newPassword: "",
        confirmPassword: "",
      };
    } else {
      passwordMsg.value = res.msg || "修改失败";
    }
  } catch {
    passwordMsg.value = "网络错误，请稍后重试";
  }
};

const formatDate = (dateStr) => {
  if (!dateStr) return "";
  const d = new Date(dateStr);
  const year = d.getFullYear();
  const month = String(d.getMonth() + 1).padStart(2, "0");
  const day = String(d.getDate()).padStart(2, "0");
  return `${year}-${month}-${day}`;
};
</script>

<template>
  <div class="user-center">
    <div class="user-header">
      <div class="avatar-section">
        <div class="avatar-circle">
          {{ userStore.userInfo?.username?.charAt(0) || "U" }}
        </div>
      </div>
      <div class="user-basic">
        <h2>{{ userStore.userInfo?.username || "用户" }}</h2>
        <p class="user-email">{{ userStore.userInfo?.email || "" }}</p>
        <p class="user-time">
          注册时间：{{ formatDate(userStore.userInfo?.createTime) }}
        </p>
      </div>
    </div>

    <div class="tab-bar">
      <button
        v-for="tab in tabs"
        :key="tab.key"
        class="tab-btn"
        :class="{ active: activeTab === tab.key }"
        @click="activeTab = tab.key"
      >
        {{ tab.label }}
      </button>
    </div>

    <div class="tab-content">
      <div v-if="activeTab === 'info'" class="info-panel">
        <div class="info-card">
          <div class="info-item">
            <span class="info-label">用户名</span>
            <span v-if="!isEditing" class="info-value">{{
              userStore.userInfo?.username
            }}</span>
            <input
              v-else
              v-model="editForm.username"
              type="text"
              class="info-input"
            />
          </div>
          <div class="info-item">
            <span class="info-label">邮箱</span>
            <span class="info-value info-disabled">{{
              userStore.userInfo?.email
            }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">手机号</span>
            <span v-if="!isEditing" class="info-value">{{
              userStore.userInfo?.phone || "未填写"
            }}</span>
            <input
              v-else
              v-model="editForm.phone"
              type="text"
              class="info-input"
              placeholder="请输入手机号"
            />
          </div>
          <div class="info-item">
            <span class="info-label">个人简介</span>
            <span v-if="!isEditing" class="info-value">{{
              userStore.userInfo?.bio || "未填写"
            }}</span>
            <input
              v-else
              v-model="editForm.bio"
              type="text"
              class="info-input"
              placeholder="请输入个人简介"
            />
          </div>

          <div v-if="editMsg" class="form-msg" :class="{ success: editMsg === '更新成功' }">
            {{ editMsg }}
          </div>

          <div class="info-actions">
            <button v-if="!isEditing" class="btn btn-primary" @click="startEdit">
              编辑资料
            </button>
            <template v-else>
              <button class="btn btn-primary" @click="submitEdit">保存</button>
              <button class="btn btn-cancel" @click="cancelEdit">取消</button>
            </template>
          </div>
        </div>
      </div>

      <div v-if="activeTab === 'password'" class="password-panel">
        <div class="info-card">
          <div class="form-group">
            <label>原密码</label>
            <input
              v-model="passwordForm.oldPassword"
              type="password"
              class="form-input"
              placeholder="请输入原密码"
            />
          </div>
          <div class="form-group">
            <label>新密码</label>
            <input
              v-model="passwordForm.newPassword"
              type="password"
              class="form-input"
              placeholder="请输入新密码"
            />
          </div>
          <div class="form-group">
            <label>确认新密码</label>
            <input
              v-model="passwordForm.confirmPassword"
              type="password"
              class="form-input"
              placeholder="请再次输入新密码"
            />
          </div>

          <div v-if="passwordMsg" class="form-msg error">{{ passwordMsg }}</div>
          <div v-if="passwordSuccess" class="form-msg success">{{ passwordSuccess }}</div>

          <div class="info-actions">
            <button class="btn btn-primary" @click="submitPassword">
              修改密码
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.user-center {
  max-width: 720px;
  margin: 40px auto;
  padding: 0 20px;
}

.user-header {
  display: flex;
  align-items: center;
  gap: 24px;
  padding: 28px;
  background: #161B22;
  border: 1px solid #30363D;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.3);
  margin-bottom: 20px;
}

.avatar-section {
  flex-shrink: 0;
}

.avatar-circle {
  width: 72px;
  height: 72px;
  border-radius: 50%;
  background: linear-gradient(135deg, #4D6BFE, #3D5BEE);
  color: #fff;
  font-size: 28px;
  font-weight: bold;
  display: flex;
  align-items: center;
  justify-content: center;
}

.user-basic h2 {
  margin: 0 0 6px;
  font-size: 22px;
  color: #E6EDF3;
}

.user-email {
  margin: 0 0 4px;
  color: #8B949E;
  font-size: 14px;
}

.user-time {
  margin: 0;
  color: #6E7681;
  font-size: 13px;
}

.tab-bar {
  display: flex;
  gap: 0;
  margin-bottom: 0;
  background: #161B22;
  border: 1px solid #30363D;
  border-radius: 12px 12px 0 0;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.3);
  overflow: hidden;
}

.tab-btn {
  flex: 1;
  padding: 14px 0;
  text-align: center;
  background: none;
  border: none;
  font-size: 15px;
  color: #8B949E;
  cursor: pointer;
  border-bottom: 2px solid transparent;
  transition: all 0.2s;
}

.tab-btn:hover {
  color: #E6EDF3;
  background: #1C2333;
}

.tab-btn.active {
  color: #4D6BFE;
  border-bottom-color: #4D6BFE;
  font-weight: 500;
  background: #1C2333;
}

.tab-content {
  background: #161B22;
  border: 1px solid #30363D;
  border-top: none;
  border-radius: 0 0 12px 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.3);
  padding: 28px;
}

.info-card {
  max-width: 480px;
}

.info-item {
  display: flex;
  align-items: center;
  padding: 14px 0;
  border-bottom: 1px solid #30363D;
}

.info-item:last-of-type {
  border-bottom: none;
}

.info-label {
  width: 80px;
  color: #8B949E;
  font-size: 14px;
  flex-shrink: 0;
}

.info-value {
  color: #E6EDF3;
  font-size: 14px;
}

.info-disabled {
  color: #6E7681;
}

.info-input {
  flex: 1;
  padding: 6px 10px;
  border: 1px solid #30363D;
  border-radius: 4px;
  font-size: 14px;
  outline: none;
  transition: border-color 0.2s;
  background: #0D1117;
  color: #E6EDF3;
}

.info-input:focus {
  border-color: #4D6BFE;
}

.info-actions {
  margin-top: 20px;
  display: flex;
  gap: 12px;
}

.btn {
  padding: 10px 24px;
  border-radius: 6px;
  font-size: 14px;
  cursor: pointer;
  border: none;
  transition: all 0.2s;
}

.btn-primary {
  background: #4D6BFE;
  color: #fff;
}

.btn-primary:hover {
  background: #3D5BEE;
}

.btn-cancel {
  background: #1C2333;
  color: #8B949E;
  border: 1px solid #30363D;
}

.btn-cancel:hover {
  background: #30363D;
}

.form-msg {
  margin-top: 12px;
  padding: 8px 12px;
  border-radius: 4px;
  font-size: 13px;
  border: 1px solid transparent;
}

.form-msg.error {
  background: rgba(248, 81, 73, 0.1);
  color: #F85149;
  border-color: rgba(248, 81, 73, 0.3);
}

.form-msg.success {
  background: rgba(63, 185, 80, 0.1);
  color: #3FB950;
  border-color: rgba(63, 185, 80, 0.3);
}

.password-panel .info-card {
  max-width: 400px;
}

.form-group {
  margin-bottom: 16px;
}

.form-group label {
  display: block;
  margin-bottom: 6px;
  font-size: 14px;
  color: #E6EDF3;
}

.form-input {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid #30363D;
  border-radius: 6px;
  font-size: 14px;
  outline: none;
  box-sizing: border-box;
  transition: border-color 0.2s;
  background: #0D1117;
  color: #E6EDF3;
}

.form-input:focus {
  border-color: #4D6BFE;
}

.form-input::placeholder {
  color: #6E7681;
}
</style>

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
  <section class="page page--narrow user-center">
    <div class="profile-card">
      <div class="avatar-circle">
        {{ userStore.userInfo?.username?.charAt(0) || "U" }}
      </div>
      <div class="profile-info">
        <h1 class="profile-name">{{ userStore.userInfo?.username || "用户" }}</h1>
        <p class="profile-email">{{ userStore.userInfo?.email || "" }}</p>
        <p class="profile-time">加入社区于 {{ formatDate(userStore.userInfo?.createTime) || "—" }}</p>
      </div>
    </div>

    <div class="tab-bar" role="tablist" aria-label="个人中心">
      <button
        v-for="tab in tabs"
        :key="tab.key"
        type="button"
        role="tab"
        class="tab-btn"
        :class="{ active: activeTab === tab.key }"
        :aria-selected="activeTab === tab.key"
        @click="activeTab = tab.key"
      >
        {{ tab.label }}
      </button>
    </div>

    <div class="panel">
      <div v-if="activeTab === 'info'" class="info-panel">
        <div class="info-item">
          <span class="info-label">用户名</span>
          <span v-if="!isEditing" class="info-value">{{ userStore.userInfo?.username }}</span>
          <input v-else v-model="editForm.username" type="text" class="control" />
        </div>
        <div class="info-item">
          <span class="info-label">邮箱</span>
          <span class="info-value info-disabled">{{ userStore.userInfo?.email }}</span>
        </div>
        <div class="info-item">
          <span class="info-label">手机号</span>
          <span v-if="!isEditing" class="info-value">{{ userStore.userInfo?.phone || "未填写" }}</span>
          <input
            v-else
            v-model="editForm.phone"
            type="text"
            class="control"
            placeholder="请输入手机号"
          />
        </div>
        <div class="info-item">
          <span class="info-label">个人简介</span>
          <span v-if="!isEditing" class="info-value">{{ userStore.userInfo?.bio || "未填写" }}</span>
          <input
            v-else
            v-model="editForm.bio"
            type="text"
            class="control"
            placeholder="用一句话介绍自己"
          />
        </div>

        <p
          v-if="editMsg"
          class="note form-msg"
          :class="editMsg === '更新成功' ? 'note-success' : 'note-error'"
        >
          {{ editMsg }}
        </p>

        <div class="info-actions">
          <button v-if="!isEditing" type="button" class="btn btn-primary" @click="startEdit">
            编辑资料
          </button>
          <template v-else>
            <button type="button" class="btn btn-primary" @click="submitEdit">保存</button>
            <button type="button" class="btn btn-ghost" @click="cancelEdit">取消</button>
          </template>
        </div>
      </div>

      <div v-if="activeTab === 'password'" class="password-panel">
        <div class="form-field">
          <label for="old-password">原密码</label>
          <input
            id="old-password"
            v-model="passwordForm.oldPassword"
            type="password"
            class="control"
            placeholder="请输入原密码"
            autocomplete="current-password"
          />
        </div>
        <div class="form-field">
          <label for="new-password">新密码</label>
          <input
            id="new-password"
            v-model="passwordForm.newPassword"
            type="password"
            class="control"
            placeholder="请输入新密码"
            autocomplete="new-password"
          />
        </div>
        <div class="form-field">
          <label for="confirm-password">确认新密码</label>
          <input
            id="confirm-password"
            v-model="passwordForm.confirmPassword"
            type="password"
            class="control"
            placeholder="请再次输入新密码"
            autocomplete="new-password"
          />
        </div>

        <p v-if="passwordMsg" class="note note-error form-msg">{{ passwordMsg }}</p>
        <p v-if="passwordSuccess" class="note note-success form-msg">{{ passwordSuccess }}</p>

        <div class="info-actions">
          <button type="button" class="btn btn-primary" @click="submitPassword">修改密码</button>
        </div>
      </div>
    </div>
  </section>
</template>

<style scoped>
.user-center {
  max-width: 820px;
}

.profile-card {
  display: flex;
  align-items: center;
  gap: 22px;
  padding: 26px 28px;
  margin-bottom: 20px;
  background: var(--surface);
  border: 1px solid var(--line);
  border-top: 2px solid var(--orange);
  border-radius: var(--radius-md);
}

.avatar-circle {
  width: 68px;
  height: 68px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  background: var(--orange-soft);
  border: 2px solid rgba(242, 153, 74, 0.5);
  color: var(--orange-bright);
  font-family: var(--font-display);
  font-size: 28px;
  font-weight: 700;
}

.profile-info {
  min-width: 0;
}

.profile-name {
  font-family: var(--font-display);
  font-size: 24px;
  font-weight: 700;
  letter-spacing: 0.03em;
  color: var(--text);
}

.profile-email {
  margin-top: 2px;
  color: var(--muted);
  font-size: 14px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.profile-time {
  margin-top: 4px;
  color: var(--faint);
  font-size: 13px;
}

.tab-bar {
  display: flex;
  gap: 4px;
  padding: 4px;
  margin-bottom: 14px;
  background: var(--well);
  border: 1px solid var(--line);
  border-radius: 12px;
}

.tab-btn {
  flex: 1;
  padding: 9px 0;
  border: none;
  border-radius: 9px;
  background: transparent;
  color: var(--muted);
  font-size: 14px;
  transition: background-color 0.15s ease, color 0.15s ease;
}

.tab-btn:hover {
  color: var(--text);
}

.tab-btn.active {
  background: var(--surface-2);
  color: var(--orange-bright);
  font-weight: 600;
}

.panel {
  padding: 26px 28px;
  background: var(--surface);
  border: 1px solid var(--line);
  border-radius: var(--radius-md);
}

.info-panel {
  max-width: 520px;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 16px;
  min-height: 54px;
  padding: 10px 0;
  border-bottom: 1px solid var(--line);
}

.info-label {
  width: 78px;
  flex-shrink: 0;
  color: var(--muted);
  font-size: 14px;
}

.info-value {
  flex: 1;
  color: var(--text);
  font-size: 14px;
  word-break: break-word;
}

.info-disabled {
  color: var(--faint);
}

.info-item .control {
  flex: 1;
  padding: 8px 12px;
}

.form-msg {
  margin-top: 14px;
}

.info-actions {
  display: flex;
  gap: 10px;
  margin-top: 20px;
}

.password-panel {
  max-width: 420px;
}

@media (max-width: 600px) {
  .profile-card {
    padding: 20px 18px;
    gap: 16px;
  }

  .avatar-circle {
    width: 54px;
    height: 54px;
    font-size: 22px;
  }

  .panel {
    padding: 20px 16px;
  }

  .info-item {
    gap: 10px;
  }

  .info-label {
    width: 64px;
  }
}
</style>

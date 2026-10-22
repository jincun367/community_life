<script setup>
import { ref, onMounted, onBeforeUnmount } from "vue";
import { useRouter, useRoute } from "vue-router";
import { getAnimeList } from "@/untils/AnimeRequest";
import { useUserStore } from "@/stores/user";

const router = useRouter();
const route = useRoute();
const userStore = useUserStore();
const navList = ref([]);
const dropdownOpen = ref(false);

const loadNav = async () => {
  try {
    const res = await getAnimeList();
    console.log("获取到的导航数据:", res);
    navList.value = res;
  } catch (err) {
    console.error("获取导航数据失败:", err);
  }
};

const isActive = (path) => {
  return route.path === path;
};

const toggleDropdown = () => {
  dropdownOpen.value = !dropdownOpen.value;
};

const closeDropdown = (e) => {
  if (!e.target.closest(".user-dropdown")) {
    dropdownOpen.value = false;
  }
};

const goToUserCenter = () => {
  dropdownOpen.value = false;
  router.push("/user-center");
};

const logout = () => {
  userStore.logout();
  dropdownOpen.value = false;
  router.push("/login");
};

onMounted(() => {
  loadNav();
  if (userStore.token) {
    userStore.fetchUserInfo();
  }
  document.addEventListener("click", closeDropdown);
});

onBeforeUnmount(() => {
  document.removeEventListener("click", closeDropdown);
});
</script>

<template>
  <nav class="navbar">
    <div class="navbar-brand">社区生活圈</div>

    <div class="navbar-links">
      <router-link
        v-for="item in navList"
        :key="item.id"
        :to="item.path"
        class="nav-item"
        :class="{ active: isActive(item.path) }"
      >
        {{ item.name }}
      </router-link>
    </div>

    <div class="navbar-actions">
      <router-link to="/publish" class="publish-btn">+ 发布好物</router-link>
      <div class="user-dropdown">
        <button class="user-btn" @click.stop="toggleDropdown">
          <span class="user-avatar">
            {{ userStore.username?.charAt(0) || "U" }}
          </span>
          <span class="user-name">{{ userStore.username || "用户" }}</span>
          <span class="arrow" :class="{ open: dropdownOpen }">▾</span>
        </button>
        <div class="dropdown-menu" :class="{ show: dropdownOpen }">
          <button class="dropdown-item" @click="goToUserCenter">
            👤 个人中心
          </button>
          <button class="dropdown-item logout" @click="logout">
            🚪 退出登录
          </button>
        </div>
      </div>
    </div>
  </nav>
</template>

<style scoped>
.navbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 40px;
  height: 60px;
  background: #000;
  color: #D4C5A9;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.5);
}

.navbar-brand {
  font-size: 20px;
  font-weight: bold;
  white-space: nowrap;
}

.navbar-links {
  display: flex;
  gap: 10px;
}

.nav-item {
  position: relative;
  z-index: 1;
  color: rgba(212, 197, 169, 0.7);
  text-decoration: none;
  padding: 8px 16px;
  border-radius: 6px;
  transition: color 0.2s;
}

.nav-item:hover {
  color: #D4C5A9;
  background: rgba(212, 197, 169, 0.12);
}

.nav-item.active {
  color: #D4C5A9;
  font-weight: 600;
}

.navbar-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.publish-btn {
  padding: 8px 16px;
  background: rgba(212, 197, 169, 0.15);
  color: #D4C5A9;
  text-decoration: none;
  border-radius: 6px;
  white-space: nowrap;
  font-weight: 500;
  transition: background 0.2s;
  border: 1px solid rgba(212, 197, 169, 0.3);
}

.publish-btn:hover {
  background: rgba(212, 197, 169, 0.25);
}

.user-dropdown {
  position: relative;
}

.user-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  background: rgba(212, 197, 169, 0.12);
  color: #D4C5A9;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
  transition: background 0.2s;
}

.user-btn:hover {
  background: rgba(212, 197, 169, 0.22);
}

.user-avatar {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background: rgba(212, 197, 169, 0.25);
  color: #D4C5A9;
  font-size: 13px;
  font-weight: bold;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.user-name {
  max-width: 80px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.arrow {
  font-size: 12px;
  transition: transform 0.2s;
}

.arrow.open {
  transform: rotate(180deg);
}

.dropdown-menu {
  display: none;
  position: absolute;
  top: calc(100% + 8px);
  right: 0;
  min-width: 140px;
  background: #161B22;
  border: 1px solid #30363D;
  border-radius: 8px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.4);
  overflow: hidden;
  z-index: 100;
}

.dropdown-menu.show {
  display: block;
}

.dropdown-item {
  display: block;
  width: 100%;
  padding: 12px 16px;
  text-align: left;
  border: none;
  background: none;
  font-size: 14px;
  color: #E6EDF3;
  cursor: pointer;
  transition: background 0.15s;
}

.dropdown-item:hover {
  background: #1C2333;
}

.dropdown-item.logout:hover {
  background: rgba(248, 81, 73, 0.15);
  color: #F85149;
}
</style>

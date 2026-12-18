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
    navList.value = res.code === 200 ? res.data || [] : [];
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
  <nav class="navbar" aria-label="主导航">
    <div class="nav-inner">
      <router-link to="/" class="brand">
        <span class="brand-lamp" aria-hidden="true"></span>
        <span class="brand-name">社区生活圈</span>
      </router-link>

      <div class="nav-links">
        <router-link
          v-for="item in navList"
          :key="item.id"
          :to="item.path"
          class="nav-item"
          :class="{ active: isActive(item.path) }"
          :aria-current="isActive(item.path) ? 'page' : undefined"
        >
          {{ item.name }}
        </router-link>
      </div>

      <div class="nav-actions">
        <router-link to="/publish" class="publish-btn">发布好物</router-link>
        <div class="user-dropdown">
          <button
            type="button"
            class="user-btn"
            aria-haspopup="menu"
            :aria-expanded="dropdownOpen"
            @click.stop="toggleDropdown"
          >
            <span class="user-avatar">
              {{ userStore.username?.charAt(0) || "U" }}
            </span>
            <span class="user-name">{{ userStore.username || "用户" }}</span>
            <span class="caret" :class="{ open: dropdownOpen }" aria-hidden="true"
              >▾</span
            >
          </button>
          <div class="dropdown-menu" :class="{ show: dropdownOpen }" role="menu">
            <button type="button" class="dropdown-item" role="menuitem" @click="goToUserCenter">
              个人中心
            </button>
            <button
              type="button"
              class="dropdown-item logout"
              role="menuitem"
              @click="logout"
            >
              退出登录
            </button>
          </div>
        </div>
      </div>
    </div>
  </nav>
</template>

<style scoped>
.navbar {
  position: sticky;
  top: 0;
  z-index: 100;
  background: rgba(14, 20, 32, 0.88);
  backdrop-filter: blur(12px);
  border-bottom: 1px solid var(--line);
}

.nav-inner {
  max-width: 1180px;
  height: var(--nav-h);
  margin: 0 auto;
  padding: 0 32px;
  display: flex;
  align-items: center;
  gap: 28px;
}

.brand {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  flex-shrink: 0;
}

.brand-lamp {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: var(--orange);
  box-shadow: 0 0 0 3px var(--orange-soft), 0 0 14px rgba(242, 153, 74, 0.75);
}

.brand-name {
  font-family: var(--font-display);
  font-size: 20px;
  font-weight: 700;
  letter-spacing: 0.08em;
  color: var(--text);
}

.nav-links {
  display: flex;
  align-items: center;
  gap: 4px;
  flex: 1;
  min-width: 0;
}

.nav-item {
  position: relative;
  padding: 8px 14px;
  border-radius: 8px;
  color: var(--muted);
  font-size: 14px;
  white-space: nowrap;
  transition: color 0.15s ease, background-color 0.15s ease;
}

.nav-item:hover {
  color: var(--text);
  background: rgba(255, 255, 255, 0.05);
}

.nav-item.active {
  color: var(--orange-bright);
  font-weight: 600;
}

.nav-item.active::after {
  content: "";
  position: absolute;
  left: 14px;
  right: 14px;
  bottom: 2px;
  height: 2px;
  border-radius: 2px;
  background: var(--orange);
}

.nav-actions {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-shrink: 0;
  margin-left: auto;
}

.publish-btn {
  padding: 8px 16px;
  border-radius: 10px;
  background: var(--orange);
  color: var(--orange-ink);
  font-size: 14px;
  font-weight: 600;
  transition: background-color 0.15s ease;
}

.publish-btn:hover {
  background: var(--orange-bright);
}

.user-dropdown {
  position: relative;
}

.user-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 4px 10px 4px 4px;
  background: rgba(255, 255, 255, 0.04);
  border: 1px solid var(--line);
  border-radius: 999px;
  color: var(--text);
  font-size: 14px;
  transition: border-color 0.15s ease;
}

.user-btn:hover {
  border-color: var(--line-strong);
}

.user-avatar {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background: var(--orange-soft);
  border: 1px solid rgba(242, 153, 74, 0.45);
  color: var(--orange-bright);
  font-size: 13px;
  font-weight: 700;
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

.caret {
  font-size: 11px;
  color: var(--muted);
  transition: transform 0.15s ease;
}

.caret.open {
  transform: rotate(180deg);
}

.dropdown-menu {
  display: none;
  position: absolute;
  top: calc(100% + 10px);
  right: 0;
  min-width: 150px;
  padding: 6px;
  background: var(--surface);
  border: 1px solid var(--line-strong);
  border-radius: var(--radius-md);
  box-shadow: var(--shadow);
  z-index: 120;
}

.dropdown-menu.show {
  display: block;
}

.dropdown-item {
  display: block;
  width: 100%;
  padding: 10px 12px;
  text-align: left;
  background: none;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  color: var(--text);
  transition: background-color 0.15s ease, color 0.15s ease;
}

.dropdown-item:hover {
  background: var(--surface-2);
}

.dropdown-item.logout:hover {
  background: var(--red-soft);
  color: var(--red);
}

@media (max-width: 860px) {
  .nav-inner {
    height: auto;
    flex-wrap: wrap;
    gap: 8px 12px;
    padding: 10px 18px 0;
  }

  .brand {
    order: 1;
  }

  .nav-actions {
    order: 2;
  }

  .nav-links {
    order: 3;
    flex: 0 0 100%;
    overflow-x: auto;
    padding: 2px 0 10px;
    scrollbar-width: none;
  }

  .nav-links::-webkit-scrollbar {
    display: none;
  }

  .nav-item {
    padding: 6px 12px;
  }

  .user-name {
    display: none;
  }

  .publish-btn {
    padding: 7px 13px;
  }
}
</style>

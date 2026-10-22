import { defineStore } from "pinia";
import { ref } from "vue";
import { getUserInfo } from "@/untils/UserRequest";

export const useUserStore = defineStore("user", () => {
  const token = ref(localStorage.getItem("token") || "");
  const username = ref(localStorage.getItem("username") || "");
  const userInfo = ref(null);

  const setToken = (newToken) => {
    token.value = newToken;
    localStorage.setItem("token", newToken);
  };

  const setUsername = (name) => {
    username.value = name;
    localStorage.setItem("username", name);
  };

  const fetchUserInfo = async () => {
    try {
      const res = await getUserInfo();
      if (res.code === 200) {
        userInfo.value = res.data;
        username.value = res.data.username;
        localStorage.setItem("username", res.data.username);
      }
    } catch (err) {
      console.error("获取用户信息失败:", err);
    }
  };

  const logout = () => {
    token.value = "";
    username.value = "";
    userInfo.value = null;
    localStorage.removeItem("token");
    localStorage.removeItem("username");
    localStorage.removeItem("role");
  };

  return {
    token,
    username,
    userInfo,
    setToken,
    setUsername,
    fetchUserInfo,
    logout,
  };
});

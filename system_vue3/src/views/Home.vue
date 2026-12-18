<script setup>
import NavBar from "@/components/NavBar.vue";

defineOptions({ name: "HomeView" });
</script>

<template>
  <div class="home-layout">
    <NavBar />
    <main class="main-content">
      <router-view />
    </main>
  </div>
</template>

<style scoped>
.home-layout {
  min-height: 100vh;
  background: var(--bg);
}

.main-content {
  padding: 0;
}
</style>

<script setup>
import NavBar from "@/components/NavBar.vue";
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
  background: #0D1117;
}

.main-content {
  padding: 0;
}
</style>

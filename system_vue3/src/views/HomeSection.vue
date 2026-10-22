<script setup>
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'

const slides = [
  { title: '生活集市', desc: '淘选社区生活好物' },
  { title: '正义法庭', desc: '公平裁决社区纠纷' },
  { title: '社交圈', desc: '分享校园生活点滴' },
  { title: '社区生活圈', desc: '欢迎加入我们的大家庭' },
]

const current = ref(0)
const direction = ref(1)
let timer = null

const next = () => {
  direction.value = 1
  current.value = (current.value + 1) % slides.length
}

const prev = () => {
  direction.value = -1
  current.value = (current.value - 1 + slides.length) % slides.length
}

const transitionName = computed(() => direction.value === 1 ? 'slide-left' : 'slide-right')

onMounted(() => {
  timer = setInterval(next, 3500)
})

onBeforeUnmount(() => {
  clearInterval(timer)
})
</script>

<template>
  <section class="page-container">
    <div class="content-layout">
      <div class="carousel-area">
        <h1>社区生活圈</h1>

        <div class="carousel-wrapper" @mouseenter="clearInterval(timer)" @mouseleave="timer = setInterval(next, 3500)">
          <div class="carousel-circle">
            <button class="arrow arrow-left" @click="prev">&lt;</button>

            <Transition :name="transitionName" mode="out-in">
              <div class="slide-content" :key="current">
                <h2>{{ slides[current].title }}</h2>
                <p>{{ slides[current].desc }}</p>
              </div>
            </Transition>

            <button class="arrow arrow-right" @click="next">&gt;</button>
          </div>
        </div>
      </div>

      <div class="spacer"></div>
    </div>
  </section>
</template>

<style scoped>
.page-container {
  padding: 0;
  background-image: url('/homeback.png');
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
  min-height: 100vh;
  overflow: hidden;
}

.content-layout {
  display: flex;
  min-height: 100vh;
}

.carousel-area {
  flex: 0 0 50%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px;
}

.carousel-area h1 {
  color: #fff;
  font-size: 2rem;
  margin-bottom: 40px;
  text-shadow: 0 2px 12px rgba(0, 0, 0, 0.5);
  letter-spacing: 4px;
}

.spacer {
  flex: 0 0 50%;
}

.carousel-wrapper {
  display: flex;
  align-items: center;
}

.arrow {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  z-index: 2;
  background: none;
  border: none;
  outline: none;
  color: rgba(255, 255, 255, 0.7);
  width: 36px;
  height: 36px;
  font-size: 1.5rem;
  font-weight: 300;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
  padding: 0;
  line-height: 1;
}

.arrow-left {
  left: 6px;
}

.arrow-right {
  right: 6px;
}

.arrow:hover {
  color: #fff;
  transform: translateY(-50%) scale(1.2);
}

.arrow:focus-visible {
  outline: none;
}

.carousel-circle {
  width: 260px;
  height: 260px;
  border-radius: 50%;
  background: radial-gradient(
    circle at center,
    rgba(0, 0, 0, 0.88) 0%,
    rgba(0, 0, 0, 0.75) 45%,
    rgba(0, 0, 0, 0.4) 70%,
    rgba(0, 0, 0, 0.08) 95%,
    rgba(0, 0, 0, 0) 100%
  );
  box-shadow:
    0 0 30px 15px rgba(0, 0, 0, 0.35),
    0 0 60px 35px rgba(0, 0, 0, 0.15),
    0 0 100px 60px rgba(0, 0, 0, 0.06);
  display: flex;
  align-items: center;
  justify-content: center;
  text-align: center;
  position: relative;
  overflow: hidden;
  flex-shrink: 0;
}

.slide-content {
  position: relative;
  z-index: 1;
  padding: 30px;
  color: #fff;
  user-select: none;
}

.slide-content h2 {
  font-size: 1.5rem;
  margin-bottom: 12px;
  letter-spacing: 3px;
}

.slide-content p {
  font-size: 0.9rem;
  opacity: 0.75;
  line-height: 1.6;
}

.slide-left-enter-active,
.slide-right-enter-active {
  transition: all 0.45s ease-out;
}

.slide-left-leave-active,
.slide-right-leave-active {
  transition: all 0.35s ease-in;
}

.slide-left-enter-from {
  opacity: 0;
  transform: translateX(40px);
}

.slide-left-leave-to {
  opacity: 0;
  transform: translateX(-40px);
}

.slide-right-enter-from {
  opacity: 0;
  transform: translateX(-40px);
}

.slide-right-leave-to {
  opacity: 0;
  transform: translateX(40px);
}
</style>

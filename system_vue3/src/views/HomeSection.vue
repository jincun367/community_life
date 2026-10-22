<script setup>
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'

const AUTO_PLAY_MS = 3500

const slides = [
  { title: '生活集市', desc: '淘选社区生活好物', route: '/market', cta: '进入市场' },
  { title: '正义法庭', desc: '公平裁决社区纠纷', route: '/court', cta: '进入法庭' },
  { title: '社交圈', desc: '分享校园生活点滴', route: '/social', cta: '进入社交圈' },
  { title: '加入我们', desc: '欢迎加入我们的大家庭', route: '/join', cta: '了解更多' },
]

const current = ref(0)
const direction = ref(1)
const autoPlayEnabled = ref(true)
let timer = null

const activeSlide = computed(() => slides[current.value])
const transitionName = computed(() => (direction.value === 1 ? 'slide-left' : 'slide-right'))

const next = () => {
  direction.value = 1
  current.value = (current.value + 1) % slides.length
}

const prev = () => {
  direction.value = -1
  current.value = (current.value - 1 + slides.length) % slides.length
}

const goToSlide = (index) => {
  if (index === current.value) return
  direction.value = index > current.value ? 1 : -1
  current.value = index
  startAutoPlay()
}

const stopAutoPlay = () => {
  if (timer) {
    clearInterval(timer)
    timer = null
  }
}

const startAutoPlay = () => {
  stopAutoPlay()
  if (autoPlayEnabled.value) {
    timer = setInterval(next, AUTO_PLAY_MS)
  }
}

const onKeydown = (e) => {
  if (e.key === 'ArrowLeft') {
    e.preventDefault()
    prev()
    startAutoPlay()
  } else if (e.key === 'ArrowRight') {
    e.preventDefault()
    next()
    startAutoPlay()
  }
}

let motionQuery = null
const onMotionPreferenceChange = () => {
  autoPlayEnabled.value = !motionQuery.matches
  startAutoPlay()
}

onMounted(() => {
  motionQuery = window.matchMedia('(prefers-reduced-motion: reduce)')
  autoPlayEnabled.value = !motionQuery.matches
  motionQuery.addEventListener('change', onMotionPreferenceChange)
  startAutoPlay()
})

onBeforeUnmount(() => {
  stopAutoPlay()
  motionQuery?.removeEventListener('change', onMotionPreferenceChange)
})
</script>

<template>
  <section class="page-container">
    <div class="content-layout">
      <div class="carousel-area">
        <p class="brand-tagline">社区生活圈</p>

        <div
          class="carousel-block"
          @mouseenter="stopAutoPlay"
          @mouseleave="startAutoPlay"
        >
          <div
            class="carousel-wrapper"
            tabindex="0"
            role="region"
            aria-roledescription="carousel"
            aria-label="平台功能介绍"
            @keydown="onKeydown"
          >
            <div class="carousel-circle">
              <button
                type="button"
                class="arrow arrow-left"
                aria-label="上一页"
                @click="prev(); startAutoPlay()"
              >
                <svg viewBox="0 0 24 24" width="20" height="20" aria-hidden="true">
                  <path fill="currentColor" d="M15.41 7.41 14 6l-6 6 6 6 1.41-1.41L10.83 12z" />
                </svg>
              </button>

              <Transition :name="transitionName" mode="out-in">
                <div class="slide-content" :key="current">
                  <h2>{{ activeSlide.title }}</h2>
                  <p>{{ activeSlide.desc }}</p>
                </div>
              </Transition>

              <button
                type="button"
                class="arrow arrow-right"
                aria-label="下一页"
                @click="next(); startAutoPlay()"
              >
                <svg viewBox="0 0 24 24" width="20" height="20" aria-hidden="true">
                  <path fill="currentColor" d="m10 6-1.41 1.41L13.17 12l-4.58 4.59L10 18l6-6z" />
                </svg>
              </button>
            </div>
          </div>

          <div class="dots" role="tablist" aria-label="轮播页码">
            <button
              v-for="(slide, index) in slides"
              :key="slide.title"
              type="button"
              role="tab"
              class="dot"
              :class="{ active: index === current }"
              :aria-selected="index === current"
              :aria-label="`${slide.title}，第 ${index + 1} 页`"
              @click="goToSlide(index)"
            />
          </div>

          <RouterLink :to="activeSlide.route" class="slide-cta">
            {{ activeSlide.cta }}
            <span class="cta-arrow" aria-hidden="true">→</span>
          </RouterLink>
        </div>
      </div>

      <div class="spacer" aria-hidden="true"></div>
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

.brand-tagline {
  color: #fff;
  font-size: 2rem;
  font-weight: 600;
  margin: 0 0 36px;
  text-shadow: 0 2px 16px rgba(0, 0, 0, 0.55);
  letter-spacing: 4px;
}

.spacer {
  flex: 0 0 50%;
}

.carousel-block {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 20px;
}

.carousel-wrapper {
  display: flex;
  align-items: center;
  outline: none;
}

.carousel-wrapper:focus-visible {
  outline: 2px solid rgba(255, 255, 255, 0.2);
  outline-offset: 12px;
  border-radius: 50%;
}

.arrow {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  z-index: 2;
  background: rgba(0, 0, 0, 0.12);
  border: none;
  border-radius: 50%;
  outline: none;
  color: rgba(255, 255, 255, 0.82);
  width: 40px;
  height: 40px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: background 0.25s ease, color 0.25s ease, transform 0.25s ease;
  padding: 0;
}

.arrow-left {
  left: 4px;
}

.arrow-right {
  right: 4px;
}

.arrow:hover {
  color: #fff;
  background: rgba(0, 0, 0, 0.22);
  transform: translateY(-50%) scale(1.05);
}

.arrow:focus-visible {
  background: rgba(0, 0, 0, 0.28);
  color: #fff;
}

.carousel-circle {
  width: 260px;
  height: 260px;
  display: flex;
  align-items: center;
  justify-content: center;
  text-align: center;
  position: relative;
  overflow: visible;
  flex-shrink: 0;
}

/* 大半径 + 柔化边缘，避免径向渐变在圆周上出现可见环线 */
.carousel-circle::before {
  content: '';
  position: absolute;
  left: 50%;
  top: 50%;
  width: 300px;
  height: 300px;
  transform: translate(-50%, -50%);
  border-radius: 50%;
  z-index: 0;
  pointer-events: none;
  background: radial-gradient(
    circle at center,
    rgba(0, 0, 0, 0.88) 0%,
    rgba(0, 0, 0, 0.82) 32%,
    rgba(0, 0, 0, 0.68) 48%,
    rgba(0, 0, 0, 0.45) 62%,
    rgba(0, 0, 0, 0.22) 76%,
    rgba(0, 0, 0, 0.08) 88%,
    rgba(0, 0, 0, 0) 100%
  );
  filter: blur(10px);
}

.slide-content {
  position: relative;
  z-index: 1;
  padding: 28px 36px;
  color: #fff;
  user-select: none;
  max-width: 200px;
}

.slide-content h2 {
  font-size: 1.45rem;
  margin: 0 0 10px;
  letter-spacing: 2px;
  text-shadow: 0 1px 8px rgba(0, 0, 0, 0.4);
}

.slide-content p {
  font-size: 0.92rem;
  margin: 0;
  color: rgba(255, 255, 255, 0.92);
  line-height: 1.65;
  text-shadow: 0 1px 6px rgba(0, 0, 0, 0.35);
}

.dots {
  display: flex;
  gap: 10px;
  align-items: center;
}

.dot {
  width: 8px;
  height: 8px;
  padding: 0;
  border: none;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.35);
  cursor: pointer;
  transition: width 0.25s ease, background 0.25s ease;
}

.dot:hover {
  background: rgba(255, 255, 255, 0.55);
}

.dot.active {
  width: 22px;
  background: rgba(255, 255, 255, 0.95);
}

.dot:focus-visible {
  outline: 2px solid rgba(255, 255, 255, 0.75);
  outline-offset: 3px;
}

.slide-cta {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 10px 22px;
  font-size: 0.9rem;
  color: #fff;
  text-decoration: none;
  border-radius: 999px;
  border: 1px solid rgba(255, 255, 255, 0.25);
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(6px);
  transition: background 0.25s ease, border-color 0.25s ease, transform 0.2s ease;
}

.slide-cta:hover {
  background: rgba(255, 255, 255, 0.18);
  border-color: rgba(255, 255, 255, 0.4);
  transform: translateY(-1px);
}

.cta-arrow {
  opacity: 0.85;
  transition: transform 0.2s ease;
}

.slide-cta:hover .cta-arrow {
  transform: translateX(3px);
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
  transform: translateX(36px);
}

.slide-left-leave-to {
  opacity: 0;
  transform: translateX(-36px);
}

.slide-right-enter-from {
  opacity: 0;
  transform: translateX(-36px);
}

.slide-right-leave-to {
  opacity: 0;
  transform: translateX(36px);
}

@media (prefers-reduced-motion: reduce) {
  .slide-left-enter-active,
  .slide-right-enter-active,
  .slide-left-leave-active,
  .slide-right-leave-active {
    transition-duration: 0.01ms;
  }

  .slide-cta:hover {
    transform: none;
  }
}
</style>

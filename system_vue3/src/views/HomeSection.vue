<script setup>
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'

const AUTO_PLAY_MS = 3500

const slides = [
  { title: '生活集市', desc: '淘选社区生活好物', route: '/market', cta: '进入集市' },
  { title: '正义法庭', desc: '公开投票，裁决社区纠纷', route: '/court', cta: '进入法庭' },
  { title: '社交圈', desc: '分享校园生活点滴', route: '/social', cta: '进入社交圈' },
  { title: '加入我们', desc: '认识团队，留下你的建议', route: '/join', cta: '了解更多' },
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
  <section class="hero">
    <div class="hero-inner">
      <div class="hero-copy">
        <h1 class="hero-title">
          夜幕落下，<br />
          邻里<span class="hero-lamp">热闹</span>起来
        </h1>
        <p class="hero-lead">
          二手好物、社区夜话、公开裁决，都在这条不熄灯的街。
        </p>

        <div
          class="lightbox"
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
            <Transition :name="transitionName" mode="out-in">
              <div class="slide-content" :key="current">
                <h2>{{ activeSlide.title }}</h2>
                <p>{{ activeSlide.desc }}</p>
              </div>
            </Transition>
          </div>

          <div class="lightbox-controls">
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
            <div class="arrows">
              <button
                type="button"
                class="arrow"
                aria-label="上一页"
                @click="prev(); startAutoPlay()"
              >
                <svg viewBox="0 0 24 24" width="18" height="18" aria-hidden="true">
                  <path fill="currentColor" d="M15.41 7.41 14 6l-6 6 6 6 1.41-1.41L10.83 12z" />
                </svg>
              </button>
              <button
                type="button"
                class="arrow"
                aria-label="下一页"
                @click="next(); startAutoPlay()"
              >
                <svg viewBox="0 0 24 24" width="18" height="18" aria-hidden="true">
                  <path fill="currentColor" d="m10 6-1.41 1.41L13.17 12l-4.58 4.59L10 18l6-6z" />
                </svg>
              </button>
            </div>
          </div>

          <RouterLink :to="activeSlide.route" class="slide-cta">
            {{ activeSlide.cta }}
            <span class="cta-arrow" aria-hidden="true">→</span>
          </RouterLink>
        </div>
      </div>

      <div class="hero-photo" aria-hidden="true">
        <img src="/homeback.png" alt="" />
        <div class="hero-photo-shade"></div>
        <p class="hero-photo-note">今晚的社区，不打烊</p>
      </div>
    </div>
  </section>
</template>

<style scoped>
.hero {
  padding: 32px 32px 48px;
}

.hero-inner {
  max-width: 1180px;
  min-height: calc(100vh - var(--nav-h) - 80px);
  margin: 0 auto;
  display: grid;
  grid-template-columns: minmax(0, 1.08fr) minmax(0, 0.92fr);
  gap: 40px;
  align-items: center;
}

.hero-copy {
  animation: hero-rise 0.6s cubic-bezier(0.2, 0.7, 0.2, 1) both;
}

@keyframes hero-rise {
  from {
    opacity: 0;
    transform: translateY(18px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.hero-title {
  font-family: var(--font-display);
  font-size: clamp(38px, 5.6vw, 64px);
  font-weight: 700;
  line-height: 1.18;
  letter-spacing: 0.03em;
  color: var(--text);
}

.hero-lamp {
  color: var(--orange-bright);
  text-shadow: 0 0 28px rgba(242, 153, 74, 0.45);
}

.hero-lead {
  margin-top: 18px;
  max-width: 34em;
  color: var(--muted);
  font-size: 16px;
  line-height: 1.8;
}

/* 灯箱轮播 —— 全站在此集中使用暖光 */
.lightbox {
  position: relative;
  margin-top: 36px;
  padding: 28px 28px 24px;
  background: var(--surface);
  border: 1px solid var(--line-strong);
  border-radius: var(--radius-lg);
  overflow: hidden;
}

.lightbox::before {
  content: '';
  position: absolute;
  top: -1px;
  left: 28px;
  right: 28px;
  height: 2px;
  background: linear-gradient(90deg, transparent, var(--orange), transparent);
}

.lightbox::after {
  content: '';
  position: absolute;
  top: -80px;
  right: -60px;
  width: 240px;
  height: 240px;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(242, 153, 74, 0.2), transparent 68%);
  pointer-events: none;
}

.carousel-wrapper {
  position: relative;
  z-index: 1;
  min-height: 132px;
  display: flex;
  align-items: center;
}

.carousel-wrapper:focus-visible {
  outline: 2px solid var(--orange-bright);
  outline-offset: 8px;
  border-radius: 8px;
}

.slide-content h2 {
  font-family: var(--font-display);
  font-size: clamp(26px, 3vw, 34px);
  font-weight: 700;
  letter-spacing: 0.06em;
  color: var(--text);
}

.slide-content p {
  margin-top: 8px;
  color: var(--muted);
  font-size: 15px;
}

.lightbox-controls {
  position: relative;
  z-index: 1;
  margin-top: 22px;
  padding-top: 18px;
  border-top: 1px solid var(--line);
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.dots {
  display: flex;
  align-items: center;
  gap: 8px;
}

.dot {
  width: 8px;
  height: 8px;
  padding: 0;
  border: none;
  border-radius: 999px;
  background: var(--line-strong);
  transition: width 0.2s ease, background-color 0.2s ease;
}

.dot:hover {
  background: var(--muted);
}

.dot.active {
  width: 24px;
  background: var(--orange);
}

.arrows {
  display: flex;
  gap: 8px;
}

.arrow {
  width: 36px;
  height: 36px;
  padding: 0;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  background: transparent;
  border: 1px solid var(--line-strong);
  border-radius: 50%;
  color: var(--muted);
  transition: color 0.15s ease, border-color 0.15s ease;
}

.arrow:hover {
  color: var(--orange-bright);
  border-color: var(--orange);
}

.slide-cta {
  position: relative;
  z-index: 1;
  margin-top: 20px;
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  background: var(--orange);
  color: var(--orange-ink);
  border-radius: 10px;
  font-size: 14px;
  font-weight: 600;
  transition: background-color 0.15s ease;
}

.slide-cta:hover {
  background: var(--orange-bright);
}

.cta-arrow {
  transition: transform 0.2s ease;
}

.slide-cta:hover .cta-arrow {
  transform: translateX(3px);
}

/* 右侧夜景 */
.hero-photo {
  position: relative;
  align-self: stretch;
  min-height: 480px;
  max-height: 620px;
  border-radius: 24px;
  overflow: hidden;
  border: 1px solid var(--line);
}

.hero-photo img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  object-position: 68% center;
}

.hero-photo-shade {
  position: absolute;
  inset: 0;
  background: linear-gradient(
    180deg,
    rgba(14, 20, 32, 0.05) 0%,
    rgba(14, 20, 32, 0.15) 55%,
    rgba(14, 20, 32, 0.85) 100%
  );
}

.hero-photo-note {
  position: absolute;
  left: 24px;
  bottom: 22px;
  font-family: var(--font-display);
  font-size: 17px;
  letter-spacing: 0.12em;
  color: var(--text);
}

.slide-left-enter-active,
.slide-right-enter-active {
  transition: opacity 0.32s ease-out, transform 0.32s ease-out;
}

.slide-left-leave-active,
.slide-right-leave-active {
  transition: opacity 0.24s ease-in, transform 0.24s ease-in;
}

.slide-left-enter-from {
  opacity: 0;
  transform: translateX(28px);
}

.slide-left-leave-to {
  opacity: 0;
  transform: translateX(-28px);
}

.slide-right-enter-from {
  opacity: 0;
  transform: translateX(-28px);
}

.slide-right-leave-to {
  opacity: 0;
  transform: translateX(28px);
}

@media (max-width: 900px) {
  .hero {
    padding: 20px 18px 36px;
  }

  .hero-inner {
    grid-template-columns: 1fr;
    gap: 28px;
    min-height: 0;
  }

  .hero-photo {
    min-height: 220px;
    max-height: 260px;
  }

  .lightbox {
    padding: 22px 20px 20px;
  }
}
</style>

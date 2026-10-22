import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      component: () => import('@/views/Home.vue'),
      meta: { requiresAuth: true },
      children: [
        {
          path: '',
          name: 'home',
          component: () => import('@/views/HomeSection.vue')
        },
        {
          path: 'market',
          name: 'market',
          component: () => import('@/views/MarketSection.vue')
        },
        {
          path: 'court',
          name: 'court',
          component: () => import('@/views/CourtSection.vue')
        },
        {
          path: 'social',
          name: 'social',
          component: () => import('@/views/SocialSection.vue')
        },
        {
          path: 'join',
          name: 'join',
          component: () => import('@/views/JoinSection.vue')
        },
        {
          path: 'publish',
          name: 'publish',
          component: () => import('@/views/PublishSection.vue')
        },
        {
          path: 'user-center',
          name: 'user-center',
          component: () => import('@/views/UserCenter.vue')
        }
      ]
    },
    {
      path: '/login',
      name: 'login',
      component: () => import('@/views/LoginDemo.vue')
    }
  ],
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token');

  if (to.meta.requiresAuth && !token) {
    next('/login');
  } else if (to.path === '/login' && token) {
    next('/');
  } else {
    next();
  }
});

export default router

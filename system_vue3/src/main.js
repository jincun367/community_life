import { createApp } from 'vue'
import { createPinia } from 'pinia'

import App from './App.vue'
import router from './router'
import lazyLoad from './directives/lazyLoad'
import './assets/main.css'

const app = createApp(App)

app.use(createPinia())
app.use(router)
app.directive('lazy', lazyLoad)

app.mount('#app')

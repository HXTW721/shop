import Vue from 'vue'
import App from './App.vue'
import router from './router'
import store from './store'
import './assets/public.css'
import ElementUI from 'element-ui'
import 'element-ui/lib/theme-chalk/index.css'

Vue.config.productionTip = false
Vue.use(ElementUI)

// 添加移动端检测
Vue.prototype.$isMobile = () => window.innerWidth <= 768
Vue.prototype.$isSmallMobile = () => window.innerWidth <= 576

// 自动为body添加移动端标识类
const checkMobile = () => {
  if (Vue.prototype.$isMobile()) {
    document.body.classList.add('is-mobile')
    if (Vue.prototype.$isSmallMobile()) {
      document.body.classList.add('is-small-mobile')
    } else {
      document.body.classList.remove('is-small-mobile')
    }
  } else {
    document.body.classList.remove('is-mobile', 'is-small-mobile')
  }
}

// 初始检测
checkMobile()

// 窗口大小改变时重新检测
window.addEventListener('resize', checkMobile)

new Vue({
    router,
    store,
    render: (h) => h(App),
}).$mount('#app')

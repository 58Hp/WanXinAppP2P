import {createApp} from 'vue'

import 'normalize.css/normalize.css' // A modern alternative to CSS resets
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'
import '@/styles/index.scss' // global css
import App from './App.vue'
import store from './store'
import router from './router'

import '@/icons' // icon
import SvgIcon from '@/components/SvgIcon'
import '@/permission' // permission control
/**
 * If you don't want to use mock-server
 * you want to use MockJs for mock api
 * you can execute: mockXHR()
 *
 * Currently MockJs will be used in the production environment,
 * please remove it before going online! ! !
 */
import {mockXHR} from '../mock'

if (process.env.NODE_ENV === 'production') {
  mockXHR()
}

const app = createApp(App)

app.use(ElementPlus, { locale: zhCn })
app.use(store)
app.use(router)
app.component('svg-icon', SvgIcon)

app.mount('#app')

import Vue from 'vue'
import VueRouter from 'vue-router'

Vue.use(VueRouter)

const routes = [
    {
        path: '/login',
        name: '登录',
        component: () => import('../views/Login.vue'),
    },
    {
        path: '/',
        name: '主页',
        component: () => import('../views/Index.vue'),
        children: [
            {
                path: 'tchViews/stu',
                name: '学生管理',
                component: () => import('../views/tch/StuManage.vue'),
            },
            {
                path: 'tchViews/cur',
                name: '视频管理',
                component: () => import('../views/tch/CurManage.vue'),
            },
            {
                path: 'tchViews/his',
                name: '所有历史成绩',
                component: () => import('../views/tch/Historical.vue'),
            },
            {
                path: 'tchViews/report',
                name: '报告中心',
                component: () => import('../views/tch/Report.vue'),
            },
            {
                path: 'stuViews/cur',
                name: '视频列表',
                component: () => import('../views/stu/CurList.vue'),
            },
            {
                path: 'stuViews/his',
                name: '学生历史成绩',
                component: () => import('../views/stu/Historical.vue'),
            },
            {
                path: 'stuViews/report',
                name: '学生报告',
                component: () => import('../views/stu/Report.vue'),
            },
            {
                path: 'stuViews/aiassistant',
                name: 'AI体育助手',
                component: () => import('../views/stu/AIAssistant.vue'),
            },
            {
                path: 'stuViews/message',
                name: '留言板',
                component: () => import('../views/stu/Message.vue'),
            },
            {
                path: 'tchViews/message',
                name: '留言管理',
                component: () => import('../views/tch/Message.vue'),
            },
        ],
    },
    {
        path: '*',
        redirect: '/login',
    },
]

const router = new VueRouter({
    mode: 'history',
    base: process.env.BASE_URL,
    routes,
})

// 导航守卫限制路由跳转
router.beforeEach((to, from, next) => {
    let token = sessionStorage.getItem('token')
    if (token || to.path === '/login') next()
    else next('/login')
})

export default router

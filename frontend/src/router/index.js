import { createRouter, createWebHistory } from 'vue-router'

const routes = [
    // 独立页（不套 Layout，无导航）
    { path: '/login', component: () => import('../views/Login.vue') },
    { path: '/register', component: () => import('../views/Register.vue') },
    // 业务页统一套 MainLayout（根路由只有一个，避免重复 path 冲突）
    {
        path: '/',
        component: () => import('../layouts/MainLayout.vue'),
        children: [
            // 默认子路由：访问 / 时跳到发布页（守卫会拦截未登录）
            { path: '', redirect: '/publish' },
            { path: 'publish', component: () => import('../views/Publish.vue') },
            { path: 'grab', component: () => import('../views/Grab.vue') },
            { path: 'flow', component: () => import('../views/Flow.vue') },
            { path: 'query', component: () => import('../views/Query.vue') },
            { path: 'admin/appeal', component: () => import('../views/AdminAppeal.vue') },
            { path: 'stats', component: () => import('../views/Stats.vue') },
            { path: 'wallet', component: () => import('../views/Wallet.vue') }
        ]
    }
]

const router = createRouter({ history: createWebHistory(), routes })

router.beforeEach((to, from, next) => {
    // 登录/注册页直接放行
    if (to.path === '/login' || to.path === '/register') {
        return next()
    }
    const user = localStorage.getItem('user')
    if (!user) return next('/login')
    next()
})

export default router

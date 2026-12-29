import { createRouter, createWebHistory } from 'vue-router'

const routes = [
    { path: '/', redirect: '/login' },
    { path: '/login', component: () => import('../views/Login.vue') },
    { path: '/publish', component: () => import('../views/Publish.vue') },
    { path: '/grab', component: () => import('../views/Grab.vue') },
    { path: '/flow', component: () => import('../views/Flow.vue') },
    { path: '/query', component: () => import('../views/Query.vue') },
    { path: '/admin/appeal', component: () => import('../views/AdminAppeal.vue') },
    { path: '/stats', component: () => import('../views/Stats.vue') },
    { path: '/wallet', component: () => import('../views/Wallet.vue') }
]

const router = createRouter({ history: createWebHistory(), routes })

router.beforeEach((to, from, next) => {
    if (to.path === '/login') return next()
    const user = localStorage.getItem('user')
    if (!user) return next('/login')
    next()
})

export default router
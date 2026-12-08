import { createRouter, createWebHashHistory } from 'vue-router'
import { getToken } from './auth'
const EmptyView = { template: '<span />' }
export const router = createRouter({ history: createWebHashHistory(), routes: [
 { path: '/', redirect: '/overview' },
 ...['login','overview','users','roles','menus'].map(name => ({ path: '/' + name, component: EmptyView })),
 { path: '/:pathMatch(.*)*', redirect: '/overview' },
] })
router.beforeEach(to => {
 const token = getToken()
 if (to.path !== '/login' && !token) return '/login'
 if (to.path === '/login' && token) return '/overview'
})

import { defineRouter } from '#q-app/wrappers'
import { createRouter, createMemoryHistory, createWebHistory, createWebHashHistory } from 'vue-router'
import routes from './routes'
import { useAuthStore } from 'stores/auth'

export default defineRouter(function () {
  const createHistory = process.env.SERVER
    ? createMemoryHistory
    : (process.env.VUE_ROUTER_MODE === 'history' ? createWebHistory : createWebHashHistory)

  const Router = createRouter({
    scrollBehavior: () => ({ left: 0, top: 0 }),
    routes,
    history: createHistory(process.env.VUE_ROUTER_BASE)
  })

  // Guard global: exige autenticacao e checa perfil admin
  Router.beforeEach((to) => {
    const auth = useAuthStore()
    const isPublic = to.meta.public === true

    if (!isPublic && !auth.isAuthenticated) {
      return { path: '/login', query: { redirect: to.fullPath } }
    }
    if (isPublic && auth.isAuthenticated && to.path === '/login') {
      return { path: '/' }
    }
    if (to.meta.admin && !auth.isAdmin) {
      return { path: '/' }
    }
    return true
  })

  return Router
})

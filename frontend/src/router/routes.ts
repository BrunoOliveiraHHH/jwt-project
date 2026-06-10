import type { RouteRecordRaw } from 'vue-router'

declare module 'vue-router' {
  interface RouteMeta {
    public?: boolean
    admin?: boolean
  }
}

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    component: () => import('pages/LoginPage.vue'),
    meta: { public: true }
  },
  {
    path: '/',
    component: () => import('layouts/MainLayout.vue'),
    children: [
      { path: '', redirect: '/usuarios' },
      { path: 'usuarios', component: () => import('pages/UsuariosPage.vue') },
      { path: 'perfis', component: () => import('pages/PerfisPage.vue') },
      { path: 'importacao', component: () => import('pages/ImportPage.vue'), meta: { admin: true } }
    ]
  },
  {
    path: '/:catchAll(.*)*',
    component: () => import('pages/ErrorNotFound.vue')
  }
]

export default routes

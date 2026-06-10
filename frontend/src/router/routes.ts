/**
 * Tabela de rotas da aplicação.
 *
 * Define a rota pública `/login`, a rota raiz `/` envolvida pelo
 * {@link MainLayout} (com filhas para usuários, perfis e importação — esta
 * última restrita a administradores) e uma rota catch-all para a página 404.
 * Também aumenta a interface `RouteMeta` do vue-router com flags de controle
 * de acesso usadas pelo guard global.
 */
import type { RouteRecordRaw } from 'vue-router'

declare module 'vue-router' {
  /** Metadados de rota usados pelo guard de navegação. */
  interface RouteMeta {
    /** Quando `true`, a rota é acessível sem autenticação. */
    public?: boolean
    /** Quando `true`, a rota exige o papel de administrador. */
    admin?: boolean
  }
}

/** Definição das rotas da aplicação. */
const routes: RouteRecordRaw[] = [
  // Rota pública de login (não usa o MainLayout).
  {
    path: '/login',
    component: () => import('pages/LoginPage.vue'),
    meta: { public: true }
  },
  // Área autenticada: layout principal com as páginas de cadastro como filhas.
  {
    path: '/',
    component: () => import('layouts/MainLayout.vue'),
    children: [
      { path: '', redirect: '/usuarios' },
      { path: 'usuarios', component: () => import('pages/UsuariosPage.vue') },
      { path: 'perfis', component: () => import('pages/PerfisPage.vue') },
      // Importação de CSV: restrita a administradores via meta.admin.
      { path: 'importacao', component: () => import('pages/ImportPage.vue'), meta: { admin: true } }
    ]
  },
  // Catch-all: qualquer rota não mapeada cai na página 404.
  {
    path: '/:catchAll(.*)*',
    component: () => import('pages/ErrorNotFound.vue')
  }
]

export default routes

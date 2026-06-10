/**
 * Configuração do Vue Router da aplicação.
 *
 * Seleciona o modo de histórico (memória no SSR, history ou hash no cliente —
 * por padrão hash) e registra a tabela de rotas. Instala um guard global
 * `beforeEach` que aplica as regras de acesso: exige autenticação em rotas não
 * públicas, redireciona usuários já autenticados para fora do login e bloqueia
 * rotas administrativas para usuários sem o papel de admin.
 */
import { defineRouter } from '#q-app/wrappers'
import { createRouter, createMemoryHistory, createWebHistory, createWebHashHistory } from 'vue-router'
import routes from './routes'
import { useAuthStore } from 'stores/auth'

/** Cria e configura a instância do router (com guard de autenticação). */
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

    // Rota protegida sem usuário autenticado: redireciona ao login guardando o destino.
    if (!isPublic && !auth.isAuthenticated) {
      return { path: '/login', query: { redirect: to.fullPath } }
    }
    // Usuário já autenticado acessando o login: envia para a home.
    if (isPublic && auth.isAuthenticated && to.path === '/login') {
      return { path: '/' }
    }
    // Rota administrativa acessada por não-admin: bloqueia e volta para a home.
    if (to.meta.admin && !auth.isAdmin) {
      return { path: '/' }
    }
    // Caso contrário, permite a navegação.
    return true
  })

  return Router
})

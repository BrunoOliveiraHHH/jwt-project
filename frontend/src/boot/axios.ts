/**
 * Boot file do Quasar que configura os clientes HTTP (axios) da aplicação.
 *
 * Cria três instâncias de axios, uma para cada backend:
 * - {@link authApi} (porta 8081): autenticação (login, refresh, logout).
 * - {@link crudApi} (porta 8082): operações de CRUD de usuários e perfis.
 * - {@link integrationApi} (porta 8083): integrações, como importação de CSV.
 *
 * As instâncias protegidas (crudApi e integrationApi) recebem interceptors que:
 * 1. Adicionam o cabeçalho `Authorization: Bearer <accessToken>` em cada requisição.
 * 2. Ao receber HTTP 401, executam um refresh único (single-flight) via
 *    `/auth/refresh` e, em caso de sucesso, reexecutam a requisição original.
 *    Em caso de falha, limpam a sessão e redirecionam para `/login`.
 */
import { defineBoot } from '#q-app/wrappers'
import axios, { type AxiosInstance, type AxiosError, type InternalAxiosRequestConfig } from 'axios'
import type { Router } from 'vue-router'
import { useAuthStore } from 'stores/auth'
import type { TokenResponse } from 'src/types/models'
import { keycloak, keycloakRoles, keycloakUsername } from 'src/services/keycloak'

const AUTH_URL = process.env.AUTH_URL
const CRUD_URL = process.env.CRUD_URL
const INTEGRATION_URL = process.env.INTEGRATION_URL

// Instancias por backend
const authApi: AxiosInstance = axios.create({ baseURL: AUTH_URL })
const crudApi: AxiosInstance = axios.create({ baseURL: CRUD_URL })
const integrationApi: AxiosInstance = axios.create({ baseURL: INTEGRATION_URL })

// Instancias protegidas que recebem o Bearer e o refresh automatico
const protectedApis: AxiosInstance[] = [crudApi, integrationApi]

// requests com flag interna de retry
/** Config de requisição com flag interna que indica se já houve tentativa de retry após refresh. */
type RetriableConfig = InternalAxiosRequestConfig & { _retry?: boolean }

/** Promessa do refresh em andamento; garante uma única chamada concorrente (single-flight). */
let refreshing: Promise<boolean> | null = null

/**
 * Tenta renovar a sessão usando o refreshToken atual.
 *
 * Garante que apenas uma chamada de refresh ocorra por vez: chamadas
 * concorrentes reutilizam a mesma promessa em {@link refreshing}. Em caso de
 * sucesso, atualiza a sessão no store; em caso de falha, limpa a sessão.
 *
 * @returns `true` se o refresh teve sucesso, `false` caso contrário.
 */
async function tryRefresh (): Promise<boolean> {
  const auth = useAuthStore()

  // Login externo (Keycloak): delega a renovação ao adaptador keycloak-js.
  if (auth.authProvider === 'keycloak') {
    if (!refreshing) {
      refreshing = keycloak.updateToken(30)
        .then(() => {
          if (!keycloak.token) {
            auth.clear()
            return false
          }
          auth.setSession({
            accessToken: keycloak.token,
            refreshToken: keycloak.refreshToken ?? null,
            login: keycloakUsername(),
            roles: keycloakRoles(),
            authProvider: 'keycloak'
          })
          return true
        })
        .catch(() => {
          auth.clear()
          return false
        })
        .finally(() => { refreshing = null })
    }
    return refreshing
  }

  // Login local (auth-service): usa o refresh token opaco via /auth/refresh.
  if (!auth.refreshToken) return false
  // garante uma unica chamada de refresh concorrente
  if (!refreshing) {
    refreshing = authApi.post<TokenResponse>('/auth/refresh', { refreshToken: auth.refreshToken })
      .then(({ data }) => {
        auth.setSession({
          accessToken: data.accessToken,
          refreshToken: data.refreshToken,
          login: data.login,
          roles: data.roles,
          authProvider: 'local'
        })
        return true
      })
      .catch(() => {
        auth.clear()
        return false
      })
      .finally(() => { refreshing = null })
  }
  return refreshing
}

/**
 * Instala os interceptors de requisição e resposta em uma instância protegida.
 *
 * - Request: injeta o cabeçalho Bearer com o accessToken atual, se houver.
 * - Response: em caso de 401 não reprocessado, aciona {@link tryRefresh}; se
 *   bem-sucedido, reexecuta a requisição original com o novo token; caso
 *   contrário, redireciona para `/login`.
 *
 * @param api Instância axios protegida a ser configurada.
 * @param router Router usado para redirecionar ao login quando o refresh falha.
 */
function setupInterceptors (api: AxiosInstance, router: Router): void {
  api.interceptors.request.use((config) => {
    const auth = useAuthStore()
    if (auth.accessToken) {
      config.headers.Authorization = `Bearer ${auth.accessToken}`
    }
    return config
  })

  api.interceptors.response.use(
    (res) => res,
    async (error: AxiosError) => {
      const original = error.config as RetriableConfig | undefined
      if (error.response?.status === 401 && original && !original._retry) {
        original._retry = true
        const ok = await tryRefresh()
        if (ok) {
          const auth = useAuthStore()
          original.headers.Authorization = `Bearer ${auth.accessToken}`
          return api(original)
        }
        void router.push('/login')
      }
      return Promise.reject(error)
    }
  )
}

/** Boot: configura os interceptors em todas as instâncias protegidas. */
export default defineBoot(({ router }) => {
  protectedApis.forEach((api) => setupInterceptors(api, router))
})

/**
 * Instâncias axios exportadas para uso na aplicação:
 * - `authApi`: backend de autenticação (8081).
 * - `crudApi`: backend de CRUD (8082), com Bearer e refresh automático.
 * - `integrationApi`: backend de integração (8083), com Bearer e refresh automático.
 */
export { authApi, crudApi, integrationApi }

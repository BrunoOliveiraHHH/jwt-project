import { defineBoot } from '#q-app/wrappers'
import axios, { type AxiosInstance, type AxiosError, type InternalAxiosRequestConfig } from 'axios'
import type { Router } from 'vue-router'
import { useAuthStore } from 'stores/auth'
import type { TokenResponse } from 'src/types/models'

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
type RetriableConfig = InternalAxiosRequestConfig & { _retry?: boolean }

let refreshing: Promise<boolean> | null = null

async function tryRefresh (): Promise<boolean> {
  const auth = useAuthStore()
  if (!auth.refreshToken) return false
  // garante uma unica chamada de refresh concorrente
  if (!refreshing) {
    refreshing = authApi.post<TokenResponse>('/auth/refresh', { refreshToken: auth.refreshToken })
      .then(({ data }) => {
        auth.setSession({
          accessToken: data.accessToken,
          refreshToken: data.refreshToken,
          login: data.login,
          roles: data.roles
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

export default defineBoot(({ router }) => {
  protectedApis.forEach((api) => setupInterceptors(api, router))
})

export { authApi, crudApi, integrationApi }

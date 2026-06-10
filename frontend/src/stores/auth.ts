import { defineStore } from 'pinia'
import type { Session } from 'src/types/models'

const STORAGE_KEY = 'jwt-auth'

function loadState (): Session | null {
  try {
    const raw = localStorage.getItem(STORAGE_KEY)
    return raw ? (JSON.parse(raw) as Session) : null
  } catch {
    return null
  }
}

function parseJwtExp (token: string): number {
  try {
    const payload = JSON.parse(atob(token.split('.')[1] ?? '')) as { exp?: number }
    return payload.exp ? payload.exp * 1000 : 0
  } catch {
    return 0
  }
}

export const useAuthStore = defineStore('auth', {
  state: (): Session => {
    const saved = loadState()
    return {
      accessToken: saved?.accessToken ?? null,
      refreshToken: saved?.refreshToken ?? null,
      login: saved?.login ?? null,
      roles: saved?.roles ?? []
    }
  },

  getters: {
    isAuthenticated: (state): boolean => {
      if (!state.accessToken) return false
      return parseJwtExp(state.accessToken) > Date.now()
    },
    isAdmin: (state): boolean => state.roles.includes('ADMIN')
  },

  actions: {
    setSession (session: Session): void {
      this.accessToken = session.accessToken
      this.refreshToken = session.refreshToken
      this.login = session.login
      this.roles = session.roles ?? []
      this.persist()
    },

    persist (): void {
      localStorage.setItem(STORAGE_KEY, JSON.stringify({
        accessToken: this.accessToken,
        refreshToken: this.refreshToken,
        login: this.login,
        roles: this.roles
      }))
    },

    clear (): void {
      this.accessToken = null
      this.refreshToken = null
      this.login = null
      this.roles = []
      localStorage.removeItem(STORAGE_KEY)
    }
  }
})

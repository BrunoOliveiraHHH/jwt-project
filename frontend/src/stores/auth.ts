/**
 * Store Pinia de autenticação.
 *
 * Mantém o estado da sessão (accessToken, refreshToken, login e roles),
 * persistindo-o no localStorage sob a chave `jwt-auth`. Expõe getters para
 * verificar se o usuário está autenticado (decodificando a expiração do JWT)
 * e se possui o papel de administrador, além de ações para definir, persistir
 * e limpar a sessão.
 */
import { defineStore } from 'pinia'
import type { Session } from 'src/types/models'

/** Chave usada para persistir a sessão no localStorage. */
const STORAGE_KEY = 'jwt-auth'

/**
 * Carrega a sessão previamente persistida no localStorage.
 *
 * @returns A sessão salva, ou `null` se não houver ou o JSON for inválido.
 */
function loadState (): Session | null {
  try {
    const raw = localStorage.getItem(STORAGE_KEY)
    return raw ? (JSON.parse(raw) as Session) : null
  } catch {
    return null
  }
}

/**
 * Decodifica o payload de um JWT e retorna o instante de expiração em ms.
 *
 * @param token Token JWT (formato header.payload.signature).
 * @returns Timestamp de expiração em milissegundos, ou 0 se não puder ser lido.
 */
function parseJwtExp (token: string): number {
  try {
    const payload = JSON.parse(atob(token.split('.')[1] ?? '')) as { exp?: number }
    return payload.exp ? payload.exp * 1000 : 0
  } catch {
    return 0
  }
}

/**
 * Store de autenticação da aplicação.
 *
 * Estado: dados da sessão atual ({@link Session}), inicializados a partir do
 * localStorage. Getters: `isAuthenticated` e `isAdmin`. Ações: `setSession`,
 * `persist` e `clear`.
 */
export const useAuthStore = defineStore('auth', {
  /** Estado inicial da sessão, hidratado a partir do localStorage. */
  state: (): Session => {
    const saved = loadState()
    return {
      accessToken: saved?.accessToken ?? null,
      refreshToken: saved?.refreshToken ?? null,
      login: saved?.login ?? null,
      roles: saved?.roles ?? [],
      authProvider: saved?.authProvider ?? 'local'
    }
  },

  getters: {
    /**
     * Indica se há um accessToken válido (não expirado) na sessão.
     * @returns `true` se autenticado e o token ainda não expirou.
     */
    isAuthenticated: (state): boolean => {
      if (!state.accessToken) return false
      return parseJwtExp(state.accessToken) > Date.now()
    },
    /** Indica se o usuário possui o papel `ADMIN`. */
    isAdmin: (state): boolean => state.roles.includes('ADMIN')
  },

  actions: {
    /**
     * Define a sessão atual a partir dos dados de autenticação e a persiste.
     * @param session Dados da sessão (tokens, login e roles).
     */
    setSession (session: Session): void {
      this.accessToken = session.accessToken
      this.refreshToken = session.refreshToken
      this.login = session.login
      this.roles = session.roles ?? []
      this.authProvider = session.authProvider ?? 'local'
      this.persist()
    },

    /** Persiste o estado atual da sessão no localStorage. */
    persist (): void {
      localStorage.setItem(STORAGE_KEY, JSON.stringify({
        accessToken: this.accessToken,
        refreshToken: this.refreshToken,
        login: this.login,
        roles: this.roles,
        authProvider: this.authProvider
      }))
    },

    /** Limpa a sessão (tokens, login e roles) e remove o dado persistido. */
    clear (): void {
      this.accessToken = null
      this.refreshToken = null
      this.login = null
      this.roles = []
      this.authProvider = 'local'
      localStorage.removeItem(STORAGE_KEY)
    }
  }
})

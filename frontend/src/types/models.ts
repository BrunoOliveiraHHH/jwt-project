/**
 * Modelos de dados (DTOs) compartilhados pelo frontend.
 *
 * Estas interfaces espelham os DTOs expostos pelos backends (autenticação,
 * CRUD e integração) e são usadas para tipar as respostas das chamadas HTTP
 * e o estado da aplicação.
 */

/** Perfil de acesso (papel) atribuível a um usuário. */
export interface Perfil {
  /** Identificador único do perfil. */
  id: number
  /** Nome do perfil (ex.: "ADMIN", "USER"). */
  nome: string
  /** Descrição opcional do perfil. */
  descricao?: string | null
}

/** Usuário do sistema, conforme retornado pelo backend de CRUD. */
export interface Usuario {
  /** Identificador único do usuário. */
  id: number
  /** Login (nome de usuário) utilizado para autenticação. */
  login: string
  /** Nome completo do usuário. */
  nome: string
  /** E-mail opcional do usuário. */
  email?: string | null
  /** Indica se o usuário está ativo. */
  ativo: boolean
  /** Data/hora de criação (string ISO). */
  criadoEm: string
  /** Perfis (papéis) associados ao usuário. */
  perfis: Perfil[]
}

/** Resposta de autenticação retornada pelos endpoints /auth/login e /auth/refresh. */
export interface TokenResponse {
  /** Token JWT de acesso, enviado como Bearer nas requisições protegidas. */
  accessToken: string
  /** Token de renovação usado para obter um novo accessToken. */
  refreshToken: string
  /** Tipo do token (normalmente "Bearer"). */
  tokenType: string
  /** Tempo de expiração do accessToken, em segundos. */
  expiresIn: number
  /** Login do usuário autenticado. */
  login: string
  /** Papéis (roles) do usuário autenticado. */
  roles: string[]
}

/** Erro associado a uma linha específica durante a importação de CSV. */
export interface LinhaErro {
  /** Número da linha do arquivo onde ocorreu o erro. */
  linha: number
  /** Motivo/descrição do erro. */
  motivo: string
}

/** Resultado consolidado de uma importação de usuários via CSV. */
export interface ImportResult {
  /** Total de linhas processadas. */
  total: number
  /** Quantidade de registros inseridos com sucesso. */
  inseridos: number
  /** Quantidade de registros ignorados (ex.: duplicados). */
  ignorados: number
  /** Lista de erros por linha. */
  erros: LinhaErro[]
}

/** Provedor de autenticação usado na sessão atual. */
export type AuthProvider = 'local' | 'keycloak'

/** Estado da sessão de autenticação persistido no cliente (localStorage). */
export interface Session {
  /** Token JWT de acesso atual, ou null se não autenticado. */
  accessToken: string | null
  /** Token de renovação atual, ou null se não autenticado. */
  refreshToken: string | null
  /** Login do usuário autenticado, ou null. */
  login: string | null
  /** Papéis (roles) do usuário autenticado. */
  roles: string[]
  /** Provedor da sessão: `local` (auth-service) ou `keycloak` (login externo). */
  authProvider?: AuthProvider
}

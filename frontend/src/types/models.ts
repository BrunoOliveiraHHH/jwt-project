export interface Perfil {
  id: number
  nome: string
  descricao?: string | null
}

export interface Usuario {
  id: number
  login: string
  nome: string
  email?: string | null
  ativo: boolean
  criadoEm: string
  perfis: Perfil[]
}

export interface TokenResponse {
  accessToken: string
  refreshToken: string
  tokenType: string
  expiresIn: number
  login: string
  roles: string[]
}

export interface LinhaErro {
  linha: number
  motivo: string
}

export interface ImportResult {
  total: number
  inseridos: number
  ignorados: number
  erros: LinhaErro[]
}

export interface Session {
  accessToken: string | null
  refreshToken: string | null
  login: string | null
  roles: string[]
}

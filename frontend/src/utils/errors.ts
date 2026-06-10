import { AxiosError } from 'axios'

interface ApiError {
  message?: string
}

/** Extrai a mensagem de erro de uma resposta de API, com fallback. */
export function apiErrorMessage (err: unknown, fallback = 'Erro na operação'): string {
  if (err instanceof AxiosError) {
    const data = err.response?.data as ApiError | undefined
    return data?.message ?? err.message ?? fallback
  }
  if (err instanceof Error) {
    return err.message
  }
  return fallback
}

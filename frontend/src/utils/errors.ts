/**
 * Utilitários para tratamento de erros de chamadas à API.
 */
import { AxiosError } from 'axios'

/** Formato esperado do corpo de erro retornado pelos backends. */
interface ApiError {
  /** Mensagem de erro fornecida pelo backend, quando disponível. */
  message?: string
}

/**
 * Extrai uma mensagem de erro legível a partir de um erro arbitrário.
 *
 * Tenta, nesta ordem: a mensagem do corpo da resposta de um {@link AxiosError},
 * a mensagem do próprio erro Axios, a mensagem de um {@link Error} genérico e,
 * por fim, o texto de fallback.
 *
 * @param err Erro capturado (tipicamente em um bloco catch).
 * @param fallback Mensagem padrão usada quando nenhuma outra está disponível.
 * @returns Mensagem de erro adequada para exibição ao usuário.
 */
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

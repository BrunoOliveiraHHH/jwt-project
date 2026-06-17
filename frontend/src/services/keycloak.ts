/**
 * Serviço de integração com o Keycloak (login externo / OIDC).
 *
 * Encapsula uma única instância do adaptador `keycloak-js`, usada pelo boot
 * (`src/boot/keycloak.ts`), pela tela de login e pelo fluxo de refresh do axios.
 * O login local (usuário/senha via auth-service) continua funcionando em paralelo;
 * este serviço cobre apenas o caminho "Entrar com Keycloak".
 */
import Keycloak from 'keycloak-js'

/** Instância única do adaptador Keycloak, configurada via variáveis de ambiente. */
const keycloak = new Keycloak({
  url: process.env.KEYCLOAK_URL ?? 'http://localhost:8180',
  realm: process.env.KEYCLOAK_REALM ?? 'jwt-realm',
  clientId: process.env.KEYCLOAK_CLIENT_ID ?? 'jwt-frontend'
})

/** Garante que `keycloak.init` seja chamado uma única vez. */
let initialized = false

/**
 * Inicializa o adaptador Keycloak (idempotente).
 *
 * Usa `check-sso` para detectar uma sessão existente e processa o retorno do
 * fluxo Authorization Code (com PKCE S256) quando o usuário volta do Keycloak.
 *
 * @returns `true` se há uma sessão autenticada após a inicialização.
 */
export async function initKeycloak (): Promise<boolean> {
  if (initialized) return keycloak.authenticated ?? false
  initialized = true
  try {
    return await keycloak.init({
      onLoad: 'check-sso',
      pkceMethod: 'S256',
      responseMode: 'query',
      checkLoginIframe: false,
      redirectUri: window.location.origin + window.location.pathname
    })
  } catch {
    return false
  }
}

/** Inicia o fluxo de login do Keycloak (redireciona o navegador). */
export async function keycloakLogin (): Promise<void> {
  await keycloak.login({ redirectUri: window.location.origin + window.location.pathname })
}

/** Encerra a sessão no Keycloak e redireciona de volta para a aplicação. */
export async function keycloakLogout (): Promise<void> {
  await keycloak.logout({ redirectUri: window.location.origin + window.location.pathname })
}

/** Extrai as roles de realm (`realm_access.roles`) do token atual. */
export function keycloakRoles (): string[] {
  const realmAccess = keycloak.tokenParsed?.realm_access as { roles?: string[] } | undefined
  return realmAccess?.roles ?? []
}

/** Retorna o `preferred_username` do token atual. */
export function keycloakUsername (): string {
  const parsed = keycloak.tokenParsed as { preferred_username?: string } | undefined
  return parsed?.preferred_username ?? 'keycloak'
}

export { keycloak }

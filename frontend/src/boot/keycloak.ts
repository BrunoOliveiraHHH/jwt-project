/**
 * Boot file que inicializa o Keycloak e hidrata a sessão quando o usuário
 * retorna do login externo.
 *
 * Roda após o boot `pinia` (a store já está disponível) e antes do `axios`
 * (para que o interceptor já encontre o token, quando houver). Se houver uma
 * sessão Keycloak ativa, grava-a no store com `authProvider: 'keycloak'`.
 * O login local não é afetado.
 */
import { defineBoot } from '#q-app/wrappers'
import { useAuthStore } from 'stores/auth'
import { initKeycloak, keycloak, keycloakRoles, keycloakUsername } from 'src/services/keycloak'

export default defineBoot(async () => {
  const authenticated = await initKeycloak()
  if (authenticated && keycloak.token) {
    const auth = useAuthStore()
    auth.setSession({
      accessToken: keycloak.token,
      refreshToken: keycloak.refreshToken ?? null,
      login: keycloakUsername(),
      roles: keycloakRoles(),
      authProvider: 'keycloak'
    })
  }
})

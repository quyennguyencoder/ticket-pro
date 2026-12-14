import Keycloak from 'keycloak-js';

const keycloak = new Keycloak({
  url: import.meta.env.VITE_KEYCLOAK_URL || 'http://localhost:8180',
  realm: import.meta.env.VITE_KEYCLOAK_REALM || 'ticket-pro',
  clientId: import.meta.env.VITE_KEYCLOAK_CLIENT_ID || 'ticket-pro-fe',
});

let initPromise = null;

export function initKeycloak() {
  if (!initPromise) {
    initPromise = keycloak
      .init({
        onLoad: 'check-sso',
        pkceMethod: 'S256',
        checkLoginIframe: false,
      })
      .catch((err) => {
        console.warn('Keycloak init failed (continuing as guest):', err);
        return false;
      });
  }
  return initPromise;
}

export function getCurrentUser() {
  if (!keycloak.authenticated || !keycloak.tokenParsed) {
    return null;
  }
  const roles = keycloak.realmAccess?.roles || [];
  return {
    email: keycloak.tokenParsed.email || keycloak.tokenParsed.preferred_username,
    roles,
    isAdmin: roles.includes('ADMIN') || roles.includes('ROLE_ADMIN'),
    avatarUrl: keycloak.tokenParsed.picture || null,
  };
}

export default keycloak;

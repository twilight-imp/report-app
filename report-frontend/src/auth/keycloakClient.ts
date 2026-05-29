import Keycloak from "keycloak-js";
import { authEnabled, keycloakConfig } from "./authConfig";
import { setAccessTokenProvider } from "./accessToken";

export const keycloak: Keycloak | null = authEnabled
  ? new Keycloak({
      url: keycloakConfig.url,
      realm: keycloakConfig.realm,
      clientId: keycloakConfig.clientId
    })
  : null;

let initPromise: Promise<boolean> | null = null;
let listenersAttached = false;

function attachTokenListeners(instance: Keycloak) {
  if (listenersAttached) {
    return;
  }
  listenersAttached = true;
  instance.onTokenExpired = () => {
    void instance.updateToken(30);
  };
  instance.onAuthRefreshSuccess = () => {
    setAccessTokenProvider(() => instance.token ?? undefined);
  };
}

export function initKeycloak(): Promise<boolean> {
  if (!keycloak) {
    return Promise.resolve(false);
  }
  attachTokenListeners(keycloak);
  if (!initPromise) {
    initPromise = keycloak.init({
      onLoad: "login-required",
      pkceMethod: "S256",
      checkLoginIframe: false
    });
  }
  return initPromise;
}

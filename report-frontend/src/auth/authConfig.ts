export const authEnabled = import.meta.env.VITE_AUTH_ENABLED === "true";

export const keycloakConfig = {
  url: import.meta.env.VITE_KEYCLOAK_URL ?? "http://localhost:8180",
  realm: import.meta.env.VITE_KEYCLOAK_REALM ?? "report",
  clientId: import.meta.env.VITE_KEYCLOAK_CLIENT_ID ?? "report-frontend"
};

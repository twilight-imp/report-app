import Keycloak from "keycloak-js";
import { ReactNode, createContext, useCallback, useContext, useEffect, useMemo, useState } from "react";
import { authEnabled } from "./authConfig";
import { setAccessTokenProvider } from "./accessToken";
import { initKeycloak, keycloak } from "./keycloakClient";

export type AuthUser = {
  externalId: string;
  username: string;
  displayName: string;
};

type AuthContextValue = {
  ready: boolean;
  authenticated: boolean;
  user: AuthUser | null;
  login: () => void;
  logout: () => void;
};

const AuthContext = createContext<AuthContextValue | null>(null);

function mapUser(instance: Keycloak): AuthUser | null {
  if (!instance.tokenParsed || !instance.subject) {
    return null;
  }
  const parsed = instance.tokenParsed as Record<string, unknown>;
  const username =
    (typeof parsed.preferred_username === "string" && parsed.preferred_username) ||
    (typeof parsed.email === "string" && parsed.email) ||
    instance.subject;
  const displayName =
    (typeof parsed.name === "string" && parsed.name.trim()) || username;
  return {
    externalId: instance.subject,
    username,
    displayName
  };
}

export function AuthProvider({ children }: { children: ReactNode }) {
  const [ready, setReady] = useState(!authEnabled);
  const [authenticated, setAuthenticated] = useState(!authEnabled);
  const [user, setUser] = useState<AuthUser | null>(null);

  useEffect(() => {
    const kc = keycloak;
    if (!authEnabled || !kc) {
      setAccessTokenProvider(() => undefined);
      return;
    }

    let cancelled = false;
    initKeycloak()
      .then((isAuthenticated) => {
        if (cancelled) {
          return;
        }
        setAuthenticated(isAuthenticated);
        setUser(isAuthenticated ? mapUser(kc) : null);
        if (isAuthenticated) {
          setAccessTokenProvider(() => kc.token ?? undefined);
        }
        setReady(true);
      })
      .catch(() => {
        if (!cancelled) {
          setReady(true);
          setAuthenticated(false);
        }
      });

    return () => {
      cancelled = true;
    };
  }, []);

  const login = useCallback(() => {
    void keycloak?.login();
  }, []);

  const logout = useCallback(() => {
    void keycloak?.logout({ redirectUri: window.location.origin });
  }, []);

  const value = useMemo<AuthContextValue>(
    () => ({
      ready,
      authenticated,
      user,
      login,
      logout
    }),
    [ready, authenticated, user, login, logout]
  );

  if (!ready) {
    return <p className="auth-loading">Подключение к Keycloak…</p>;
  }

  if (authEnabled && !authenticated) {
    return (
      <main className="auth-gate">
        <h1>Требуется вход</h1>
        <p>Войдите через корпоративный Keycloak, чтобы работать с отчётами.</p>
        <button type="button" className="btn btn--primary" onClick={login}>
          Войти
        </button>
      </main>
    );
  }

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth(): AuthContextValue {
  const ctx = useContext(AuthContext);
  if (!ctx) {
    return {
      ready: true,
      authenticated: true,
      user: null,
      login: () => undefined,
      logout: () => undefined
    };
  }
  return ctx;
}

let accessTokenProvider: (() => string | undefined) | null = null;

export function setAccessTokenProvider(provider: () => string | undefined): void {
  accessTokenProvider = provider;
}

export function getAccessToken(): string | undefined {
  return accessTokenProvider?.();
}

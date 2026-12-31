export type JarvisUser = {
  id: string;
  email: string;
  name: string;
  avatarUrl: string | null;
  baseCurrency: string;
  timezone: string;
  weekStartDay: number;
};
export type TokenResponse = {
  accessToken: string;
  refreshToken: string;
  accessTokenExpiresAt: string;
  user: JarvisUser;
};

/** Resposta completa do auth-service (uso interno Gateway). */
export interface AuthInternalResponse {
  userId: string;
  accessToken: string;
  tokenType: string;
  expiresIn: number;
  refreshToken: string | null;
}

/** Resposta pública ao browser (sem refreshToken). */
export type AuthPublicResponse = Omit<AuthInternalResponse, 'refreshToken'>;

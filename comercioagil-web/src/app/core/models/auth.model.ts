export type UserRole = 'ADMIN' | 'OPERADOR';

export const NOMES_PERFIL: Record<UserRole, string> = {
  ADMIN: 'Administrador',
  OPERADOR: 'Operador',
};

export interface LoginRequest {
  email: string;
  senha: string;
}

export interface LoginResponse {
  accessToken: string;
  refreshToken: string;
}

export interface JwtPayload {
  sub: string;
  userId: number;
  nome: string;
  role: UserRole;
  iat: number;
  exp: number;
}

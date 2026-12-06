import { Injectable } from '@angular/core';

const CHAVE_REFRESH_TOKEN = 'comercioagil.refreshToken';

@Injectable({ providedIn: 'root' })
export class TokenStorageService {
  salvarRefreshToken(token: string, lembrar: boolean): void {
    this.limpar();
    const armazenamento = lembrar ? localStorage : sessionStorage;
    armazenamento.setItem(CHAVE_REFRESH_TOKEN, token);
  }

  obterRefreshToken(): string | null {
    return localStorage.getItem(CHAVE_REFRESH_TOKEN) ?? sessionStorage.getItem(CHAVE_REFRESH_TOKEN);
  }

  lembrado(): boolean {
    return localStorage.getItem(CHAVE_REFRESH_TOKEN) !== null;
  }

  limpar(): void {
    localStorage.removeItem(CHAVE_REFRESH_TOKEN);
    sessionStorage.removeItem(CHAVE_REFRESH_TOKEN);
  }
}

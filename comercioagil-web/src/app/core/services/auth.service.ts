import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Observable, catchError, of, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { JwtPayload, LoginRequest, LoginResponse } from '../models/auth.model';
import { TokenStorageService } from './token-storage.service';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly tokenStorage = inject(TokenStorageService);
  private readonly url = `${environment.apiUrl}/auth`;

  private readonly accessToken = signal<string | null>(null);

  readonly usuario = computed(() => {
    const token = this.accessToken();
    return token ? this.lerPayload(token) : null;
  });

  readonly autenticado = computed(() => this.usuario() !== null);

  login(credenciais: LoginRequest, lembrar: boolean): Observable<LoginResponse> {
    return this.http.post<LoginResponse>(`${this.url}/login`, credenciais).pipe(
      tap((resposta) => {
        this.accessToken.set(resposta.accessToken);
        this.tokenStorage.salvarRefreshToken(resposta.refreshToken, lembrar);
      }),
    );
  }

  restaurarSessao(): Observable<unknown> {
    const refreshToken = this.tokenStorage.obterRefreshToken();
    if (!refreshToken) {
      return of(null);
    }
    return this.renovar(refreshToken).pipe(
      catchError(() => {
        this.tokenStorage.limpar();
        return of(null);
      }),
    );
  }

  private renovar(refreshToken: string): Observable<LoginResponse> {
    const lembrar = this.tokenStorage.lembrado();
    return this.http.post<LoginResponse>(`${this.url}/refresh`, { refreshToken }).pipe(
      tap((resposta) => {
        this.accessToken.set(resposta.accessToken);
        this.tokenStorage.salvarRefreshToken(resposta.refreshToken, lembrar);
      }),
    );
  }

  private lerPayload(token: string): JwtPayload {
    const base64 = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
    return JSON.parse(atob(base64)) as JwtPayload;
  }
}

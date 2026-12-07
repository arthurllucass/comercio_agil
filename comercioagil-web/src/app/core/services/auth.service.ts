import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Observable, catchError, finalize, map, of, shareReplay, switchMap, tap, throwError } from 'rxjs';
import { environment } from '../../../environments/environment';
import { JwtPayload, LoginRequest, LoginResponse } from '../models/auth.model';
import { Usuario } from '../models/usuario.model';
import { TokenStorageService } from './token-storage.service';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly tokenStorage = inject(TokenStorageService);
  private readonly url = `${environment.apiUrl}/auth`;

  private readonly accessToken = signal<string | null>(null);
  private renovacaoEmAndamento: Observable<string> | null = null;

  readonly perfil = signal<Usuario | null>(null);

  readonly usuario = computed(() => {
    const token = this.accessToken();
    return token ? this.lerPayload(token) : null;
  });

  readonly autenticado = computed(() => this.usuario() !== null);

  obterAccessToken(): string | null {
    return this.accessToken();
  }

  login(credenciais: LoginRequest, lembrar: boolean): Observable<LoginResponse> {
    return this.http.post<LoginResponse>(`${this.url}/login`, credenciais).pipe(
      tap((resposta) => {
        this.accessToken.set(resposta.accessToken);
        this.tokenStorage.salvarRefreshToken(resposta.refreshToken, lembrar);
      }),
      switchMap((resposta) => this.carregarPerfil().pipe(map(() => resposta))),
    );
  }

  carregarPerfil(): Observable<Usuario | null> {
    return this.http.get<Usuario>(`${this.url}/me`).pipe(
      tap((usuario) => this.perfil.set(usuario)),
      catchError(() => of(null)),
    );
  }

  restaurarSessao(): Observable<unknown> {
    if (!this.tokenStorage.obterRefreshToken()) {
      return of(null);
    }
    return this.renovarSessao().pipe(
      switchMap(() => this.carregarPerfil()),
      catchError(() => {
        this.encerrarSessaoLocal();
        return of(null);
      }),
    );
  }

  renovarSessao(): Observable<string> {
    const refreshToken = this.tokenStorage.obterRefreshToken();
    if (!refreshToken) {
      return throwError(() => new Error('Sessão não encontrada'));
    }
    this.renovacaoEmAndamento ??= this.renovar(refreshToken).pipe(
      map((resposta) => resposta.accessToken),
      finalize(() => (this.renovacaoEmAndamento = null)),
      shareReplay(1),
    );
    return this.renovacaoEmAndamento;
  }

  alterarSenha(senhaAtual: string, novaSenha: string): Observable<void> {
    return this.http.put<void>(`${this.url}/reset-password`, { senhaAtual, novaSenha });
  }

  logout(): Observable<unknown> {
    const sessaoValida: Observable<unknown> = this.tokenExpirado() ? this.renovarSessao() : of(null);
    return sessaoValida.pipe(
      switchMap(() => {
        const refreshToken = this.tokenStorage.obterRefreshToken();
        return refreshToken ? this.http.post(`${this.url}/logout`, { refreshToken }) : of(null);
      }),
      catchError(() => of(null)),
      tap(() => this.encerrarSessaoLocal()),
    );
  }

  encerrarSessaoLocal(): void {
    this.accessToken.set(null);
    this.perfil.set(null);
    this.tokenStorage.limpar();
  }

  private tokenExpirado(): boolean {
    const usuario = this.usuario();
    return !usuario || usuario.exp * 1000 <= Date.now();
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

import { HttpErrorResponse, HttpInterceptorFn, HttpRequest } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, switchMap, throwError } from 'rxjs';
import { AuthService } from '../services/auth.service';

const ROTAS_PUBLICAS = ['/auth/login', '/auth/refresh'];

const comToken = (req: HttpRequest<unknown>, token: string | null) =>
  token ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } }) : req;

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  if (ROTAS_PUBLICAS.some((rota) => req.url.endsWith(rota))) {
    return next(req);
  }

  const authService = inject(AuthService);
  const router = inject(Router);

  return next(comToken(req, authService.obterAccessToken())).pipe(
    catchError((erro: HttpErrorResponse) => {
      if (erro.status !== 401) {
        return throwError(() => erro);
      }
      return authService.renovarSessao().pipe(
        switchMap((novoToken) => next(comToken(req, novoToken))),
        catchError(() => {
          authService.encerrarSessaoLocal();
          router.navigateByUrl('/login');
          return throwError(() => erro);
        }),
      );
    }),
  );
};

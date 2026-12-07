import { inject } from '@angular/core';
import { CanMatchFn, Router } from '@angular/router';
import { rotaInicial } from '../layout/menu';
import { AuthService } from '../services/auth.service';

export const guestGuard: CanMatchFn = () => {
  const authService = inject(AuthService);
  const router = inject(Router);
  return authService.autenticado() ? router.parseUrl(rotaInicial(authService.usuario()?.role)) : true;
};

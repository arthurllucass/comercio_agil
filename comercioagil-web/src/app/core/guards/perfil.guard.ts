import { inject } from '@angular/core';
import { CanMatchFn, Router } from '@angular/router';
import { UserRole } from '../models/auth.model';
import { rotaInicial } from '../layout/menu';
import { AuthService } from '../services/auth.service';

export function perfilGuard(...perfis: UserRole[]): CanMatchFn {
  return () => {
    const perfil = inject(AuthService).usuario()?.role;
    return perfil !== undefined && perfis.includes(perfil) ? true : inject(Router).parseUrl(rotaInicial(perfil));
  };
}

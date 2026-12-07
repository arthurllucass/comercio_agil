import { Component, computed, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { ActivatedRouteSnapshot, NavigationEnd, Router, RouterLink } from '@angular/router';
import { filter, map, startWith } from 'rxjs';
import { Avatar } from '../../../shared/components/avatar/avatar';
import { Badge } from '../../../shared/components/badge/badge';
import { NOMES_PERFIL } from '../../models/auth.model';
import { AuthService } from '../../services/auth.service';

interface DadosRota {
  grupo?: string;
  titulo?: string;
  voltar?: string;
}

@Component({
  imports: [Avatar, Badge, RouterLink],
  selector: 'app-topbar',
  styleUrl: './topbar.scss',
  templateUrl: './topbar.html',
})
export class Topbar {
  private readonly router = inject(Router);
  private readonly authService = inject(AuthService);

  protected readonly rota = toSignal(
    this.router.events.pipe(
      filter((evento) => evento instanceof NavigationEnd),
      startWith(null),
      map(() => this.dadosDaRotaAtual()),
    ),
    { initialValue: {} as DadosRota },
  );

  protected readonly usuario = this.authService.usuario;
  protected readonly nome = computed(() => this.authService.perfil()?.nome || this.usuario()?.sub || '');
  protected readonly perfil = computed(() => {
    const role = this.usuario()?.role;
    return role ? NOMES_PERFIL[role] : '';
  });

  private dadosDaRotaAtual(): DadosRota {
    let rota: ActivatedRouteSnapshot = this.router.routerState.snapshot.root;
    while (rota.firstChild) {
      rota = rota.firstChild;
    }
    return rota.data as DadosRota;
  }
}

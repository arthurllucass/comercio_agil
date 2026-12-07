import { Component, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { NavigationEnd, Router, RouterLink, RouterLinkActive } from '@angular/router';
import { filter } from 'rxjs';
import { AlertaService } from '../../services/alerta.service';
import { AuthService } from '../../services/auth.service';
import { ItemMenu, MENU } from '../menu';

@Component({
  imports: [RouterLink, RouterLinkActive],
  selector: 'app-sidebar',
  styleUrl: './sidebar.scss',
  templateUrl: './sidebar.html',
})
export class Sidebar {
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);
  private readonly alertaService = inject(AlertaService);

  protected readonly saindo = signal(false);
  protected readonly alertasNaoLidos = this.alertaService.naoLidos;

  protected readonly grupos = computed(() => {
    const perfil = this.authService.usuario()?.role;
    return MENU.map((grupo) => ({
      ...grupo,
      itens: grupo.itens.filter((item) => !item.perfis || (perfil !== undefined && item.perfis.includes(perfil))),
    })).filter((grupo) => grupo.itens.length > 0);
  });

  constructor() {
    this.router.events
      .pipe(
        filter((evento) => evento instanceof NavigationEnd),
        takeUntilDestroyed(),
      )
      .subscribe(() => this.alertaService.atualizarNaoLidos());
  }

  protected contador(item: ItemMenu): number {
    return item.rota === '/alertas' ? this.alertasNaoLidos() : 0;
  }

  protected sair(): void {
    this.saindo.set(true);
    this.authService.logout().subscribe(() => this.router.navigateByUrl('/login'));
  }
}

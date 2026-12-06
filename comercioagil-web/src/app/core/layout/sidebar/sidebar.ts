import { Component, computed, inject, signal } from '@angular/core';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { MENU } from '../menu';

@Component({
  imports: [RouterLink, RouterLinkActive],
  selector: 'app-sidebar',
  styleUrl: './sidebar.scss',
  templateUrl: './sidebar.html',
})
export class Sidebar {
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  protected readonly saindo = signal(false);

  protected readonly grupos = computed(() => {
    const perfil = this.authService.usuario()?.role;
    return MENU.map((grupo) => ({
      ...grupo,
      itens: grupo.itens.filter((item) => !item.perfis || (perfil !== undefined && item.perfis.includes(perfil))),
    })).filter((grupo) => grupo.itens.length > 0);
  });

  protected sair(): void {
    this.saindo.set(true);
    this.authService.logout().subscribe(() => this.router.navigateByUrl('/login'));
  }
}

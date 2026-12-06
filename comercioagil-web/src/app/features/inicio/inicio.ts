import { Component, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';

@Component({
  imports: [],
  selector: 'app-inicio',
  styleUrl: './inicio.scss',
  templateUrl: './inicio.html',
})
export class Inicio {
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  protected readonly usuario = this.authService.usuario;
  protected readonly saindo = signal(false);

  protected sair(): void {
    this.saindo.set(true);
    this.authService.logout().subscribe(() => this.router.navigateByUrl('/login'));
  }
}

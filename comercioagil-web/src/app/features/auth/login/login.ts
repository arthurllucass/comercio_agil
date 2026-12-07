import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { finalize } from 'rxjs';
import { rotaInicial } from '../../../core/layout/menu';
import { AuthService } from '../../../core/services/auth.service';

type CampoLogin = 'email' | 'senha';

@Component({
  imports: [ReactiveFormsModule],
  selector: 'app-login',
  styleUrl: './login.scss',
  templateUrl: './login.html',
})
export class Login {
  private readonly fb = inject(FormBuilder);
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  protected readonly form = this.fb.nonNullable.group({
    email: ['', [Validators.required, Validators.email]],
    senha: ['', Validators.required],
    lembrar: [false],
  });

  protected readonly enviado = signal(false);
  protected readonly carregando = signal(false);
  protected readonly erroLogin = signal<string | null>(null);
  protected readonly senhaVisivel = signal(false);
  protected readonly rotuloSenha = computed(() => (this.senhaVisivel() ? 'Ocultar senha' : 'Mostrar senha'));

  protected alternarSenha(): void {
    this.senhaVisivel.update((visivel) => !visivel);
  }

  protected erro(campo: CampoLogin): string | null {
    const controle = this.form.controls[campo];
    if (!this.enviado() || controle.valid) {
      return null;
    }
    if (controle.hasError('required')) {
      return campo === 'email' ? 'Informe seu e-mail.' : 'Informe sua senha.';
    }
    return 'Informe um e-mail válido.';
  }

  protected entrar(): void {
    this.enviado.set(true);
    this.erroLogin.set(null);
    if (this.form.invalid || this.carregando()) {
      return;
    }

    const { email, senha, lembrar } = this.form.getRawValue();
    this.carregando.set(true);

    this.authService
      .login({ email, senha }, lembrar)
      .pipe(finalize(() => this.carregando.set(false)))
      .subscribe({
        next: () => this.router.navigateByUrl(rotaInicial(this.authService.usuario()?.role)),
        error: (erro: HttpErrorResponse) => this.erroLogin.set(this.mensagemDeErro(erro)),
      });
  }

  private mensagemDeErro(erro: HttpErrorResponse): string {
    if (erro.status === 0 || erro.status >= 500) {
      return 'Não foi possível conectar ao servidor. Tente novamente em instantes.';
    }
    return erro.error?.error ?? 'Não foi possível entrar. Tente novamente.';
  }
}

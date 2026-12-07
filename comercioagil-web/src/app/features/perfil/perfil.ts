import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, OnInit, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { finalize } from 'rxjs';
import { NOMES_PERFIL } from '../../core/models/auth.model';
import { AuthService } from '../../core/services/auth.service';
import { ToastService } from '../../core/services/toast.service';
import { errosDeCampo, mensagemDeErro } from '../../core/utils/erro-api';
import { Avatar } from '../../shared/components/avatar/avatar';
import { Botao } from '../../shared/components/botao/botao';
import { Campo } from '../../shared/components/campo/campo';
import { RequisitosSenha } from '../../shared/components/requisitos-senha/requisitos-senha';
import { DocumentoPipe } from '../../shared/pipes/documento.pipe';
import { validadorSenha } from '../../shared/validators/senha.validator';

type CampoSenha = 'senhaAtual' | 'novaSenha' | 'confirmacao';

@Component({
  imports: [Avatar, Botao, Campo, DatePipe, DocumentoPipe, ReactiveFormsModule, RequisitosSenha],
  selector: 'app-perfil',
  styleUrl: './perfil.scss',
  templateUrl: './perfil.html',
})
export class Perfil implements OnInit {
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);
  private readonly fb = inject(FormBuilder);
  private readonly toast = inject(ToastService);
  private readonly destroyRef = inject(DestroyRef);

  protected readonly usuario = this.authService.perfil;
  protected readonly nomePerfil = computed(() => {
    const role = this.usuario()?.role;
    return role ? NOMES_PERFIL[role] : '';
  });

  protected readonly carregando = signal(false);
  protected readonly saindo = signal(false);

  protected readonly form = this.fb.nonNullable.group({
    senhaAtual: ['', Validators.required],
    novaSenha: ['', [Validators.required, validadorSenha]],
    confirmacao: ['', Validators.required],
  });

  protected readonly mostrarSenhas = signal(false);
  protected readonly enviado = signal(false);
  protected readonly salvando = signal(false);
  protected readonly erroGeral = signal<string | null>(null);
  private readonly errosServidor = signal<Record<string, string>>({});

  ngOnInit(): void {
    if (!this.usuario()) {
      this.carregando.set(true);
      this.authService
        .carregarPerfil()
        .pipe(finalize(() => this.carregando.set(false)))
        .subscribe();
    }
    this.form.valueChanges.pipe(takeUntilDestroyed(this.destroyRef)).subscribe(() => {
      this.errosServidor.set({});
      this.erroGeral.set(null);
    });
  }

  protected sair(): void {
    this.saindo.set(true);
    this.authService.logout().subscribe(() => this.router.navigateByUrl('/login'));
  }

  protected erro(campo: CampoSenha): string | null {
    const controle = this.form.controls[campo];
    if (this.enviado()) {
      if (controle.hasError('required')) {
        return 'Campo obrigatório.';
      }
      if (controle.hasError('senha')) {
        return 'A senha não atende aos requisitos.';
      }
      if (campo === 'confirmacao' && controle.value !== this.form.controls.novaSenha.value) {
        return 'As senhas não coincidem.';
      }
    }
    return this.errosServidor()[campo] ?? null;
  }

  protected alterarSenha(): void {
    this.enviado.set(true);
    const { senhaAtual, novaSenha, confirmacao } = this.form.getRawValue();
    if (this.form.invalid || novaSenha !== confirmacao || this.salvando()) {
      return;
    }
    this.salvando.set(true);
    this.authService
      .alterarSenha(senhaAtual, novaSenha)
      .pipe(finalize(() => this.salvando.set(false)))
      .subscribe({
        complete: () => {
          this.toast.mostrar('Senha alterada. Entre novamente com a nova senha.');
          this.authService.encerrarSessaoLocal();
          this.router.navigateByUrl('/login');
        },
        error: (erro: HttpErrorResponse) => {
          const campos = errosDeCampo(erro);
          this.errosServidor.set(campos);
          this.erroGeral.set(Object.keys(campos).length > 0 ? null : mensagemDeErro(erro));
        },
      });
  }
}

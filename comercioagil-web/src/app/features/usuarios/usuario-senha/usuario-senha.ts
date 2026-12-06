import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, OnInit, inject, input, output, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';
import { Usuario } from '../../../core/models/usuario.model';
import { ToastService } from '../../../core/services/toast.service';
import { UsuarioService } from '../../../core/services/usuario.service';
import { errosDeCampo, mensagemDeErro } from '../../../core/utils/erro-api';
import { Botao } from '../../../shared/components/botao/botao';
import { Campo } from '../../../shared/components/campo/campo';
import { Modal } from '../../../shared/components/modal/modal';
import { RequisitosSenha } from '../../../shared/components/requisitos-senha/requisitos-senha';
import { validadorSenha } from '../../../shared/validators/senha.validator';

@Component({
  imports: [Botao, Campo, Modal, ReactiveFormsModule, RequisitosSenha],
  selector: 'app-usuario-senha',
  styleUrl: './usuario-senha.scss',
  templateUrl: './usuario-senha.html',
})
export class UsuarioSenha implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly usuarioService = inject(UsuarioService);
  private readonly toast = inject(ToastService);
  private readonly destroyRef = inject(DestroyRef);

  readonly usuario = input.required<Usuario>();
  readonly concluido = output<void>();
  readonly fechar = output<void>();

  protected readonly form = this.fb.nonNullable.group({
    novaSenha: ['', [Validators.required, validadorSenha]],
    confirmacao: ['', Validators.required],
  });

  protected readonly enviado = signal(false);
  protected readonly salvando = signal(false);
  protected readonly erroGeral = signal<string | null>(null);
  private readonly errosServidor = signal<Record<string, string>>({});

  ngOnInit(): void {
    this.form.valueChanges.pipe(takeUntilDestroyed(this.destroyRef)).subscribe(() => {
      this.errosServidor.set({});
      this.erroGeral.set(null);
    });
  }

  protected erro(campo: 'novaSenha' | 'confirmacao'): string | null {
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

  protected salvar(): void {
    this.enviado.set(true);
    const { novaSenha, confirmacao } = this.form.getRawValue();
    if (this.form.invalid || novaSenha !== confirmacao || this.salvando()) {
      return;
    }
    this.salvando.set(true);
    this.usuarioService
      .redefinirSenha(this.usuario().id, novaSenha)
      .pipe(finalize(() => this.salvando.set(false)))
      .subscribe({
        complete: () => {
          this.toast.mostrar('Senha redefinida com sucesso.');
          this.concluido.emit();
        },
        error: (erro: HttpErrorResponse) => {
          const campos = errosDeCampo(erro);
          this.errosServidor.set(campos);
          this.erroGeral.set(Object.keys(campos).length > 0 ? null : mensagemDeErro(erro));
        },
      });
  }
}

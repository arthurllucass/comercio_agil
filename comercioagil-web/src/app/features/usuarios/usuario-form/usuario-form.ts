import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, OnInit, computed, inject, input, output, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';
import { ErroApi, Status } from '../../../core/models/api.model';
import { NOMES_PERFIL, UserRole } from '../../../core/models/auth.model';
import { Usuario } from '../../../core/models/usuario.model';
import { AuthService } from '../../../core/services/auth.service';
import { ToastService } from '../../../core/services/toast.service';
import { UsuarioService } from '../../../core/services/usuario.service';
import { errosDeCampo, mensagemDeErro } from '../../../core/utils/erro-api';
import { Botao } from '../../../shared/components/botao/botao';
import { Campo } from '../../../shared/components/campo/campo';
import { Modal } from '../../../shared/components/modal/modal';
import { RequisitosSenha } from '../../../shared/components/requisitos-senha/requisitos-senha';
import { MascaraDirective } from '../../../shared/directives/mascara.directive';
import { validadorCpf } from '../../../shared/validators/cpf.validator';
import { validadorSenha } from '../../../shared/validators/senha.validator';

type CampoUsuario = 'nome' | 'cpf' | 'email' | 'role' | 'senha' | 'confirmacao';

@Component({
  imports: [Botao, Campo, DatePipe, MascaraDirective, Modal, ReactiveFormsModule, RequisitosSenha],
  selector: 'app-usuario-form',
  styleUrl: './usuario-form.scss',
  templateUrl: './usuario-form.html',
})
export class UsuarioForm implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly usuarioService = inject(UsuarioService);
  private readonly authService = inject(AuthService);
  private readonly toast = inject(ToastService);
  private readonly destroyRef = inject(DestroyRef);

  readonly usuario = input<Usuario | null>(null);
  readonly salvo = output<Usuario>();
  readonly fechar = output<void>();

  protected readonly perfis = Object.entries(NOMES_PERFIL) as [UserRole, string][];
  protected readonly edicao = computed(() => this.usuario() !== null);
  protected readonly proprio = computed(() => this.usuario()?.id === this.authService.usuario()?.userId);

  protected readonly form = this.fb.group({
    nome: this.fb.nonNullable.control('', [Validators.required, Validators.maxLength(150)]),
    cpf: this.fb.nonNullable.control('', [Validators.required, validadorCpf]),
    email: this.fb.nonNullable.control('', [Validators.required, Validators.email, Validators.maxLength(150)]),
    role: this.fb.control<UserRole | null>(null, Validators.required),
    status: this.fb.nonNullable.control<Status>('ATIVO'),
    senha: this.fb.nonNullable.control(''),
    confirmacao: this.fb.nonNullable.control(''),
  });

  protected readonly enviado = signal(false);
  protected readonly salvando = signal(false);
  protected readonly erroGeral = signal<string | null>(null);
  private readonly errosServidor = signal<Record<string, string>>({});

  ngOnInit(): void {
    const usuario = this.usuario();
    if (usuario) {
      this.form.patchValue({
        nome: usuario.nome,
        cpf: usuario.cpf,
        email: usuario.email,
        role: usuario.role,
        status: usuario.status,
      });
      if (this.proprio()) {
        this.form.controls.role.disable();
        this.form.controls.status.disable();
      }
    } else {
      this.form.controls.senha.setValidators([Validators.required, validadorSenha]);
      this.form.controls.confirmacao.setValidators(Validators.required);
    }
    this.form.valueChanges.pipe(takeUntilDestroyed(this.destroyRef)).subscribe(() => {
      this.errosServidor.set({});
      this.erroGeral.set(null);
    });
  }

  protected erro(campo: CampoUsuario): string | null {
    const controle = this.form.controls[campo];
    if (this.enviado()) {
      if (controle.hasError('required')) {
        return 'Campo obrigatório.';
      }
      if (controle.hasError('cpf')) {
        return 'CPF inválido.';
      }
      if (controle.hasError('email')) {
        return 'Informe um e-mail válido.';
      }
      if (controle.hasError('senha')) {
        return 'A senha não atende aos requisitos.';
      }
      if (controle.hasError('maxlength')) {
        return `Use no máximo ${controle.getError('maxlength').requiredLength} caracteres.`;
      }
      if (campo === 'confirmacao' && !this.edicao() && controle.value !== this.form.controls.senha.value) {
        return 'As senhas não coincidem.';
      }
    }
    return this.errosServidor()[campo] ?? null;
  }

  protected salvar(): void {
    this.enviado.set(true);
    const senhasDiferentes = !this.edicao() && this.form.controls.senha.value !== this.form.controls.confirmacao.value;
    if (this.form.invalid || senhasDiferentes || this.salvando()) {
      return;
    }

    const valores = this.form.getRawValue();
    const dados = {
      nome: valores.nome.trim(),
      cpf: valores.cpf,
      email: valores.email.trim(),
      role: valores.role as UserRole,
    };
    const usuario = this.usuario();
    const requisicao = usuario
      ? this.usuarioService.atualizar(usuario.id, { ...dados, status: valores.status })
      : this.usuarioService.criar({ ...dados, senha: valores.senha });

    this.salvando.set(true);
    requisicao.pipe(finalize(() => this.salvando.set(false))).subscribe({
      next: (salvo) => {
        this.toast.mostrar(usuario ? 'Usuário atualizado com sucesso.' : 'Usuário cadastrado com sucesso.');
        if (usuario && salvo.id === this.authService.usuario()?.userId) {
          this.authService.renovarSessao().subscribe({ error: () => undefined });
        }
        this.salvo.emit(salvo);
      },
      error: (erro: HttpErrorResponse) => this.tratarErro(erro),
    });
  }

  private tratarErro(erro: HttpErrorResponse): void {
    const campos = errosDeCampo(erro);
    const mensagem = mensagemDeErro(erro);
    if (erro.status === 409) {
      const texto = (erro.error as ErroApi | null)?.error ?? '';
      if (texto.includes('E-mail')) {
        campos['email'] = mensagem;
      } else if (texto.includes('CPF')) {
        campos['cpf'] = mensagem;
      }
    }
    this.errosServidor.set(campos);
    this.erroGeral.set(Object.keys(campos).length > 0 ? null : mensagem);
  }
}

import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, OnInit, computed, inject, input, output, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';
import { ErroApi, Status } from '../../../core/models/api.model';
import { Empresa } from '../../../core/models/empresa.model';
import { Fornecedor } from '../../../core/models/fornecedor.model';
import { EmpresaService } from '../../../core/services/empresa.service';
import { FornecedorService } from '../../../core/services/fornecedor.service';
import { ToastService } from '../../../core/services/toast.service';
import { errosDeCampo, mensagemDeErro } from '../../../core/utils/erro-api';
import { Botao } from '../../../shared/components/botao/botao';
import { Campo } from '../../../shared/components/campo/campo';
import {
  CamposEndereco,
  dadosEndereco,
  grupoEndereco,
} from '../../../shared/components/campos-endereco/campos-endereco';
import { Modal } from '../../../shared/components/modal/modal';
import { MascaraDirective } from '../../../shared/directives/mascara.directive';
import { mensagemDeConsulta, preencherEnderecoDaEmpresa } from '../../../shared/utils/consulta-externa';
import { limpar } from '../../../shared/utils/mascara';
import { cnpjValido, validadorCnpj } from '../../../shared/validators/cnpj.validator';

type CampoFornecedor = 'razaoSocial' | 'cnpj' | 'email' | 'telefone';

@Component({
  imports: [Botao, Campo, CamposEndereco, DatePipe, MascaraDirective, Modal, ReactiveFormsModule],
  selector: 'app-fornecedor-form',
  styleUrl: './fornecedor-form.scss',
  templateUrl: './fornecedor-form.html',
})
export class FornecedorForm implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly fornecedorService = inject(FornecedorService);
  private readonly empresaService = inject(EmpresaService);
  private readonly toast = inject(ToastService);
  private readonly destroyRef = inject(DestroyRef);

  readonly fornecedor = input<Fornecedor | null>(null);
  readonly salvo = output<Fornecedor>();
  readonly fechar = output<void>();

  protected readonly edicao = computed(() => this.fornecedor() !== null);

  protected readonly form = this.fb.group({
    razaoSocial: this.fb.nonNullable.control('', [Validators.required, Validators.maxLength(150)]),
    cnpj: this.fb.nonNullable.control('', [Validators.required, validadorCnpj]),
    email: this.fb.nonNullable.control('', [Validators.email, Validators.maxLength(150)]),
    telefone: this.fb.nonNullable.control('', [Validators.required, Validators.minLength(10)]),
    status: this.fb.nonNullable.control<Status>('ATIVO'),
    endereco: grupoEndereco(this.fb),
  });

  protected readonly enviado = signal(false);
  protected readonly salvando = signal(false);
  protected readonly erroGeral = signal<string | null>(null);
  protected readonly errosServidor = signal<Record<string, string>>({});

  protected readonly consultandoCnpj = signal(false);
  protected readonly dicaCnpj = signal<string | null>(null);
  private readonly cnpjAtual = signal('');
  protected readonly podeConsultarCnpj = computed(() => cnpjValido(this.cnpjAtual()));

  ngOnInit(): void {
    const fornecedor = this.fornecedor();
    if (fornecedor) {
      this.form.patchValue({
        ...fornecedor,
        email: fornecedor.email ?? '',
        endereco: { ...fornecedor, complemento: fornecedor.complemento ?? '' },
      });
      this.cnpjAtual.set(fornecedor.cnpj);
    }

    this.form.valueChanges.pipe(takeUntilDestroyed(this.destroyRef)).subscribe(() => {
      this.errosServidor.set({});
      this.erroGeral.set(null);
    });

    this.form.controls.cnpj.valueChanges.pipe(takeUntilDestroyed(this.destroyRef)).subscribe((cnpj) => {
      this.cnpjAtual.set(cnpj);
      this.dicaCnpj.set(null);
    });
  }

  protected erro(campo: CampoFornecedor): string | null {
    const controle = this.form.controls[campo];
    if (this.enviado()) {
      if (controle.hasError('required')) {
        return 'Campo obrigatório.';
      }
      if (controle.hasError('cnpj')) {
        return 'CNPJ inválido.';
      }
      if (controle.hasError('email')) {
        return 'Informe um e-mail válido.';
      }
      if (controle.hasError('minlength')) {
        return 'Informe o telefone com DDD.';
      }
      if (controle.hasError('maxlength')) {
        return `Use no máximo ${controle.getError('maxlength').requiredLength} caracteres.`;
      }
    }
    return this.errosServidor()[campo] ?? null;
  }

  protected consultarCnpj(): void {
    if (!this.podeConsultarCnpj() || this.consultandoCnpj()) {
      return;
    }
    this.consultandoCnpj.set(true);
    this.dicaCnpj.set(null);
    this.empresaService
      .buscarPorCnpj(this.cnpjAtual())
      .pipe(finalize(() => this.consultandoCnpj.set(false)))
      .subscribe({
        next: (empresa) => this.preencherEmpresa(empresa),
        error: (erro: HttpErrorResponse) => this.dicaCnpj.set(mensagemDeConsulta(erro, 'CNPJ')),
      });
  }

  protected salvar(): void {
    this.enviado.set(true);
    if (this.form.invalid || this.salvando()) {
      return;
    }

    const valores = this.form.getRawValue();
    const dados = {
      razaoSocial: valores.razaoSocial.trim(),
      cnpj: valores.cnpj,
      email: valores.email.trim() || null,
      telefone: valores.telefone,
      ...dadosEndereco(this.form.controls.endereco),
    };
    const fornecedor = this.fornecedor();
    const requisicao = fornecedor
      ? this.fornecedorService.atualizar(fornecedor.id, { ...dados, status: valores.status })
      : this.fornecedorService.criar(dados);

    this.salvando.set(true);
    requisicao.pipe(finalize(() => this.salvando.set(false))).subscribe({
      next: (salvo) => {
        this.toast.mostrar(fornecedor ? 'Fornecedor atualizado com sucesso.' : 'Fornecedor cadastrado com sucesso.');
        this.salvo.emit(salvo);
      },
      error: (erro: HttpErrorResponse) => this.tratarErro(erro),
    });
  }

  private preencherEmpresa(empresa: Empresa): void {
    const atual = this.form.getRawValue();
    this.form.patchValue(
      {
        razaoSocial: empresa.razaoSocial ?? atual.razaoSocial,
        email: empresa.email?.toLowerCase() ?? atual.email,
        telefone: empresa.telefone ? limpar(empresa.telefone, 'telefone') : atual.telefone,
      },
      { emitEvent: false },
    );
    preencherEnderecoDaEmpresa(this.form.controls.endereco, empresa);
    this.errosServidor.set({});
    this.erroGeral.set(null);
    this.dicaCnpj.set('Dados preenchidos pela consulta do CNPJ. Confira antes de salvar.');
  }

  private tratarErro(erro: HttpErrorResponse): void {
    const campos = errosDeCampo(erro);
    const mensagem = mensagemDeErro(erro);
    if (erro.status === 409 && ((erro.error as ErroApi | null)?.error ?? '').includes('CNPJ')) {
      campos['cnpj'] = mensagem;
    }
    this.errosServidor.set(campos);
    this.erroGeral.set(Object.keys(campos).length > 0 ? null : mensagem);
  }
}

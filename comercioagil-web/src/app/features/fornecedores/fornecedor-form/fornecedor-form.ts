import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, OnInit, computed, inject, input, output, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { EMPTY, catchError, distinctUntilChanged, filter, finalize, switchMap, tap } from 'rxjs';
import { ErroApi, Status } from '../../../core/models/api.model';
import { Empresa } from '../../../core/models/empresa.model';
import { Endereco } from '../../../core/models/endereco.model';
import { Fornecedor } from '../../../core/models/fornecedor.model';
import { EmpresaService } from '../../../core/services/empresa.service';
import { EnderecoService } from '../../../core/services/endereco.service';
import { FornecedorService } from '../../../core/services/fornecedor.service';
import { ToastService } from '../../../core/services/toast.service';
import { errosDeCampo, mensagemDeErro } from '../../../core/utils/erro-api';
import { Botao } from '../../../shared/components/botao/botao';
import { Campo } from '../../../shared/components/campo/campo';
import { Modal } from '../../../shared/components/modal/modal';
import { MascaraDirective } from '../../../shared/directives/mascara.directive';
import { limpar } from '../../../shared/utils/mascara';
import { UFS } from '../../../shared/utils/uf';
import { cnpjValido, validadorCnpj } from '../../../shared/validators/cnpj.validator';

type CampoFornecedor =
  | 'razaoSocial'
  | 'cnpj'
  | 'email'
  | 'telefone'
  | 'cep'
  | 'logradouro'
  | 'numero'
  | 'complemento'
  | 'bairro'
  | 'cidade'
  | 'uf';

const DICA_CEP = 'O endereço é preenchido automaticamente pelo CEP.';

@Component({
  imports: [Botao, Campo, DatePipe, MascaraDirective, Modal, ReactiveFormsModule],
  selector: 'app-fornecedor-form',
  styleUrl: './fornecedor-form.scss',
  templateUrl: './fornecedor-form.html',
})
export class FornecedorForm implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly fornecedorService = inject(FornecedorService);
  private readonly enderecoService = inject(EnderecoService);
  private readonly empresaService = inject(EmpresaService);
  private readonly toast = inject(ToastService);
  private readonly destroyRef = inject(DestroyRef);

  readonly fornecedor = input<Fornecedor | null>(null);
  readonly salvo = output<Fornecedor>();
  readonly fechar = output<void>();

  protected readonly ufs = UFS;
  protected readonly edicao = computed(() => this.fornecedor() !== null);

  protected readonly form = this.fb.group({
    razaoSocial: this.fb.nonNullable.control('', [Validators.required, Validators.maxLength(150)]),
    cnpj: this.fb.nonNullable.control('', [Validators.required, validadorCnpj]),
    email: this.fb.nonNullable.control('', [Validators.email, Validators.maxLength(150)]),
    telefone: this.fb.nonNullable.control('', [Validators.required, Validators.minLength(10)]),
    cep: this.fb.nonNullable.control('', [Validators.required, Validators.minLength(8)]),
    logradouro: this.fb.nonNullable.control('', [Validators.required, Validators.maxLength(150)]),
    numero: this.fb.nonNullable.control('', [Validators.required, Validators.maxLength(20)]),
    complemento: this.fb.nonNullable.control('', Validators.maxLength(100)),
    bairro: this.fb.nonNullable.control('', [Validators.required, Validators.maxLength(100)]),
    cidade: this.fb.nonNullable.control('', [Validators.required, Validators.maxLength(100)]),
    uf: this.fb.nonNullable.control('', Validators.required),
    status: this.fb.nonNullable.control<Status>('ATIVO'),
  });

  protected readonly enviado = signal(false);
  protected readonly salvando = signal(false);
  protected readonly erroGeral = signal<string | null>(null);
  private readonly errosServidor = signal<Record<string, string>>({});

  protected readonly consultandoCep = signal(false);
  protected readonly dicaCep = signal(DICA_CEP);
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
        complemento: fornecedor.complemento ?? '',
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

    this.form.controls.cep.valueChanges
      .pipe(
        distinctUntilChanged(),
        tap(() => this.dicaCep.set(DICA_CEP)),
        filter((cep) => cep.length === 8),
        tap(() => this.consultandoCep.set(true)),
        switchMap((cep) =>
          this.enderecoService.buscarPorCep(cep).pipe(
            catchError((erro: HttpErrorResponse) => {
              this.dicaCep.set(this.mensagemDeConsulta(erro, 'CEP'));
              return EMPTY;
            }),
            finalize(() => this.consultandoCep.set(false)),
          ),
        ),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe((endereco) => this.preencherEndereco(endereco));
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
        return campo === 'cep' ? 'Informe os 8 dígitos do CEP.' : 'Informe o telefone com DDD.';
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
        error: (erro: HttpErrorResponse) => this.dicaCnpj.set(this.mensagemDeConsulta(erro, 'CNPJ')),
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
      cep: valores.cep,
      logradouro: valores.logradouro.trim(),
      numero: valores.numero.trim(),
      complemento: valores.complemento.trim() || null,
      bairro: valores.bairro.trim(),
      cidade: valores.cidade.trim(),
      uf: valores.uf,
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

  private preencherEndereco(endereco: Endereco): void {
    this.form.patchValue({
      logradouro: endereco.logradouro ?? this.form.controls.logradouro.value,
      bairro: endereco.bairro ?? this.form.controls.bairro.value,
      cidade: endereco.cidade ?? this.form.controls.cidade.value,
      uf: endereco.uf ?? this.form.controls.uf.value,
    });
    this.dicaCep.set('Endereço preenchido pelo CEP. Confira e informe o número.');
  }

  private preencherEmpresa(empresa: Empresa): void {
    const atual = this.form.getRawValue();
    this.form.patchValue(
      {
        razaoSocial: empresa.razaoSocial ?? atual.razaoSocial,
        email: empresa.email?.toLowerCase() ?? atual.email,
        telefone: empresa.telefone ? limpar(empresa.telefone, 'telefone') : atual.telefone,
        cep: empresa.cep ? limpar(empresa.cep, 'cep') : atual.cep,
        logradouro: empresa.logradouro ?? atual.logradouro,
        numero: empresa.numero ?? atual.numero,
        complemento: empresa.complemento ?? atual.complemento,
        bairro: empresa.bairro ?? atual.bairro,
        cidade: empresa.cidade ?? atual.cidade,
        uf: empresa.uf?.toUpperCase() ?? atual.uf,
      },
      { emitEvent: false },
    );
    this.errosServidor.set({});
    this.erroGeral.set(null);
    this.dicaCep.set(DICA_CEP);
    this.dicaCnpj.set('Dados preenchidos pela consulta do CNPJ. Confira antes de salvar.');
  }

  private mensagemDeConsulta(erro: HttpErrorResponse, documento: 'CEP' | 'CNPJ'): string {
    if (erro.status === 404) {
      return `${documento} não encontrado na consulta. Preencha os dados manualmente.`;
    }
    if (erro.status === 400) {
      return (erro.error as ErroApi | null)?.error ?? `${documento} inválido.`;
    }
    return `Não foi possível consultar o ${documento} agora. Preencha os dados manualmente.`;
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

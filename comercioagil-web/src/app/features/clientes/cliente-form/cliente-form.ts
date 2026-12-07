import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, OnInit, computed, inject, input, output, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, ValidatorFn, Validators } from '@angular/forms';
import { finalize } from 'rxjs';
import { ErroApi, Status } from '../../../core/models/api.model';
import { ClientType, Cliente } from '../../../core/models/cliente.model';
import { Empresa } from '../../../core/models/empresa.model';
import { ClienteService } from '../../../core/services/cliente.service';
import { EmpresaService } from '../../../core/services/empresa.service';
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
import { OpcaoSegmentado, Segmentado } from '../../../shared/components/segmentado/segmentado';
import { MascaraDirective } from '../../../shared/directives/mascara.directive';
import { mensagemDeConsulta, preencherEnderecoDaEmpresa } from '../../../shared/utils/consulta-externa';
import { limpar } from '../../../shared/utils/mascara';
import { cnpjValido, validadorCnpj } from '../../../shared/validators/cnpj.validator';
import { validadorCpf } from '../../../shared/validators/cpf.validator';
import { validadorObrigatorio } from '../../../shared/validators/obrigatorio.validator';

type CampoCliente = 'nome' | 'documento' | 'email' | 'telefone';

const VALIDADOR_DOCUMENTO: Record<ClientType, ValidatorFn> = {
  PESSOA_FISICA: validadorCpf,
  PESSOA_JURIDICA: validadorCnpj,
};

@Component({
  imports: [Botao, Campo, CamposEndereco, DatePipe, MascaraDirective, Modal, ReactiveFormsModule, Segmentado],
  selector: 'app-cliente-form',
  styleUrl: './cliente-form.scss',
  templateUrl: './cliente-form.html',
})
export class ClienteForm implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly clienteService = inject(ClienteService);
  private readonly empresaService = inject(EmpresaService);
  private readonly toast = inject(ToastService);
  private readonly destroyRef = inject(DestroyRef);

  readonly cliente = input<Cliente | null>(null);
  readonly salvo = output<Cliente>();
  readonly fechar = output<void>();

  protected readonly edicao = computed(() => this.cliente() !== null);
  protected readonly opcoesTipo: OpcaoSegmentado<ClientType>[] = [
    { rotulo: 'Pessoa física', valor: 'PESSOA_FISICA', icone: 'bi-person' },
    { rotulo: 'Pessoa jurídica', valor: 'PESSOA_JURIDICA', icone: 'bi-building' },
  ];

  protected readonly form = this.fb.group({
    tipo: this.fb.nonNullable.control<ClientType>('PESSOA_FISICA'),
    nome: this.fb.nonNullable.control('', [validadorObrigatorio, Validators.maxLength(150)]),
    documento: this.fb.nonNullable.control('', [Validators.required, validadorCpf]),
    email: this.fb.nonNullable.control('', [Validators.email, Validators.maxLength(150)]),
    telefone: this.fb.nonNullable.control('', [Validators.required, Validators.minLength(10)]),
    status: this.fb.nonNullable.control<Status>('ATIVO'),
    endereco: grupoEndereco(this.fb),
  });

  protected readonly tipo = signal<ClientType>('PESSOA_FISICA');
  protected readonly juridica = computed(() => this.tipo() === 'PESSOA_JURIDICA');

  protected readonly enviado = signal(false);
  protected readonly salvando = signal(false);
  protected readonly erroGeral = signal<string | null>(null);
  protected readonly errosServidor = signal<Record<string, string>>({});

  protected readonly consultandoCnpj = signal(false);
  protected readonly dicaCnpj = signal<string | null>(null);
  private readonly documentoAtual = signal('');
  protected readonly podeConsultarCnpj = computed(() => this.juridica() && cnpjValido(this.documentoAtual()));

  ngOnInit(): void {
    const cliente = this.cliente();
    if (cliente) {
      this.form.patchValue({
        ...cliente,
        email: cliente.email ?? '',
        endereco: { ...cliente, complemento: cliente.complemento ?? '' },
      });
      this.aplicarTipo(cliente.tipo);
      this.documentoAtual.set(cliente.documento);
    }

    this.form.valueChanges.pipe(takeUntilDestroyed(this.destroyRef)).subscribe(() => {
      this.errosServidor.set({});
      this.erroGeral.set(null);
    });

    this.form.controls.tipo.valueChanges.pipe(takeUntilDestroyed(this.destroyRef)).subscribe((tipo) => {
      this.aplicarTipo(tipo);
      this.form.controls.documento.setValue('');
    });

    this.form.controls.documento.valueChanges.pipe(takeUntilDestroyed(this.destroyRef)).subscribe((documento) => {
      this.documentoAtual.set(documento);
      this.dicaCnpj.set(null);
    });
  }

  protected erro(campo: CampoCliente): string | null {
    const controle = this.form.controls[campo];
    if (this.enviado()) {
      if (controle.hasError('required')) {
        return 'Campo obrigatório.';
      }
      if (controle.hasError('cpf')) {
        return 'CPF inválido.';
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
      .buscarPorCnpj(this.documentoAtual())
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
      nome: valores.nome.trim(),
      tipo: valores.tipo,
      documento: valores.documento,
      email: valores.email.trim() || null,
      telefone: valores.telefone,
      ...dadosEndereco(this.form.controls.endereco),
    };
    const cliente = this.cliente();
    const requisicao = cliente
      ? this.clienteService.atualizar(cliente.id, { ...dados, status: valores.status })
      : this.clienteService.criar(dados);

    this.salvando.set(true);
    requisicao.pipe(finalize(() => this.salvando.set(false))).subscribe({
      next: (salvo) => {
        this.toast.mostrar(cliente ? 'Cliente atualizado com sucesso.' : 'Cliente cadastrado com sucesso.');
        this.salvo.emit(salvo);
      },
      error: (erro: HttpErrorResponse) => this.tratarErro(erro),
    });
  }

  private aplicarTipo(tipo: ClientType): void {
    this.tipo.set(tipo);
    this.form.controls.documento.setValidators([Validators.required, VALIDADOR_DOCUMENTO[tipo]]);
    this.form.controls.documento.updateValueAndValidity({ emitEvent: false });
    this.dicaCnpj.set(null);
  }

  private preencherEmpresa(empresa: Empresa): void {
    const atual = this.form.getRawValue();
    this.form.patchValue(
      {
        nome: empresa.razaoSocial ?? atual.nome,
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
    const { cpf, cnpj, ...campos } = errosDeCampo(erro);
    const mensagem = mensagemDeErro(erro);
    if (cpf || cnpj) {
      campos['documento'] = cpf ?? cnpj;
    }
    if (erro.status === 409 && ((erro.error as ErroApi | null)?.error ?? '').includes('Documento')) {
      campos['documento'] = mensagem;
    }
    this.errosServidor.set(campos);
    this.erroGeral.set(Object.keys(campos).length > 0 ? null : mensagem);
  }
}

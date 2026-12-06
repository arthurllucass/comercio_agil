import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, OnInit, computed, inject, input, output, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';
import { Status } from '../../../core/models/api.model';
import { Categoria } from '../../../core/models/categoria.model';
import { Servico } from '../../../core/models/servico.model';
import { ServicoService } from '../../../core/services/servico.service';
import { ToastService } from '../../../core/services/toast.service';
import { errosDeCampo, mensagemDeErro } from '../../../core/utils/erro-api';
import { Botao } from '../../../shared/components/botao/botao';
import { Campo } from '../../../shared/components/campo/campo';
import { CampoMoeda } from '../../../shared/components/campo-moeda/campo-moeda';
import { Modal } from '../../../shared/components/modal/modal';

type CampoServico = 'nome' | 'categoriaId' | 'preco' | 'descricao';

@Component({
  imports: [Botao, Campo, CampoMoeda, DatePipe, Modal, ReactiveFormsModule],
  selector: 'app-servico-form',
  styleUrl: './servico-form.scss',
  templateUrl: './servico-form.html',
})
export class ServicoForm implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly servicoService = inject(ServicoService);
  private readonly toast = inject(ToastService);
  private readonly destroyRef = inject(DestroyRef);

  readonly servico = input<Servico | null>(null);
  readonly categorias = input.required<Categoria[]>();
  readonly salvo = output<Servico>();
  readonly fechar = output<void>();

  protected readonly edicao = computed(() => this.servico() !== null);

  protected readonly opcoesCategoria = computed(() => {
    const ativas = this.categorias()
      .filter((categoria) => categoria.status === 'ATIVO')
      .map((categoria) => ({ id: categoria.id, rotulo: categoria.nome }));
    const atual = this.servico();
    if (atual && !ativas.some((opcao) => opcao.id === atual.categoriaId)) {
      return [{ id: atual.categoriaId, rotulo: `${atual.categoriaNome} (inativa)` }, ...ativas];
    }
    return ativas;
  });

  protected readonly form = this.fb.group({
    nome: this.fb.nonNullable.control('', [Validators.required, Validators.maxLength(150)]),
    categoriaId: this.fb.control<number | null>(null, Validators.required),
    preco: this.fb.control<number | null>(null, [Validators.required, Validators.min(0)]),
    status: this.fb.nonNullable.control<Status>('ATIVO'),
    descricao: this.fb.nonNullable.control('', [Validators.required, Validators.maxLength(1000)]),
  });

  protected readonly enviado = signal(false);
  protected readonly salvando = signal(false);
  protected readonly erroGeral = signal<string | null>(null);
  private readonly errosServidor = signal<Record<string, string>>({});

  ngOnInit(): void {
    const servico = this.servico();
    if (servico) {
      this.form.setValue({
        nome: servico.nome,
        categoriaId: servico.categoriaId,
        preco: servico.preco,
        status: servico.status,
        descricao: servico.descricao,
      });
    }
    this.form.valueChanges.pipe(takeUntilDestroyed(this.destroyRef)).subscribe(() => {
      this.errosServidor.set({});
      this.erroGeral.set(null);
    });
  }

  protected erro(campo: CampoServico): string | null {
    const controle = this.form.controls[campo];
    if (this.enviado() && controle.hasError('required')) {
      return 'Campo obrigatório.';
    }
    if (this.enviado() && controle.hasError('maxlength')) {
      return `Use no máximo ${controle.getError('maxlength').requiredLength} caracteres.`;
    }
    return this.errosServidor()[campo] ?? null;
  }

  protected salvar(): void {
    this.enviado.set(true);
    if (this.form.invalid || this.salvando()) {
      return;
    }

    const valores = this.form.getRawValue();
    const dados = {
      nome: valores.nome.trim(),
      descricao: valores.descricao.trim(),
      preco: valores.preco as number,
      categoriaId: valores.categoriaId as number,
    };
    const servico = this.servico();
    const requisicao = servico
      ? this.servicoService.atualizar(servico.id, { ...dados, status: valores.status })
      : this.servicoService.criar(dados);

    this.salvando.set(true);
    requisicao.pipe(finalize(() => this.salvando.set(false))).subscribe({
      next: (salvo) => {
        this.toast.mostrar(servico ? 'Serviço atualizado com sucesso.' : 'Serviço cadastrado com sucesso.');
        this.salvo.emit(salvo);
      },
      error: (erro: HttpErrorResponse) => {
        const campos = errosDeCampo(erro);
        this.errosServidor.set(campos);
        this.erroGeral.set(Object.keys(campos).length > 0 ? null : mensagemDeErro(erro));
      },
    });
  }
}

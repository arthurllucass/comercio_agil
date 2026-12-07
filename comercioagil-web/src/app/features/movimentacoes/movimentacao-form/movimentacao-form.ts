import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, OnInit, computed, effect, inject, input, output, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';
import { Fornecedor } from '../../../core/models/fornecedor.model';
import { MovementType, MovimentacaoEstoque } from '../../../core/models/movimentacao-estoque.model';
import { Produto } from '../../../core/models/produto.model';
import { AuthService } from '../../../core/services/auth.service';
import { MovimentacaoEstoqueService } from '../../../core/services/movimentacao-estoque.service';
import { ToastService } from '../../../core/services/toast.service';
import { errosDeCampo, mensagemDeErro } from '../../../core/utils/erro-api';
import { BotaoIcone } from '../../../shared/components/botao-icone/botao-icone';
import { Campo } from '../../../shared/components/campo/campo';
import { OpcaoSegmentado, Segmentado } from '../../../shared/components/segmentado/segmentado';
import { identificadorCurto, situacaoEstoque } from '../../../shared/utils/estoque';

type CampoMovimentacao = 'produtoId' | 'quantidade' | 'fornecedorId';

const INTEIRO = /^\d+$/;

@Component({
  imports: [BotaoIcone, Campo, ReactiveFormsModule, Segmentado],
  selector: 'app-movimentacao-form',
  styleUrl: './movimentacao-form.scss',
  templateUrl: './movimentacao-form.html',
  host: {
    '(document:keydown.escape)': 'fechar.emit()',
  },
})
export class MovimentacaoForm implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly movimentacaoService = inject(MovimentacaoEstoqueService);
  private readonly authService = inject(AuthService);
  private readonly toast = inject(ToastService);
  private readonly destroyRef = inject(DestroyRef);

  readonly produtos = input.required<Produto[]>();
  readonly fornecedores = input.required<Fornecedor[]>();
  readonly produtoInicial = input<number | null>(null);
  readonly tipoInicial = input<MovementType>('ENTRADA');
  readonly salvo = output<MovimentacaoEstoque>();
  readonly fechar = output<void>();

  protected readonly opcoesTipo: OpcaoSegmentado<MovementType>[] = [
    { rotulo: 'Entrada', valor: 'ENTRADA', icone: 'bi-arrow-down-left' },
    { rotulo: 'Saída', valor: 'SAIDA', icone: 'bi-arrow-up-right' },
  ];
  protected readonly identificadorCurto = identificadorCurto;
  protected readonly responsavel = computed(() => this.authService.usuario()?.sub ?? '');

  protected readonly form = this.fb.group({
    tipo: this.fb.nonNullable.control<MovementType>('ENTRADA'),
    produtoId: this.fb.control<number | null>(null, Validators.required),
    quantidade: this.fb.control<number | null>(null, [
      Validators.required,
      Validators.min(1),
      Validators.pattern(INTEIRO),
    ]),
    fornecedorId: this.fb.control<number | null>(null),
  });

  private readonly tipo = signal<MovementType>('ENTRADA');
  private readonly produtoId = signal<number | null>(null);
  private readonly quantidade = signal<number | null>(null);

  protected readonly produto = computed(
    () => this.produtos().find((produto) => produto.id === this.produtoId()) ?? null,
  );

  protected readonly quantidadeValida = computed(() => {
    const quantidade = this.quantidade();
    return quantidade !== null && Number.isInteger(quantidade) && quantidade > 0 ? quantidade : 0;
  });

  protected readonly saldoInsuficiente = computed(() => {
    const produto = this.produto();
    return !!produto && this.tipo() === 'SAIDA' && this.quantidadeValida() > produto.quantidadeEstoque;
  });

  protected readonly estoqueApos = computed(() => {
    const produto = this.produto();
    if (!produto) {
      return null;
    }
    const sinal = this.tipo() === 'ENTRADA' ? 1 : -1;
    return produto.quantidadeEstoque + sinal * this.quantidadeValida();
  });

  protected readonly situacaoApos = computed(() => {
    const produto = this.produto();
    const apos = this.estoqueApos();
    if (!produto || apos === null || apos < 0) {
      return null;
    }
    return situacaoEstoque(apos, produto.estoqueMinimo);
  });

  protected readonly enviado = signal(false);
  protected readonly salvando = signal(false);
  protected readonly erroGeral = signal<string | null>(null);
  private readonly errosServidor = signal<Record<string, string>>({});

  constructor() {
    effect(() => {
      const lista = this.produtos();
      const controle = this.form.controls.produtoId;
      if (controle.value === null && lista.length > 0) {
        const inicial = lista.find((produto) => produto.id === this.produtoInicial()) ?? lista[0];
        controle.setValue(inicial.id);
      }
    });
  }

  ngOnInit(): void {
    this.form.valueChanges.pipe(takeUntilDestroyed(this.destroyRef)).subscribe((valores) => {
      this.tipo.set(valores.tipo ?? 'ENTRADA');
      this.produtoId.set(valores.produtoId ?? null);
      this.quantidade.set(valores.quantidade ?? null);
      this.errosServidor.set({});
      this.erroGeral.set(null);
    });
    this.form.controls.tipo.setValue(this.tipoInicial());
  }

  protected erro(campo: CampoMovimentacao): string | null {
    const controle = this.form.controls[campo];
    if (this.enviado()) {
      if (controle.hasError('required')) {
        return 'Campo obrigatório.';
      }
      if (controle.hasError('min')) {
        return 'A quantidade deve ser maior que zero.';
      }
      if (controle.hasError('pattern')) {
        return 'Informe um número inteiro.';
      }
    }
    if (campo === 'quantidade' && this.saldoInsuficiente()) {
      return `Saldo insuficiente. Estoque atual: ${this.produto()?.quantidadeEstoque} un.`;
    }
    return this.errosServidor()[campo] ?? null;
  }

  protected navegar(passo: number): void {
    const lista = this.produtos();
    if (lista.length === 0) {
      return;
    }
    const atual = lista.findIndex((produto) => produto.id === this.produtoId());
    const proximo = atual === -1 ? (passo > 0 ? 0 : lista.length - 1) : (atual + passo + lista.length) % lista.length;
    this.form.controls.produtoId.setValue(lista[proximo].id);
  }

  protected salvar(): void {
    this.enviado.set(true);
    if (this.form.invalid || this.saldoInsuficiente() || this.salvando()) {
      return;
    }

    const valores = this.form.getRawValue();
    this.salvando.set(true);
    this.movimentacaoService
      .registrar({
        tipo: valores.tipo,
        produtoId: valores.produtoId as number,
        quantidade: valores.quantidade as number,
        fornecedorId: valores.fornecedorId,
      })
      .pipe(finalize(() => this.salvando.set(false)))
      .subscribe({
        next: (salva) => {
          this.toast.mostrar('Movimentação registrada com sucesso.');
          this.salvo.emit(salva);
        },
        error: (erro: HttpErrorResponse) => {
          const campos = errosDeCampo(erro);
          this.errosServidor.set(campos);
          this.erroGeral.set(Object.keys(campos).length > 0 ? null : mensagemDeErro(erro));
        },
      });
  }
}

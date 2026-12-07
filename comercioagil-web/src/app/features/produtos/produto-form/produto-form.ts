import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, OnInit, computed, inject, input, output, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';
import { Status } from '../../../core/models/api.model';
import { Categoria } from '../../../core/models/categoria.model';
import { Produto } from '../../../core/models/produto.model';
import { MovimentacaoEstoqueService } from '../../../core/services/movimentacao-estoque.service';
import { ProdutoService } from '../../../core/services/produto.service';
import { ToastService } from '../../../core/services/toast.service';
import { errosDeCampo, mensagemDeErro } from '../../../core/utils/erro-api';
import { Botao } from '../../../shared/components/botao/botao';
import { Campo } from '../../../shared/components/campo/campo';
import { CampoMoeda } from '../../../shared/components/campo-moeda/campo-moeda';
import { Modal } from '../../../shared/components/modal/modal';

type CampoProduto = 'nome' | 'categoriaId' | 'preco' | 'quantidadeEstoque' | 'estoqueMinimo' | 'descricao';

const INTEIRO = /^\d+$/;

@Component({
  imports: [Botao, Campo, CampoMoeda, DatePipe, Modal, ReactiveFormsModule],
  selector: 'app-produto-form',
  styleUrl: './produto-form.scss',
  templateUrl: './produto-form.html',
})
export class ProdutoForm implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly produtoService = inject(ProdutoService);
  private readonly movimentacaoService = inject(MovimentacaoEstoqueService);
  private readonly toast = inject(ToastService);
  private readonly destroyRef = inject(DestroyRef);

  readonly produto = input<Produto | null>(null);
  readonly categorias = input.required<Categoria[]>();
  readonly salvo = output<Produto>();
  readonly fechar = output<void>();

  protected readonly edicao = computed(() => this.produto() !== null);

  protected readonly opcoesCategoria = computed(() => {
    const ativas = this.categorias()
      .filter((categoria) => categoria.status === 'ATIVO')
      .map((categoria) => ({ id: categoria.id, rotulo: categoria.nome }));
    const atual = this.produto();
    if (atual && !ativas.some((opcao) => opcao.id === atual.categoriaId)) {
      const nome = this.categorias().find((categoria) => categoria.id === atual.categoriaId)?.nome ?? 'Categoria atual';
      return [{ id: atual.categoriaId, rotulo: `${nome} (inativa)` }, ...ativas];
    }
    return ativas;
  });

  protected readonly form = this.fb.group({
    nome: this.fb.nonNullable.control('', [Validators.required, Validators.maxLength(150)]),
    categoriaId: this.fb.control<number | null>(null, Validators.required),
    preco: this.fb.control<number | null>(null, [Validators.required, Validators.min(0)]),
    quantidadeEstoque: this.fb.control<number | null>(null, [Validators.min(0), Validators.pattern(INTEIRO)]),
    estoqueMinimo: this.fb.control<number | null>(null, [
      Validators.required,
      Validators.min(0),
      Validators.pattern(INTEIRO),
    ]),
    status: this.fb.nonNullable.control<Status>('ATIVO'),
    descricao: this.fb.nonNullable.control('', [Validators.required, Validators.maxLength(1000)]),
  });

  protected readonly enviado = signal(false);
  protected readonly salvando = signal(false);
  protected readonly erroGeral = signal<string | null>(null);
  protected readonly estoqueBloqueado = signal(false);
  private readonly errosServidor = signal<Record<string, string>>({});

  ngOnInit(): void {
    const produto = this.produto();
    if (produto) {
      this.form.setValue({
        nome: produto.nome,
        categoriaId: produto.categoriaId,
        preco: produto.preco,
        quantidadeEstoque: produto.quantidadeEstoque,
        estoqueMinimo: produto.estoqueMinimo,
        status: produto.status,
        descricao: produto.descricao,
      });
      this.form.controls.quantidadeEstoque.addValidators(Validators.required);
      this.verificarMovimentacoes(produto.id);
    }
    this.form.valueChanges.pipe(takeUntilDestroyed(this.destroyRef)).subscribe(() => {
      this.errosServidor.set({});
      this.erroGeral.set(null);
    });
  }

  protected erro(campo: CampoProduto): string | null {
    const controle = this.form.controls[campo];
    if (this.enviado()) {
      if (controle.hasError('required')) {
        return 'Campo obrigatório.';
      }
      if (controle.hasError('min')) {
        return 'O valor não pode ser negativo.';
      }
      if (controle.hasError('pattern')) {
        return 'Informe um número inteiro.';
      }
      if (controle.hasError('maxlength')) {
        return `Use no máximo ${controle.getError('maxlength').requiredLength} caracteres.`;
      }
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
      quantidadeEstoque: valores.quantidadeEstoque ?? 0,
      estoqueMinimo: valores.estoqueMinimo as number,
      categoriaId: valores.categoriaId as number,
    };
    const produto = this.produto();
    const requisicao = produto
      ? this.produtoService.atualizar(produto.id, { ...dados, status: valores.status })
      : this.produtoService.criar(dados);

    this.salvando.set(true);
    requisicao.pipe(finalize(() => this.salvando.set(false))).subscribe({
      next: (salvo) => {
        this.toast.mostrar(produto ? 'Produto atualizado com sucesso.' : 'Produto cadastrado com sucesso.');
        this.salvo.emit(salvo);
      },
      error: (erro: HttpErrorResponse) => {
        const campos = errosDeCampo(erro);
        if (erro.status === 409) {
          campos['nome'] = mensagemDeErro(erro);
        }
        this.errosServidor.set(campos);
        this.erroGeral.set(Object.keys(campos).length > 0 ? null : mensagemDeErro(erro));
      },
    });
  }

  private verificarMovimentacoes(produtoId: number): void {
    const controle = this.form.controls.quantidadeEstoque;
    controle.disable({ emitEvent: false });
    this.movimentacaoService
      .listar({ produtoId }, 0, 1)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (pagina) => {
          const possui = pagina.page.totalElements > 0;
          this.estoqueBloqueado.set(possui);
          if (!possui) {
            controle.enable({ emitEvent: false });
          }
        },
        error: () => controle.enable({ emitEvent: false }),
      });
  }
}

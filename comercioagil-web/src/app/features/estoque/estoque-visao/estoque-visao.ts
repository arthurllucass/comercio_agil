import { CurrencyPipe } from '@angular/common';
import { Component, computed, inject, linkedSignal, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { of, throwError } from 'rxjs';
import { MovementType } from '../../../core/models/movimentacao-estoque.model';
import { Produto } from '../../../core/models/produto.model';
import { CategoriaService } from '../../../core/services/categoria.service';
import { FornecedorService } from '../../../core/services/fornecedor.service';
import { ProdutoService } from '../../../core/services/produto.service';
import { paginarLocal } from '../../../core/utils/paginacao';
import { AbasNavegacao } from '../../../shared/components/abas-navegacao/abas-navegacao';
import { BarraProgresso } from '../../../shared/components/barra-progresso/barra-progresso';
import { BlocoIcone } from '../../../shared/components/bloco-icone/bloco-icone';
import { Botao } from '../../../shared/components/botao/botao';
import { BotaoIcone } from '../../../shared/components/botao-icone/botao-icone';
import { CampoBusca } from '../../../shared/components/campo-busca/campo-busca';
import { Filtro, OpcaoFiltro } from '../../../shared/components/filtro/filtro';
import { Kpi } from '../../../shared/components/kpi/kpi';
import { LinhaTabela } from '../../../shared/components/tabela/linha-tabela';
import { ColunaTabela, Tabela } from '../../../shared/components/tabela/tabela';
import { SituacaoEstoque, identificadorCurto, situacaoEstoque } from '../../../shared/utils/estoque';
import { MovimentacaoForm } from '../../movimentacoes/movimentacao-form/movimentacao-form';
import { ProdutoDetalhe } from '../../produtos/produto-detalhe/produto-detalhe';
import { ABAS_ESTOQUE } from '../abas-estoque';

type FiltroSituacaoEstoque = 'NORMAL' | 'BAIXO' | 'SEM_ESTOQUE';

interface LinhaEstoque {
  produto: Produto;
  categoria: string;
  situacao: SituacaoEstoque;
  chave: FiltroSituacaoEstoque;
  nivel: number;
  valor: number;
}

const CHAVE_POR_TOM: Record<string, FiltroSituacaoEstoque> = {
  danger: 'SEM_ESTOQUE',
  warning: 'BAIXO',
  success: 'NORMAL',
};

function razao(produto: Produto): number {
  if (produto.quantidadeEstoque === 0) {
    return 0;
  }
  return produto.estoqueMinimo === 0 ? Number.POSITIVE_INFINITY : produto.quantidadeEstoque / produto.estoqueMinimo;
}

function normalizar(texto: string): string {
  return texto.normalize('NFD').replace(/[̀-ͯ]/g, '').toLowerCase();
}

@Component({
  imports: [
    AbasNavegacao,
    BarraProgresso,
    BlocoIcone,
    Botao,
    BotaoIcone,
    CampoBusca,
    CurrencyPipe,
    Filtro,
    Kpi,
    LinhaTabela,
    MovimentacaoForm,
    ProdutoDetalhe,
    Tabela,
  ],
  selector: 'app-estoque-visao',
  styleUrl: './estoque-visao.scss',
  templateUrl: './estoque-visao.html',
})
export class EstoqueVisao {
  private readonly produtoService = inject(ProdutoService);
  private readonly categoriaService = inject(CategoriaService);
  private readonly fornecedorService = inject(FornecedorService);

  protected readonly abasEstoque = ABAS_ESTOQUE;
  protected readonly identificadorCurto = identificadorCurto;
  protected readonly colunas: ColunaTabela[] = [
    { rotulo: 'Produto' },
    { rotulo: 'Categoria', largura: '15%' },
    { rotulo: 'Quantidade atual', largura: '190px' },
    { rotulo: 'Mínimo', largura: '90px', centralizada: true },
    { rotulo: 'Valor em estoque', largura: '170px', direita: true },
  ];
  protected readonly opcoesSituacao: OpcaoFiltro<FiltroSituacaoEstoque>[] = [
    { rotulo: 'Normal', valor: 'NORMAL' },
    { rotulo: 'Estoque baixo', valor: 'BAIXO' },
    { rotulo: 'Sem estoque', valor: 'SEM_ESTOQUE' },
  ];

  protected readonly produtos = rxResource({
    stream: () => this.produtoService.listarTodos({ status: 'ATIVO' }),
  });

  protected readonly categorias = rxResource({
    stream: () => this.categoriaService.listarTodas({ tipo: 'PRODUTO' }),
  });

  private readonly nomesCategoria = computed(
    () => new Map((this.categorias.value() ?? []).map((categoria) => [categoria.id, categoria.nome])),
  );

  private readonly linhas = computed<LinhaEstoque[]>(() =>
    (this.produtos.value() ?? [])
      .map((produto) => {
        const situacao = situacaoEstoque(produto.quantidadeEstoque, produto.estoqueMinimo);
        const referencia = produto.estoqueMinimo * 2;
        return {
          produto,
          categoria: this.nomesCategoria().get(produto.categoriaId) ?? '—',
          situacao,
          chave: CHAVE_POR_TOM[situacao.tom],
          nivel: referencia === 0 ? 100 : Math.max(3, (produto.quantidadeEstoque / referencia) * 100),
          valor: produto.preco * produto.quantidadeEstoque,
        };
      })
      .sort((a, b) => razao(a.produto) - razao(b.produto) || a.produto.nome.localeCompare(b.produto.nome)),
  );

  protected readonly indicadores = computed(() => {
    const linhas = this.linhas();
    return {
      ativos: linhas.length,
      categorias: new Set(linhas.map((linha) => linha.produto.categoriaId)).size,
      unidades: linhas.reduce((total, linha) => total + linha.produto.quantidadeEstoque, 0),
      valor: linhas.reduce((total, linha) => total + linha.valor, 0),
      baixo: linhas.filter((linha) => linha.chave === 'BAIXO').length,
      semEstoque: linhas.filter((linha) => linha.chave === 'SEM_ESTOQUE').length,
    };
  });

  protected readonly opcoesCategoria = computed<OpcaoFiltro<number>[]>(() => {
    const usadas = new Set(this.linhas().map((linha) => linha.produto.categoriaId));
    return (this.categorias.value() ?? [])
      .filter((categoria) => usadas.has(categoria.id))
      .map((categoria) => ({ rotulo: categoria.nome, valor: categoria.id }));
  });

  protected readonly busca = signal('');
  protected readonly situacao = signal<FiltroSituacaoEstoque | undefined>(undefined);
  protected readonly categoriaId = signal<number | undefined>(undefined);
  protected readonly tamanho = signal(10);

  private readonly filtradas = computed(() => {
    const termo = normalizar(this.busca().trim());
    return this.linhas().filter(
      (linha) =>
        (!this.situacao() || linha.chave === this.situacao()) &&
        (!this.categoriaId() || linha.produto.categoriaId === this.categoriaId()) &&
        (!termo ||
          normalizar(`${linha.produto.nome} ${identificadorCurto(linha.produto.uuid)} ${linha.categoria}`).includes(
            termo,
          )),
    );
  });

  protected readonly pagina = linkedSignal({
    source: () => ({
      busca: this.busca(),
      situacao: this.situacao(),
      categoria: this.categoriaId(),
      tamanho: this.tamanho(),
    }),
    computation: () => 0,
  });

  protected readonly tabela = rxResource({
    params: () => ({
      linhas: this.filtradas(),
      pagina: this.pagina(),
      tamanho: this.tamanho(),
      falhou: !!this.produtos.error(),
    }),
    stream: ({ params }) =>
      params.falhou
        ? throwError(() => new Error('Falha ao carregar o estoque'))
        : of(paginarLocal(params.linhas, params.pagina, params.tamanho)),
  });

  protected readonly carregando = computed(() => this.produtos.isLoading() || this.categorias.isLoading());

  protected readonly movimentacao = signal<{ tipo: MovementType; produtoId: number | null } | null>(null);
  private readonly fornecedoresAtivos = rxResource({
    params: () => ({ aberto: this.movimentacao() !== null }),
    stream: ({ params }) => (params.aberto ? this.fornecedorService.listarTodos({ status: 'ATIVO' }) : of([])),
  });
  protected readonly fornecedores = computed(() => this.fornecedoresAtivos.value() ?? []);
  protected readonly produtosAtivos = computed(() =>
    [...(this.produtos.value() ?? [])].sort((a, b) => a.nome.localeCompare(b.nome)),
  );

  protected readonly detalhe = signal<LinhaEstoque | null>(null);

  protected registrar(tipo: MovementType, produtoId: number | null = null): void {
    this.detalhe.set(null);
    this.movimentacao.set({ tipo, produtoId });
  }

  protected aoRegistrar(): void {
    this.movimentacao.set(null);
    this.produtos.reload();
  }
}

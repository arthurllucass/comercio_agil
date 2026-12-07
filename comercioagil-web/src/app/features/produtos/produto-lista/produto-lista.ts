import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, computed, inject, linkedSignal, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { Status } from '../../../core/models/api.model';
import { Produto, ProdutoFiltro } from '../../../core/models/produto.model';
import { AuthService } from '../../../core/services/auth.service';
import { CategoriaService } from '../../../core/services/categoria.service';
import { ConfirmacaoService } from '../../../core/services/confirmacao.service';
import { ProdutoService } from '../../../core/services/produto.service';
import { ToastService } from '../../../core/services/toast.service';
import { Badge } from '../../../shared/components/badge/badge';
import { BlocoIcone } from '../../../shared/components/bloco-icone/bloco-icone';
import { Botao } from '../../../shared/components/botao/botao';
import { BotaoIcone } from '../../../shared/components/botao-icone/botao-icone';
import { CampoBusca } from '../../../shared/components/campo-busca/campo-busca';
import { Filtro, OpcaoFiltro } from '../../../shared/components/filtro/filtro';
import { FiltroSituacao } from '../../../shared/components/filtro-situacao/filtro-situacao';
import { LinhaTabela } from '../../../shared/components/tabela/linha-tabela';
import { ColunaTabela, Tabela } from '../../../shared/components/tabela/tabela';
import { identificadorCurto, situacaoEstoque } from '../../../shared/utils/estoque';
import { ProdutoDetalhe } from '../produto-detalhe/produto-detalhe';
import { ProdutoForm } from '../produto-form/produto-form';

@Component({
  imports: [
    Badge,
    BlocoIcone,
    Botao,
    BotaoIcone,
    CampoBusca,
    CurrencyPipe,
    DatePipe,
    Filtro,
    FiltroSituacao,
    LinhaTabela,
    ProdutoDetalhe,
    ProdutoForm,
    Tabela,
  ],
  selector: 'app-produto-lista',
  styleUrl: './produto-lista.scss',
  templateUrl: './produto-lista.html',
})
export class ProdutoLista {
  private readonly produtoService = inject(ProdutoService);
  private readonly categoriaService = inject(CategoriaService);
  private readonly authService = inject(AuthService);
  private readonly confirmacao = inject(ConfirmacaoService);
  private readonly toast = inject(ToastService);

  protected readonly ehAdmin = computed(() => this.authService.usuario()?.role === 'ADMIN');
  protected readonly situacaoEstoque = situacaoEstoque;
  protected readonly identificadorCurto = identificadorCurto;
  protected readonly colunas: ColunaTabela[] = [
    { rotulo: 'Produto' },
    { rotulo: 'Categoria', largura: '15%' },
    { rotulo: 'Preço', largura: '120px', direita: true },
    { rotulo: 'Estoque', largura: '160px' },
    { rotulo: 'Mínimo', largura: '90px', centralizada: true },
    { rotulo: 'Situação', largura: '100px', centralizada: true },
    { rotulo: 'Cadastro', largura: '105px', centralizada: true },
  ];

  protected readonly nome = signal('');
  protected readonly categoriaId = signal<number | undefined>(undefined);
  protected readonly status = signal<Status | undefined>(undefined);
  protected readonly tamanho = signal(10);

  private readonly filtro = computed<ProdutoFiltro>(() => ({
    nome: this.nome(),
    categoriaId: this.categoriaId(),
    status: this.status(),
  }));

  protected readonly pagina = linkedSignal({
    source: () => ({ filtro: this.filtro(), tamanho: this.tamanho() }),
    computation: () => 0,
  });

  protected readonly produtos = rxResource({
    params: () => ({ filtro: this.filtro(), pagina: this.pagina(), tamanho: this.tamanho() }),
    stream: ({ params }) => this.produtoService.listar(params.filtro, params.pagina, params.tamanho),
  });

  protected readonly categorias = rxResource({
    stream: () => this.categoriaService.listarTodas({ tipo: 'PRODUTO' }),
  });

  private readonly nomesCategoria = computed(
    () => new Map((this.categorias.value() ?? []).map((categoria) => [categoria.id, categoria.nome])),
  );

  protected readonly opcoesCategoria = computed<OpcaoFiltro<number>[]>(() =>
    (this.categorias.value() ?? []).map((categoria) => ({
      rotulo: categoria.status === 'ATIVO' ? categoria.nome : `${categoria.nome} (inativa)`,
      valor: categoria.id,
    })),
  );

  protected readonly formulario = signal<{ produto: Produto | null } | null>(null);
  protected readonly detalhe = signal<Produto | null>(null);

  protected nomeCategoria(id: number): string {
    return this.nomesCategoria().get(id) ?? '—';
  }

  protected novo(): void {
    this.formulario.set({ produto: null });
  }

  protected editar(produto: Produto): void {
    this.detalhe.set(null);
    this.formulario.set({ produto });
  }

  protected aoSalvar(): void {
    this.formulario.set(null);
    this.produtos.reload();
  }

  protected async excluir(produto: Produto): Promise<void> {
    const excluido = await this.confirmacao.confirmar({
      titulo: 'Excluir registro?',
      descricao: `“${produto.nome}” será removido permanentemente. Esta ação não poderá ser desfeita.`,
      acao: () => this.produtoService.excluir(produto.id),
    });
    if (!excluido) {
      return;
    }
    this.toast.mostrar('Registro excluído com sucesso.');
    const eraOUnicoDaPagina = this.produtos.value()?.content.length === 1;
    if (eraOUnicoDaPagina && this.pagina() > 0) {
      this.pagina.update((pagina) => pagina - 1);
    } else {
      this.produtos.reload();
    }
  }
}

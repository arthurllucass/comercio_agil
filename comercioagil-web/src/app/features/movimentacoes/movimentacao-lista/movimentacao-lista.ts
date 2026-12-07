import { DatePipe } from '@angular/common';
import { Component, computed, inject, linkedSignal, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { of } from 'rxjs';
import { MovementType, MovimentacaoEstoqueFiltro } from '../../../core/models/movimentacao-estoque.model';
import { AuthService } from '../../../core/services/auth.service';
import { FornecedorService } from '../../../core/services/fornecedor.service';
import { MovimentacaoEstoqueService } from '../../../core/services/movimentacao-estoque.service';
import { ProdutoService } from '../../../core/services/produto.service';
import { UsuarioService } from '../../../core/services/usuario.service';
import { AbasNavegacao } from '../../../shared/components/abas-navegacao/abas-navegacao';
import { Badge } from '../../../shared/components/badge/badge';
import { Botao } from '../../../shared/components/botao/botao';
import { Filtro, OpcaoFiltro } from '../../../shared/components/filtro/filtro';
import { FiltroPeriodo, Periodo } from '../../../shared/components/filtro-periodo/filtro-periodo';
import { LinhaTabela } from '../../../shared/components/tabela/linha-tabela';
import { ColunaTabela, Tabela } from '../../../shared/components/tabela/tabela';
import { ABAS_ESTOQUE } from '../../estoque/abas-estoque';
import { MovimentacaoForm } from '../movimentacao-form/movimentacao-form';

@Component({
  imports: [AbasNavegacao, Badge, Botao, DatePipe, Filtro, FiltroPeriodo, LinhaTabela, MovimentacaoForm, Tabela],
  selector: 'app-movimentacao-lista',
  styleUrl: './movimentacao-lista.scss',
  templateUrl: './movimentacao-lista.html',
})
export class MovimentacaoLista {
  private readonly movimentacaoService = inject(MovimentacaoEstoqueService);
  private readonly produtoService = inject(ProdutoService);
  private readonly fornecedorService = inject(FornecedorService);
  private readonly usuarioService = inject(UsuarioService);
  private readonly authService = inject(AuthService);

  protected readonly abasEstoque = ABAS_ESTOQUE;
  protected readonly ehAdmin = computed(() => this.authService.usuario()?.role === 'ADMIN');
  protected readonly colunas: ColunaTabela[] = [
    { rotulo: 'Data e hora', largura: '160px' },
    { rotulo: 'Produto' },
    { rotulo: 'Tipo', largura: '120px', centralizada: true },
    { rotulo: 'Quantidade', largura: '120px', direita: true },
    { rotulo: 'Fornecedor', largura: '20%' },
    { rotulo: 'Responsável', largura: '20%' },
  ];
  protected readonly opcoesTipo: OpcaoFiltro<MovementType>[] = [
    { rotulo: 'Entrada', valor: 'ENTRADA' },
    { rotulo: 'Saída', valor: 'SAIDA' },
  ];

  protected readonly produtoId = signal<number | undefined>(undefined);
  protected readonly tipo = signal<MovementType | undefined>(undefined);
  protected readonly usuarioId = signal<number | undefined>(undefined);
  protected readonly periodo = signal<Periodo>({});
  protected readonly tamanho = signal(10);

  private readonly filtro = computed<MovimentacaoEstoqueFiltro>(() => ({
    produtoId: this.produtoId(),
    tipo: this.tipo(),
    usuarioId: this.usuarioId(),
    dataInicio: this.periodo().inicio,
    dataFim: this.periodo().fim,
  }));

  protected readonly pagina = linkedSignal({
    source: () => ({ filtro: this.filtro(), tamanho: this.tamanho() }),
    computation: () => 0,
  });

  protected readonly movimentacoes = rxResource({
    params: () => ({ filtro: this.filtro(), pagina: this.pagina(), tamanho: this.tamanho() }),
    stream: ({ params }) => this.movimentacaoService.listar(params.filtro, params.pagina, params.tamanho),
  });

  protected readonly produtos = rxResource({
    stream: () => this.produtoService.listarTodos({}),
  });

  protected readonly usuarios = rxResource({
    params: () => ({ admin: this.ehAdmin() }),
    stream: ({ params }) => (params.admin ? this.usuarioService.listarTodos({}) : of([])),
  });

  protected readonly opcoesProduto = computed<OpcaoFiltro<number>[]>(() =>
    (this.produtos.value() ?? []).map((produto) => ({
      rotulo: produto.status === 'ATIVO' ? produto.nome : `${produto.nome} (inativo)`,
      valor: produto.id,
    })),
  );

  protected readonly opcoesUsuario = computed<OpcaoFiltro<number>[]>(() =>
    (this.usuarios.value() ?? []).map((usuario) => ({ rotulo: usuario.nome, valor: usuario.id })),
  );

  protected readonly formulario = signal(false);
  private readonly fornecedoresAtivos = rxResource({
    params: () => ({ aberto: this.formulario() }),
    stream: ({ params }) => (params.aberto ? this.fornecedorService.listarTodos({ status: 'ATIVO' }) : of([])),
  });

  protected readonly produtosAtivos = computed(() =>
    (this.produtos.value() ?? []).filter((produto) => produto.status === 'ATIVO'),
  );
  protected readonly fornecedores = computed(() => this.fornecedoresAtivos.value() ?? []);

  protected aoSalvar(): void {
    this.formulario.set(false);
    this.movimentacoes.reload();
    this.produtos.reload();
  }
}

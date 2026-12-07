import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, computed, inject, input, output } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { Produto } from '../../../core/models/produto.model';
import { MovimentacaoEstoqueService } from '../../../core/services/movimentacao-estoque.service';
import { Badge } from '../../../shared/components/badge/badge';
import { Botao } from '../../../shared/components/botao/botao';
import { Drawer } from '../../../shared/components/drawer/drawer';
import { situacaoEstoque } from '../../../shared/utils/estoque';

@Component({
  imports: [Badge, Botao, CurrencyPipe, DatePipe, Drawer],
  selector: 'app-produto-detalhe',
  styleUrl: './produto-detalhe.scss',
  templateUrl: './produto-detalhe.html',
})
export class ProdutoDetalhe {
  private readonly movimentacaoService = inject(MovimentacaoEstoqueService);

  readonly produto = input.required<Produto>();
  readonly categoria = input.required<string>();
  readonly comEditar = input(true);
  readonly fechar = output<void>();
  readonly editar = output<Produto>();

  protected readonly estoque = computed(() =>
    situacaoEstoque(this.produto().quantidadeEstoque, this.produto().estoqueMinimo),
  );

  protected readonly movimentacoes = rxResource({
    params: () => ({ produtoId: this.produto().id }),
    stream: ({ params }) => this.movimentacaoService.listar(params, 0, 5),
  });
}

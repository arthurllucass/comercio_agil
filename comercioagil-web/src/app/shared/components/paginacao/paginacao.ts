import { Component, computed, input, output } from '@angular/core';
import { Pagina } from '../../../core/models/api.model';

type ItemPaginacao = number | 'reticencias';

@Component({
  imports: [],
  selector: 'app-paginacao',
  styleUrl: './paginacao.scss',
  templateUrl: './paginacao.html',
})
export class Paginacao {
  readonly pagina = input.required<Pagina<unknown>['page']>();
  readonly tamanhos = input([10, 20, 50]);
  readonly mudarPagina = output<number>();
  readonly mudarTamanho = output<number>();

  protected readonly faixa = computed(() => {
    const { number, size, totalElements } = this.pagina();
    if (totalElements === 0) {
      return null;
    }
    return {
      inicio: number * size + 1,
      fim: Math.min((number + 1) * size, totalElements),
      total: totalElements,
    };
  });

  protected readonly itens = computed<ItemPaginacao[]>(() => {
    const { number: atual, totalPages: total } = this.pagina();
    if (total <= 7) {
      return Array.from({ length: total }, (_, indice) => indice);
    }
    const vizinhas = [atual - 1, atual, atual + 1].filter((indice) => indice > 0 && indice < total - 1);
    const itens: ItemPaginacao[] = [0];
    if (vizinhas[0] > 1) {
      itens.push('reticencias');
    }
    itens.push(...vizinhas);
    if (vizinhas[vizinhas.length - 1] < total - 2) {
      itens.push('reticencias');
    }
    itens.push(total - 1);
    return itens;
  });

  protected ir(indice: number): void {
    if (indice !== this.pagina().number) {
      this.mudarPagina.emit(indice);
    }
  }

  protected trocarTamanho(valor: string): void {
    this.mudarTamanho.emit(Number(valor));
  }
}

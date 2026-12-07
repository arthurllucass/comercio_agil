import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, computed, input, output } from '@angular/core';
import { Despesa } from '../../../core/models/despesa.model';
import { Badge } from '../../../shared/components/badge/badge';
import { Botao } from '../../../shared/components/botao/botao';
import { Drawer } from '../../../shared/components/drawer/drawer';

const LIMITE_TITULO = 60;

@Component({
  imports: [Badge, Botao, CurrencyPipe, DatePipe, Drawer],
  selector: 'app-despesa-detalhe',
  styleUrl: './despesa-detalhe.scss',
  templateUrl: './despesa-detalhe.html',
})
export class DespesaDetalhe {
  readonly despesa = input.required<Despesa>();
  readonly fechar = output<void>();
  readonly editar = output<Despesa>();

  protected readonly titulo = computed(() => {
    const descricao = this.despesa().descricao;
    return descricao.length > LIMITE_TITULO
      ? `${descricao.slice(0, LIMITE_TITULO).trimEnd()}…`
      : descricao;
  });
}

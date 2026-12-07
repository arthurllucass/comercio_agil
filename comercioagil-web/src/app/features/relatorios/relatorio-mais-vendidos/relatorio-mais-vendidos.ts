import { CurrencyPipe } from '@angular/common';
import { Component, computed, inject, input, linkedSignal, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { of } from 'rxjs';
import { PeriodoRelatorio } from '../../../core/models/relatorio.model';
import { RelatorioService } from '../../../core/services/relatorio.service';
import { paginarLocal } from '../../../core/utils/paginacao';
import { Grafico } from '../../../shared/components/grafico/grafico';
import { Kpi } from '../../../shared/components/kpi/kpi';
import { LinhaTabela } from '../../../shared/components/tabela/linha-tabela';
import { ColunaTabela, Tabela } from '../../../shared/components/tabela/tabela';
import { corDoTema, graficoDeBarras } from '../../../shared/utils/grafico';

const QUANTIDADE_NO_GRAFICO = 10;
const UNIDADES = new Intl.NumberFormat('pt-BR');

@Component({
  imports: [CurrencyPipe, Grafico, Kpi, LinhaTabela, Tabela],
  selector: 'app-relatorio-mais-vendidos',
  styleUrl: './relatorio-mais-vendidos.scss',
  templateUrl: './relatorio-mais-vendidos.html',
})
export class RelatorioMaisVendidos {
  private readonly relatorioService = inject(RelatorioService);

  readonly periodo = input.required<PeriodoRelatorio>();

  protected readonly colunas: ColunaTabela[] = [
    { rotulo: 'Posição', largura: '90px', centralizada: true },
    { rotulo: 'Produto' },
    { rotulo: 'Unidades', largura: '120px', centralizada: true },
    { rotulo: 'Valor vendido', largura: '160px', direita: true },
    { rotulo: 'Nº de vendas', largura: '130px', centralizada: true },
  ];

  protected readonly relatorio = rxResource({
    params: () => this.periodo(),
    stream: ({ params }) => this.relatorioService.produtosMaisVendidos(params),
  });

  protected readonly tamanho = signal(10);
  protected readonly pagina = linkedSignal({
    source: () => ({ dados: this.relatorio.value(), tamanho: this.tamanho() }),
    computation: () => 0,
  });

  protected readonly tabela = rxResource({
    params: () => ({
      produtos: this.relatorio.value()?.produtos ?? [],
      pagina: this.pagina(),
      tamanho: this.tamanho(),
    }),
    stream: ({ params }) => of(paginarLocal(params.produtos, params.pagina, params.tamanho)),
  });

  protected readonly grafico = computed(() => {
    const primeiros = (this.relatorio.value()?.produtos ?? []).slice(0, QUANTIDADE_NO_GRAFICO);
    return graficoDeBarras({
      rotulos: primeiros.map((produto) => produto.nome),
      valores: primeiros.map((produto) => produto.quantidadeVendida),
      cores: corDoTema('--chart-2'),
      formatarValor: (valor) => `${UNIDADES.format(valor)} ${valor === 1 ? 'unidade' : 'unidades'}`,
      formatarEixo: (valor) => UNIDADES.format(valor),
      horizontal: true,
    });
  });

  protected readonly alturaGrafico = computed(
    () => Math.max(3, Math.min(QUANTIDADE_NO_GRAFICO, this.relatorio.value()?.produtos.length ?? 0)) * 36 + 40,
  );
}

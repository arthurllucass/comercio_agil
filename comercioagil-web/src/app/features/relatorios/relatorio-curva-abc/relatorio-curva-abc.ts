import { CurrencyPipe, DecimalPipe } from '@angular/common';
import { Component, computed, inject, input, linkedSignal, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { ChartConfiguration } from 'chart.js';
import { of } from 'rxjs';
import { ClasseAbc, PeriodoRelatorio } from '../../../core/models/relatorio.model';
import { RelatorioService } from '../../../core/services/relatorio.service';
import { paginarLocal } from '../../../core/utils/paginacao';
import { Badge, TomBadge } from '../../../shared/components/badge/badge';
import { Grafico } from '../../../shared/components/grafico/grafico';
import { Kpi, TomKpi } from '../../../shared/components/kpi/kpi';
import { LinhaTabela } from '../../../shared/components/tabela/linha-tabela';
import { ColunaTabela, Tabela } from '../../../shared/components/tabela/tabela';
import {
  corDoTema,
  dicaDoGrafico,
  eixoCategorias,
  eixoValores,
  formatarMoeda,
  temaGrafico,
} from '../../../shared/utils/grafico';

const PERCENTUAL = new Intl.NumberFormat('pt-BR', { maximumFractionDigits: 2 });
const CLASSES: ClasseAbc[] = ['A', 'B', 'C'];

const ESTILO_CLASSE: Record<ClasseAbc, { badge: TomBadge; kpi: TomKpi; cor: string; descricao: string }> = {
  A: { badge: 'dark', kpi: 'info', cor: '--chart-1', descricao: 'até 80% do valor acumulado' },
  B: { badge: 'info', kpi: 'blue', cor: '--chart-2', descricao: 'de 80% a 95% do valor acumulado' },
  C: { badge: 'neutral', kpi: 'warning', cor: '--gray-400', descricao: 'a partir de 95% do valor acumulado' },
};

@Component({
  imports: [Badge, CurrencyPipe, DecimalPipe, Grafico, Kpi, LinhaTabela, Tabela],
  selector: 'app-relatorio-curva-abc',
  styleUrl: './relatorio-curva-abc.scss',
  templateUrl: './relatorio-curva-abc.html',
})
export class RelatorioCurvaAbc {
  private readonly relatorioService = inject(RelatorioService);

  readonly periodo = input.required<PeriodoRelatorio>();

  protected readonly estilos = ESTILO_CLASSE;
  protected readonly colunas: ColunaTabela[] = [
    { rotulo: 'Posição', largura: '80px', centralizada: true },
    { rotulo: 'Produto' },
    { rotulo: 'Qtd.', largura: '80px', centralizada: true },
    { rotulo: 'Valor vendido', largura: '140px', direita: true },
    { rotulo: 'Participação', largura: '115px', direita: true },
    { rotulo: 'Acumulada', largura: '115px', direita: true },
    { rotulo: 'Classe', largura: '90px', centralizada: true },
  ];

  protected readonly relatorio = rxResource({
    params: () => this.periodo(),
    stream: ({ params }) => this.relatorioService.curvaAbc(params),
  });

  protected readonly resumo = computed(() => {
    const produtos = this.relatorio.value()?.produtos ?? [];
    return CLASSES.map((classe) => {
      const daClasse = produtos.filter((produto) => produto.classe === classe);
      return {
        classe,
        quantidade: daClasse.length,
        participacao: daClasse.reduce((total, produto) => total + produto.participacao, 0),
      };
    });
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

  protected readonly grafico = computed<ChartConfiguration<'bar' | 'line'>>(() => {
    const produtos = this.relatorio.value()?.produtos ?? [];
    const tema = temaGrafico();
    const formatarPercentual = (valor: number) => `${PERCENTUAL.format(valor)}%`;
    return {
      type: 'bar',
      data: {
        labels: produtos.map((produto) => `${produto.posicao}º`),
        datasets: [
          {
            type: 'line',
            label: 'Participação acumulada',
            data: produtos.map((produto) => produto.participacaoAcumulada),
            borderColor: corDoTema('--chart-line'),
            backgroundColor: corDoTema('--chart-line'),
            borderWidth: 2,
            pointRadius: 2,
            tension: 0.25,
            yAxisID: 'acumulada',
          },
          {
            type: 'bar',
            label: 'Participação',
            data: produtos.map((produto) => produto.participacao),
            backgroundColor: produtos.map((produto) => corDoTema(ESTILO_CLASSE[produto.classe].cor)),
            borderRadius: 4,
            maxBarThickness: 28,
            yAxisID: 'participacao',
          },
        ],
      },
      options: {
        animation: { duration: 300 },
        interaction: { mode: 'index', intersect: false },
        plugins: {
          legend: { display: false },
          tooltip: {
            ...dicaDoGrafico(tema),
            callbacks: {
              title: (itens) => {
                const produto = produtos[itens[0]?.dataIndex ?? 0];
                return produto ? `${produto.nome} (classe ${produto.classe})` : '';
              },
              label: (item) => `${item.dataset.label}: ${formatarPercentual(Number(item.raw))}`,
              afterBody: (itens) => {
                const produto = produtos[itens[0]?.dataIndex ?? 0];
                return produto ? `Valor vendido: ${formatarMoeda(produto.valorVendido)}` : '';
              },
            },
          },
        },
        scales: {
          x: eixoCategorias(tema),
          participacao: { ...eixoValores(tema, formatarPercentual), position: 'left' },
          acumulada: {
            ...eixoValores(tema, formatarPercentual),
            position: 'right',
            max: 100,
            grid: { display: false },
          },
        },
      },
    };
  });
}

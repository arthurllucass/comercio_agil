import { Component, ElementRef, OnDestroy, effect, input, viewChild } from '@angular/core';
import {
  BarController,
  BarElement,
  CategoryScale,
  Chart,
  ChartConfiguration,
  Legend,
  LineController,
  LineElement,
  LinearScale,
  PointElement,
  Tooltip,
} from 'chart.js';

export type ConfiguracaoGrafico = ChartConfiguration<'bar'> | ChartConfiguration<'bar' | 'line'>;

Chart.register(
  BarController,
  BarElement,
  CategoryScale,
  Legend,
  LineController,
  LineElement,
  LinearScale,
  PointElement,
  Tooltip,
);

@Component({
  imports: [],
  selector: 'app-grafico',
  styleUrl: './grafico.scss',
  template: '<canvas #tela [attr.aria-label]="descricao()" role="img"></canvas>',
  host: {
    '[style.height.px]': 'altura()',
  },
})
export class Grafico implements OnDestroy {
  readonly configuracao = input.required<ConfiguracaoGrafico>();
  readonly descricao = input.required<string>();
  readonly altura = input(280);

  private readonly tela = viewChild.required<ElementRef<HTMLCanvasElement>>('tela');
  private grafico: Chart | null = null;

  constructor() {
    effect(() => {
      const configuracao = this.configuracao();
      const tela = this.tela().nativeElement;
      this.grafico?.destroy();
      this.grafico = new Chart(tela, {
        ...configuracao,
        options: { responsive: true, maintainAspectRatio: false, ...configuracao.options },
      } as ChartConfiguration);
    });
  }

  ngOnDestroy(): void {
    this.grafico?.destroy();
  }
}

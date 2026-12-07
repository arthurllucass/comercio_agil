import { Component, input } from '@angular/core';

export type TomKpi = 'info' | 'blue' | 'warning' | 'danger' | 'success' | 'rose';

@Component({
  imports: [],
  selector: 'app-kpi',
  styleUrl: './kpi.scss',
  templateUrl: './kpi.html',
})
export class Kpi {
  readonly rotulo = input.required<string>();
  readonly valor = input.required<string | number>();
  readonly icone = input.required<string>();
  readonly tom = input<TomKpi>('info');
  readonly rodape = input<string>();
}

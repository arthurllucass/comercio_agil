import { Component, computed, input } from '@angular/core';
import { TomBadge } from '../badge/badge';

@Component({
  imports: [],
  selector: 'app-barra-progresso',
  styleUrl: './barra-progresso.scss',
  template: '<span [class]="\'preenchimento tom-\' + tom()" [style.width.%]="largura()"></span>',
  host: {
    role: 'presentation',
    '[style.height.px]': 'altura()',
  },
})
export class BarraProgresso {
  readonly valor = input.required<number>();
  readonly tom = input<TomBadge>('info');
  readonly altura = input(5);

  protected readonly largura = computed(() => Math.max(0, Math.min(100, this.valor())));
}

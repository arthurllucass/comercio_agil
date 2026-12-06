import { Component, input } from '@angular/core';

export type TomBadge = 'success' | 'warning' | 'danger' | 'neutral' | 'info' | 'blue' | 'rose' | 'dark';

@Component({
  imports: [],
  selector: 'app-badge',
  styleUrl: './badge.scss',
  templateUrl: './badge.html',
  host: {
    '[class]': "'tom-' + tom()",
    '[class.com-ponto]': 'ponto()',
  },
})
export class Badge {
  readonly tom = input<TomBadge>('neutral');
  readonly ponto = input(true);
}

import { DatePipe } from '@angular/common';
import { Component, input, output } from '@angular/core';
import { Alerta } from '../../../core/models/alerta.model';
import { BlocoIcone } from '../bloco-icone/bloco-icone';

@Component({
  imports: [BlocoIcone, DatePipe],
  selector: 'app-alerta-card',
  styleUrl: './alerta-card.scss',
  templateUrl: './alerta-card.html',
  host: {
    '[class.nao-lido]': '!alerta().visualizado',
  },
})
export class AlertaCard {
  readonly alerta = input.required<Alerta>();
  readonly icone = input.required<string>();
  readonly categoria = input.required<string>();
  readonly marcando = input(false);
  readonly marcarComoLido = output<Alerta>();
}

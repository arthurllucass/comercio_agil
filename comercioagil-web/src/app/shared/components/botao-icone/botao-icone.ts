import { Component, input } from '@angular/core';

export type VarianteBotaoIcone = 'neutro' | 'perigo' | 'contorno' | 'destaque';

@Component({
  imports: [],
  selector: 'app-botao-icone',
  styleUrl: './botao-icone.scss',
  templateUrl: './botao-icone.html',
})
export class BotaoIcone {
  readonly icone = input.required<string>();
  readonly titulo = input.required<string>();
  readonly variante = input<VarianteBotaoIcone>('neutro');
  readonly desabilitado = input(false);
}

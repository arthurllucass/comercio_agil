import { Component, input } from '@angular/core';

@Component({
  imports: [],
  selector: 'app-bloco-icone',
  styleUrl: './bloco-icone.scss',
  templateUrl: './bloco-icone.html',
  host: {
    '[style.width.px]': 'tamanho()',
    '[style.height.px]': 'tamanho()',
    '[style.border-radius.px]': 'tamanho() / 4',
    '[style.font-size.px]': 'tamanho() / 2',
  },
})
export class BlocoIcone {
  readonly icone = input.required<string>();
  readonly tamanho = input(38);
}

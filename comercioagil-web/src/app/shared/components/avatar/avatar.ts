import { Component, computed, input } from '@angular/core';

@Component({
  imports: [],
  selector: 'app-avatar',
  styleUrl: './avatar.scss',
  templateUrl: './avatar.html',
  host: {
    '[class]': "'cor-' + ((indice() % 5) + 1)",
    '[style.width.px]': 'tamanho()',
    '[style.height.px]': 'tamanho()',
    '[style.font-size.px]': 'tamanho() * 0.36',
    'aria-hidden': 'true',
  },
})
export class Avatar {
  readonly nome = input.required<string>();
  readonly indice = input(0);
  readonly tamanho = input(36);

  protected readonly iniciais = computed(() => {
    const palavras = this.nome().trim().split(/\s+/).filter((palavra) => palavra.length > 2);
    const escolhidas = palavras.length > 0 ? palavras.slice(0, 2) : [this.nome().trim()];
    return escolhidas.map((palavra) => palavra.charAt(0).toUpperCase()).join('');
  });
}

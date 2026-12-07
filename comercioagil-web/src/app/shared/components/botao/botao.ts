import { Component, input } from '@angular/core';

export type VarianteBotao = 'primario' | 'secundario' | 'perigo' | 'perigo-contorno';

@Component({
  imports: [],
  selector: 'app-botao',
  styleUrl: './botao.scss',
  templateUrl: './botao.html',
  host: {
    '[class.bloco]': 'bloco()',
  },
})
export class Botao {
  readonly variante = input<VarianteBotao>('primario');
  readonly icone = input<string>();
  readonly tipo = input<'button' | 'submit'>('button');
  readonly formulario = input<string>();
  readonly carregando = input(false);
  readonly desabilitado = input(false);
  readonly bloco = input(false);
}

import { Component, input, output } from '@angular/core';
import { BlocoIcone } from '../bloco-icone/bloco-icone';
import { BotaoIcone } from '../botao-icone/botao-icone';

@Component({
  imports: [BlocoIcone, BotaoIcone],
  selector: 'app-drawer',
  styleUrl: './drawer.scss',
  templateUrl: './drawer.html',
  host: {
    '(document:keydown.escape)': 'fechar.emit()',
  },
})
export class Drawer {
  readonly titulo = input.required<string>();
  readonly subtitulo = input<string>();
  readonly icone = input<string>();
  readonly fechar = output<void>();
}

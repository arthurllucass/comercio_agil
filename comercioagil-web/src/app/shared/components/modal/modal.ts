import { Component, input, output } from '@angular/core';
import { BotaoIcone } from '../botao-icone/botao-icone';

@Component({
  imports: [BotaoIcone],
  selector: 'app-modal',
  styleUrl: './modal.scss',
  templateUrl: './modal.html',
  host: {
    '(document:keydown.escape)': 'fechar.emit()',
  },
})
export class Modal {
  readonly titulo = input.required<string>();
  readonly subtitulo = input<string>();
  readonly largura = input(600);
  readonly fechar = output<void>();
}

import { Component, input } from '@angular/core';

@Component({
  imports: [],
  selector: 'app-campo',
  styleUrl: './campo.scss',
  templateUrl: './campo.html',
  host: {
    '[class.largo]': 'largo()',
    '[class.ca-campo-erro]': 'erro()',
  },
})
export class Campo {
  readonly rotulo = input.required<string>();
  readonly obrigatorio = input(false);
  readonly erro = input<string | null>(null);
  readonly dica = input<string>();
  readonly largo = input(false);
}

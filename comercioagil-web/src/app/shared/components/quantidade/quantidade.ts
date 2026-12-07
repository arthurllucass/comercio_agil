import { Component, input, model } from '@angular/core';

@Component({
  imports: [],
  selector: 'app-quantidade',
  styleUrl: './quantidade.scss',
  templateUrl: './quantidade.html',
})
export class Quantidade {
  readonly valor = model.required<number>();
  readonly minimo = input(1);
  readonly maximo = input<number | null>(null);
  readonly rotulo = input('Quantidade');

  protected diminuir(): void {
    this.valor.update((valor) => Math.max(this.minimo(), valor - 1));
  }

  protected aumentar(): void {
    const maximo = this.maximo();
    this.valor.update((valor) => (maximo === null ? valor + 1 : Math.min(maximo, valor + 1)));
  }
}

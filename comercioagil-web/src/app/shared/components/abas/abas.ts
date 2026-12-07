import { Component, input, model } from '@angular/core';

export interface Aba<T> {
  rotulo: string;
  valor: T;
  icone?: string;
  contagem?: number;
}

@Component({
  imports: [],
  selector: 'app-abas',
  styleUrl: './abas.scss',
  templateUrl: './abas.html',
})
export class Abas<T> {
  readonly abas = input.required<Aba<T>[]>();
  readonly valor = model.required<T>();
  readonly rotulo = input('Abas');
}

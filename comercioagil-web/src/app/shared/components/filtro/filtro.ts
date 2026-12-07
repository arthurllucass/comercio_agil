import { Component, computed, input, model, signal } from '@angular/core';

export interface OpcaoFiltro<T> {
  rotulo: string;
  valor: T;
}

@Component({
  imports: [],
  selector: 'app-filtro',
  styleUrl: './filtro.scss',
  templateUrl: './filtro.html',
  host: {
    '(document:keydown.escape)': 'aberto.set(false)',
  },
})
export class Filtro<T> {
  readonly rotulo = input.required<string>();
  readonly opcoes = input.required<OpcaoFiltro<T>[]>();
  readonly icone = input('bi-funnel');
  readonly rotuloTodos = input('Todos');
  readonly alinhamento = input<'direita' | 'esquerda'>('direita');
  readonly valor = model<T | undefined>(undefined);

  protected readonly aberto = signal(false);
  protected readonly selecionada = computed(() => this.opcoes().find((opcao) => opcao.valor === this.valor()));

  protected escolher(valor: T | undefined): void {
    this.valor.set(valor);
    this.aberto.set(false);
  }
}

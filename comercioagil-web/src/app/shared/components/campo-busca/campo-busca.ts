import { Component, input, signal } from '@angular/core';
import { outputFromObservable, toObservable } from '@angular/core/rxjs-interop';
import { debounceTime, distinctUntilChanged, map, skip } from 'rxjs';

@Component({
  imports: [],
  selector: 'app-campo-busca',
  styleUrl: './campo-busca.scss',
  templateUrl: './campo-busca.html',
})
export class CampoBusca {
  readonly placeholder = input('Pesquisar…');
  readonly rotulo = input('Pesquisar');

  protected readonly texto = signal('');

  readonly buscar = outputFromObservable(
    toObservable(this.texto).pipe(
      skip(1),
      debounceTime(300),
      map((texto) => texto.trim()),
      distinctUntilChanged(),
    ),
  );
}

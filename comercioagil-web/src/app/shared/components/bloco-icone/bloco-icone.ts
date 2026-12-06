import { Component, input } from '@angular/core';

@Component({
  imports: [],
  selector: 'app-bloco-icone',
  styleUrl: './bloco-icone.scss',
  templateUrl: './bloco-icone.html',
})
export class BlocoIcone {
  readonly icone = input.required<string>();
}

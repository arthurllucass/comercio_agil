import { Component, input } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';

export interface AbaNavegacao {
  rotulo: string;
  rota: string;
  icone?: string;
}

@Component({
  imports: [RouterLink, RouterLinkActive],
  selector: 'app-abas-navegacao',
  styleUrl: '../abas/abas.scss',
  templateUrl: './abas-navegacao.html',
})
export class AbasNavegacao {
  readonly abas = input.required<AbaNavegacao[]>();
  readonly rotulo = input('Abas');
}

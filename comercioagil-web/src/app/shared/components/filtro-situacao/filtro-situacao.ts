import { Component, model } from '@angular/core';
import { Status } from '../../../core/models/api.model';
import { Filtro, OpcaoFiltro } from '../filtro/filtro';

@Component({
  imports: [Filtro],
  selector: 'app-filtro-situacao',
  styleUrl: './filtro-situacao.scss',
  templateUrl: './filtro-situacao.html',
})
export class FiltroSituacao {
  readonly valor = model<Status | undefined>(undefined);

  protected readonly opcoes: OpcaoFiltro<Status>[] = [
    { rotulo: 'Ativo', valor: 'ATIVO' },
    { rotulo: 'Inativo', valor: 'INATIVO' },
  ];
}

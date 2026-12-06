import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Pagina } from '../models/api.model';
import { Venda, VendaFiltro } from '../models/venda.model';
import { parametrosDeListagem } from '../utils/paginacao';

@Injectable({ providedIn: 'root' })
export class VendaService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/vendas`;

  listar(filtro: VendaFiltro, pagina = 0, tamanho = 10, ordenacao = 'dataVenda,desc'): Observable<Pagina<Venda>> {
    return this.http.get<Pagina<Venda>>(this.url, {
      params: parametrosDeListagem(filtro, pagina, tamanho, ordenacao),
    });
  }
}

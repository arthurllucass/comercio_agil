import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Pagina } from '../models/api.model';
import {
  CreateMovimentacaoEstoque,
  MovimentacaoEstoque,
  MovimentacaoEstoqueFiltro,
} from '../models/movimentacao-estoque.model';
import { parametrosDeListagem } from '../utils/paginacao';

@Injectable({ providedIn: 'root' })
export class MovimentacaoEstoqueService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/movimentacoes-estoque`;

  listar(
    filtro: MovimentacaoEstoqueFiltro,
    pagina = 0,
    tamanho = 10,
    ordenacao = 'dataMovimentacao,desc',
  ): Observable<Pagina<MovimentacaoEstoque>> {
    return this.http.get<Pagina<MovimentacaoEstoque>>(this.url, {
      params: parametrosDeListagem(filtro, pagina, tamanho, ordenacao),
    });
  }

  registrar(movimentacao: CreateMovimentacaoEstoque): Observable<MovimentacaoEstoque> {
    return this.http.post<MovimentacaoEstoque>(this.url, movimentacao);
  }
}

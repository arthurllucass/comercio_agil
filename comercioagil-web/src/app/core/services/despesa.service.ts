import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Pagina } from '../models/api.model';
import { CreateDespesa, Despesa, DespesaFiltro, UpdateDespesa } from '../models/despesa.model';
import { parametrosDeListagem } from '../utils/paginacao';

@Injectable({ providedIn: 'root' })
export class DespesaService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/despesas`;

  listar(filtro: DespesaFiltro, pagina = 0, tamanho = 10): Observable<Pagina<Despesa>> {
    return this.http.get<Pagina<Despesa>>(this.url, {
      params: parametrosDeListagem(filtro, pagina, tamanho, 'dataDespesa,desc'),
    });
  }

  criar(despesa: CreateDespesa): Observable<Despesa> {
    return this.http.post<Despesa>(this.url, despesa);
  }

  atualizar(id: number, despesa: UpdateDespesa): Observable<Despesa> {
    return this.http.put<Despesa>(`${this.url}/${id}`, despesa);
  }

  excluir(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}

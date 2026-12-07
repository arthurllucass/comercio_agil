import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, map } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Pagina } from '../models/api.model';
import { CreateServico, Servico, ServicoFiltro, UpdateServico } from '../models/servico.model';
import { parametrosDeListagem } from '../utils/paginacao';

@Injectable({ providedIn: 'root' })
export class ServicoService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/servicos`;

  listar(filtro: ServicoFiltro, pagina = 0, tamanho = 10): Observable<Pagina<Servico>> {
    return this.http.get<Pagina<Servico>>(this.url, { params: parametrosDeListagem(filtro, pagina, tamanho) });
  }

  listarTodos(filtro: ServicoFiltro): Observable<Servico[]> {
    return this.http
      .get<Pagina<Servico>>(this.url, { params: parametrosDeListagem(filtro, 0, 100, 'nome') })
      .pipe(map((pagina) => pagina.content));
  }

  criar(servico: CreateServico): Observable<Servico> {
    return this.http.post<Servico>(this.url, servico);
  }

  atualizar(id: number, servico: UpdateServico): Observable<Servico> {
    return this.http.put<Servico>(`${this.url}/${id}`, servico);
  }

  excluir(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}

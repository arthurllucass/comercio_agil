import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Pagina } from '../models/api.model';
import { CreateFornecedor, Fornecedor, FornecedorFiltro, UpdateFornecedor } from '../models/fornecedor.model';
import { TAMANHO_PAGINA_MAXIMO, buscarTodasAsPaginas, parametrosDeListagem } from '../utils/paginacao';

@Injectable({ providedIn: 'root' })
export class FornecedorService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/fornecedores`;

  listar(filtro: FornecedorFiltro, pagina = 0, tamanho = 10): Observable<Pagina<Fornecedor>> {
    return this.http.get<Pagina<Fornecedor>>(this.url, {
      params: parametrosDeListagem(filtro, pagina, tamanho),
    });
  }

  listarTodos(filtro: FornecedorFiltro): Observable<Fornecedor[]> {
    return buscarTodasAsPaginas((pagina) =>
      this.http.get<Pagina<Fornecedor>>(this.url, {
        params: parametrosDeListagem(filtro, pagina, TAMANHO_PAGINA_MAXIMO, 'razaoSocial'),
      }),
    );
  }

  criar(fornecedor: CreateFornecedor): Observable<Fornecedor> {
    return this.http.post<Fornecedor>(this.url, fornecedor);
  }

  atualizar(id: number, fornecedor: UpdateFornecedor): Observable<Fornecedor> {
    return this.http.put<Fornecedor>(`${this.url}/${id}`, fornecedor);
  }

  excluir(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}

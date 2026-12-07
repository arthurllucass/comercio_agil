import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, map } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Pagina } from '../models/api.model';
import { CreateProduto, Produto, ProdutoFiltro, UpdateProduto } from '../models/produto.model';
import { parametrosDeListagem } from '../utils/paginacao';

@Injectable({ providedIn: 'root' })
export class ProdutoService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/produtos`;

  listar(filtro: ProdutoFiltro, pagina = 0, tamanho = 10): Observable<Pagina<Produto>> {
    return this.http.get<Pagina<Produto>>(this.url, { params: parametrosDeListagem(filtro, pagina, tamanho) });
  }

  listarTodos(filtro: ProdutoFiltro): Observable<Produto[]> {
    return this.http
      .get<Pagina<Produto>>(this.url, { params: parametrosDeListagem(filtro, 0, 100, 'nome') })
      .pipe(map((pagina) => pagina.content));
  }

  criar(produto: CreateProduto): Observable<Produto> {
    return this.http.post<Produto>(this.url, produto);
  }

  atualizar(id: number, produto: UpdateProduto): Observable<Produto> {
    return this.http.put<Produto>(`${this.url}/${id}`, produto);
  }

  excluir(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}

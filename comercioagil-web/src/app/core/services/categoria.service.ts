import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Pagina } from '../models/api.model';
import { Categoria, CategoriaFiltro, CreateCategoria, UpdateCategoria } from '../models/categoria.model';
import { TAMANHO_PAGINA_MAXIMO, buscarTodasAsPaginas, parametrosDeListagem } from '../utils/paginacao';

@Injectable({ providedIn: 'root' })
export class CategoriaService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/categorias`;

  listar(filtro: CategoriaFiltro, pagina = 0, tamanho = 10): Observable<Pagina<Categoria>> {
    return this.http.get<Pagina<Categoria>>(this.url, {
      params: parametrosDeListagem(filtro, pagina, tamanho),
    });
  }

  listarTodas(filtro: CategoriaFiltro): Observable<Categoria[]> {
    return buscarTodasAsPaginas((pagina) =>
      this.http.get<Pagina<Categoria>>(this.url, {
        params: parametrosDeListagem(filtro, pagina, TAMANHO_PAGINA_MAXIMO, 'nome'),
      }),
    );
  }

  criar(categoria: CreateCategoria): Observable<Categoria> {
    return this.http.post<Categoria>(this.url, categoria);
  }

  atualizar(id: number, categoria: UpdateCategoria): Observable<Categoria> {
    return this.http.put<Categoria>(`${this.url}/${id}`, categoria);
  }

  excluir(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}

import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Pagina } from '../models/api.model';
import { Categoria, CategoriaFiltro, CreateCategoria, UpdateCategoria } from '../models/categoria.model';

@Injectable({ providedIn: 'root' })
export class CategoriaService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/categorias`;

  listar(filtro: CategoriaFiltro, pagina = 0, tamanho = 10): Observable<Pagina<Categoria>> {
    let params = new HttpParams().set('page', pagina).set('size', tamanho);
    for (const [chave, valor] of Object.entries(filtro)) {
      if (valor) {
        params = params.set(chave, valor);
      }
    }
    return this.http.get<Pagina<Categoria>>(this.url, { params });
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

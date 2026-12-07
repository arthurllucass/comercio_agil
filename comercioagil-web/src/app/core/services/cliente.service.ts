import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, map } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Pagina } from '../models/api.model';
import { Cliente, ClienteFiltro, CreateCliente, UpdateCliente } from '../models/cliente.model';
import { parametrosDeListagem } from '../utils/paginacao';

@Injectable({ providedIn: 'root' })
export class ClienteService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/clientes`;

  listar(filtro: ClienteFiltro, pagina = 0, tamanho = 10): Observable<Pagina<Cliente>> {
    return this.http.get<Pagina<Cliente>>(this.url, { params: parametrosDeListagem(filtro, pagina, tamanho) });
  }

  listarTodos(filtro: ClienteFiltro): Observable<Cliente[]> {
    return this.http
      .get<Pagina<Cliente>>(this.url, { params: parametrosDeListagem(filtro, 0, 100, 'nome') })
      .pipe(map((pagina) => pagina.content));
  }

  buscar(id: number): Observable<Cliente> {
    return this.http.get<Cliente>(`${this.url}/${id}`);
  }

  criar(cliente: CreateCliente): Observable<Cliente> {
    return this.http.post<Cliente>(this.url, cliente);
  }

  atualizar(id: number, cliente: UpdateCliente): Observable<Cliente> {
    return this.http.put<Cliente>(`${this.url}/${id}`, cliente);
  }

  excluir(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}

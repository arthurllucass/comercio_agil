import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Pagina } from '../models/api.model';
import { CreateUsuario, UpdateUsuario, Usuario, UsuarioFiltro } from '../models/usuario.model';
import { TAMANHO_PAGINA_MAXIMO, buscarTodasAsPaginas, parametrosDeListagem } from '../utils/paginacao';

@Injectable({ providedIn: 'root' })
export class UsuarioService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/usuarios`;
  private readonly urlAuth = `${environment.apiUrl}/auth`;

  listar(filtro: UsuarioFiltro, pagina = 0, tamanho = 10): Observable<Pagina<Usuario>> {
    return this.http.get<Pagina<Usuario>>(this.url, {
      params: parametrosDeListagem(filtro, pagina, tamanho),
    });
  }

  listarTodos(filtro: UsuarioFiltro): Observable<Usuario[]> {
    return buscarTodasAsPaginas((pagina) =>
      this.http.get<Pagina<Usuario>>(this.url, {
        params: parametrosDeListagem(filtro, pagina, TAMANHO_PAGINA_MAXIMO, 'nome'),
      }),
    );
  }

  criar(usuario: CreateUsuario): Observable<Usuario> {
    return this.http.post<Usuario>(`${this.urlAuth}/register`, usuario);
  }

  atualizar(id: number, usuario: UpdateUsuario): Observable<Usuario> {
    return this.http.put<Usuario>(`${this.url}/${id}`, usuario);
  }

  excluir(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }

  redefinirSenha(id: number, novaSenha: string): Observable<void> {
    return this.http.put<void>(`${this.urlAuth}/users/${id}/reset-password`, { novaSenha });
  }
}

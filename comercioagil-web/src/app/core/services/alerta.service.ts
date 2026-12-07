import { HttpClient } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import {
  EMPTY,
  Observable,
  expand,
  finalize,
  from,
  last,
  map,
  mergeMap,
  switchMap,
  tap,
  toArray,
} from 'rxjs';
import { environment } from '../../../environments/environment';
import { Alerta, AlertaFiltro } from '../models/alerta.model';
import { Pagina } from '../models/api.model';
import { parametrosDeListagem } from '../utils/paginacao';
import { AuthService } from './auth.service';

const NAO_LIDOS: AlertaFiltro = { status: 'ATIVO', visualizado: false };

@Injectable({ providedIn: 'root' })
export class AlertaService {
  private readonly http = inject(HttpClient);
  private readonly authService = inject(AuthService);
  private readonly url = `${environment.apiUrl}/alertas`;

  readonly naoLidos = signal(0);

  listar(filtro: AlertaFiltro, pagina = 0, tamanho = 10): Observable<Pagina<Alerta>> {
    return this.http.get<Pagina<Alerta>>(this.url, {
      params: parametrosDeListagem(filtro, pagina, tamanho, 'dataGeracao,desc'),
    });
  }

  marcarComoVisualizado(id: number): Observable<Alerta> {
    return this.patchVisualizado(id).pipe(tap(() => this.atualizarNaoLidos()));
  }

  marcarTodosComoVisualizados(): Observable<void> {
    const buscarNaoLidos = () =>
      this.listar(NAO_LIDOS, 0, 100).pipe(map((pagina) => pagina.content));
    return buscarNaoLidos().pipe(
      expand((alertas) =>
        alertas.length === 0
          ? EMPTY
          : from(alertas).pipe(
              mergeMap((alerta) => this.patchVisualizado(alerta.id), 5),
              toArray(),
              switchMap(() => buscarNaoLidos()),
            ),
      ),
      last(),
      map(() => undefined),
      finalize(() => this.atualizarNaoLidos()),
    );
  }

  atualizarNaoLidos(): void {
    if (this.authService.usuario()?.role !== 'ADMIN') {
      this.naoLidos.set(0);
      return;
    }
    this.listar(NAO_LIDOS, 0, 1).subscribe({
      next: (pagina) => this.naoLidos.set(pagina.page.totalElements),
      error: () => this.naoLidos.set(0),
    });
  }

  private patchVisualizado(id: number): Observable<Alerta> {
    return this.http.patch<Alerta>(`${this.url}/${id}/visualizado`, null);
  }
}

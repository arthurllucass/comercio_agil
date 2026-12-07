import { HttpParams } from '@angular/common/http';
import { EMPTY, Observable, expand, reduce } from 'rxjs';
import { Pagina } from '../models/api.model';

export function parametrosDeListagem(
  filtro: object,
  pagina: number,
  tamanho: number,
  ordenacao = 'id,desc',
): HttpParams {
  let params = new HttpParams().set('page', pagina).set('size', tamanho).set('sort', ordenacao);
  const [campo, direcao = 'asc'] = ordenacao.split(',');
  if (campo !== 'id') {
    params = params.append('sort', `id,${direcao}`);
  }
  for (const [chave, valor] of Object.entries(filtro)) {
    if (valor !== undefined && valor !== null && valor !== '') {
      params = params.set(chave, String(valor));
    }
  }
  return params;
}

export function paginarLocal<T>(itens: T[], pagina: number, tamanho: number): Pagina<T> {
  const totalPages = Math.ceil(itens.length / tamanho);
  const numero = Math.min(pagina, Math.max(totalPages - 1, 0));
  return {
    content: itens.slice(numero * tamanho, (numero + 1) * tamanho),
    page: { size: tamanho, number: numero, totalElements: itens.length, totalPages },
  };
}

export const TAMANHO_PAGINA_MAXIMO = 100;

export function buscarTodasAsPaginas<T>(buscarPagina: (pagina: number) => Observable<Pagina<T>>): Observable<T[]> {
  return buscarPagina(0).pipe(
    expand((resposta) =>
      resposta.page.number + 1 < resposta.page.totalPages ? buscarPagina(resposta.page.number + 1) : EMPTY,
    ),
    reduce((itens, resposta) => [...itens, ...resposta.content], [] as T[]),
  );
}

import { HttpParams } from '@angular/common/http';
import { Pagina } from '../models/api.model';

export function parametrosDeListagem(
  filtro: object,
  pagina: number,
  tamanho: number,
  ordenacao = 'id,desc',
): HttpParams {
  let params = new HttpParams().set('page', pagina).set('size', tamanho).set('sort', ordenacao);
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

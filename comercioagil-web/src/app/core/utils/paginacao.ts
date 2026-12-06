import { HttpParams } from '@angular/common/http';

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

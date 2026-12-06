import { HttpErrorResponse } from '@angular/common/http';
import { ErroApi } from '../models/api.model';

export function mensagemDeErro(
  erro: HttpErrorResponse,
  padrao = 'Não foi possível concluir a operação. Tente novamente.',
): string {
  if (erro.status === 0 || erro.status >= 500) {
    return 'Não foi possível conectar ao servidor. Tente novamente em instantes.';
  }
  return (erro.error as ErroApi | null)?.error ?? padrao;
}

export function errosDeCampo(erro: HttpErrorResponse): Record<string, string> {
  const lista = (erro.error as ErroApi | null)?.errors ?? [];
  return Object.fromEntries(lista.map((item) => [item.field, item.message]));
}

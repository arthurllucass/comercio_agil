import { HttpErrorResponse } from '@angular/common/http';
import { ErroApi } from '../models/api.model';

export function mensagemDeErro(
  erro: HttpErrorResponse,
  padrao = 'Não foi possível concluir a operação. Tente novamente.',
): string {
  const corpo = erro.error as ErroApi | null;
  if (erro.status === 0 || erro.status === 502 || erro.status === 504) {
    return MENSAGEM_SEM_CONEXAO;
  }
  if (erro.status === 503) {
    return corpo?.message ? corpo.error : MENSAGEM_SEM_CONEXAO;
  }
  if (erro.status >= 500) {
    return MENSAGEM_ERRO_SERVIDOR;
  }
  return corpo?.error ?? padrao;
}

export const MENSAGEM_SEM_CONEXAO = 'Não foi possível conectar ao servidor. Tente novamente em instantes.';
export const MENSAGEM_ERRO_SERVIDOR = 'Ocorreu um erro inesperado no servidor. Tente novamente mais tarde.';

export function errosDeCampo(erro: HttpErrorResponse): Record<string, string> {
  const lista = (erro.error as ErroApi | null)?.errors ?? [];
  return Object.fromEntries(lista.map((item) => [item.field, item.message]));
}

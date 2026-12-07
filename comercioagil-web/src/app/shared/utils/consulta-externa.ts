import { HttpErrorResponse } from '@angular/common/http';
import { ErroApi } from '../../core/models/api.model';
import { Empresa } from '../../core/models/empresa.model';
import { GrupoEndereco } from '../components/campos-endereco/campos-endereco';
import { limpar } from './mascara';

export function mensagemDeConsulta(erro: HttpErrorResponse, documento: 'CEP' | 'CNPJ'): string {
  if (erro.status === 404) {
    return `${documento} não encontrado na consulta. Preencha os dados manualmente.`;
  }
  if (erro.status === 400) {
    return (erro.error as ErroApi | null)?.error ?? `${documento} inválido.`;
  }
  return `Não foi possível consultar o ${documento} agora. Preencha os dados manualmente.`;
}

export function preencherEnderecoDaEmpresa(grupo: GrupoEndereco, empresa: Empresa): void {
  const atual = grupo.getRawValue();
  grupo.patchValue(
    {
      cep: empresa.cep ? limpar(empresa.cep, 'cep') : atual.cep,
      logradouro: empresa.logradouro ?? atual.logradouro,
      numero: empresa.numero ?? atual.numero,
      complemento: empresa.complemento ?? atual.complemento,
      bairro: empresa.bairro ?? atual.bairro,
      cidade: empresa.cidade ?? atual.cidade,
      uf: empresa.uf?.toUpperCase() ?? atual.uf,
    },
    { emitEvent: false },
  );
}

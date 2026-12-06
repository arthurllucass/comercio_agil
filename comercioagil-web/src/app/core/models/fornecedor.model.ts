import { Status } from './api.model';

export interface Fornecedor {
  id: number;
  razaoSocial: string;
  cnpj: string;
  email: string | null;
  telefone: string;
  cep: string;
  logradouro: string;
  numero: string;
  complemento: string | null;
  bairro: string;
  cidade: string;
  uf: string;
  status: Status;
  dataCriacao: string;
}

export interface CreateFornecedor {
  razaoSocial: string;
  cnpj: string;
  email: string | null;
  telefone: string;
  cep: string;
  logradouro: string;
  numero: string;
  complemento: string | null;
  bairro: string;
  cidade: string;
  uf: string;
}

export interface UpdateFornecedor extends CreateFornecedor {
  status: Status;
}

export interface FornecedorFiltro {
  busca?: string;
  uf?: string;
  status?: Status;
}

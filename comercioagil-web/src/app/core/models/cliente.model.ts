import { Status } from './api.model';

export type ClientType = 'PESSOA_FISICA' | 'PESSOA_JURIDICA';

export const TIPOS_CLIENTE: Record<ClientType, string> = {
  PESSOA_FISICA: 'Pessoa física',
  PESSOA_JURIDICA: 'Pessoa jurídica',
};

export interface Cliente {
  id: number;
  nome: string;
  tipo: ClientType;
  documento: string;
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

export interface CreateCliente {
  nome: string;
  tipo: ClientType;
  documento: string;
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

export interface UpdateCliente extends CreateCliente {
  status: Status;
}

export interface ClienteFiltro {
  busca?: string;
  tipo?: ClientType;
  status?: Status;
}

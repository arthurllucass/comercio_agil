import { Status } from './api.model';

export interface Servico {
  id: number;
  nome: string;
  descricao: string;
  preco: number;
  categoriaId: number;
  categoriaNome: string;
  status: Status;
  dataCriacao: string;
}

export interface CreateServico {
  nome: string;
  descricao: string;
  preco: number;
  categoriaId: number;
}

export interface UpdateServico extends CreateServico {
  status: Status;
}

export interface ServicoFiltro {
  nome?: string;
  categoriaId?: number;
  status?: Status;
}

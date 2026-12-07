import { Status } from './api.model';

export interface Produto {
  id: number;
  uuid: string;
  nome: string;
  descricao: string;
  preco: number;
  quantidadeEstoque: number;
  estoqueMinimo: number;
  categoriaId: number;
  status: Status;
  dataCriacao: string;
}

export interface CreateProduto {
  nome: string;
  descricao: string;
  preco: number;
  quantidadeEstoque: number;
  estoqueMinimo: number;
  categoriaId: number;
}

export interface UpdateProduto extends CreateProduto {
  status: Status;
}

export interface ProdutoFiltro {
  nome?: string;
  categoriaId?: number;
  status?: Status;
}

import { Status } from './api.model';

export type CategoryType = 'PRODUTO' | 'SERVICO' | 'DESPESA';

export const TIPOS_CATEGORIA: Record<CategoryType, string> = {
  PRODUTO: 'Produto',
  SERVICO: 'Serviço',
  DESPESA: 'Despesa',
};

export interface Categoria {
  id: number;
  nome: string;
  descricao: string | null;
  tipo: CategoryType;
  status: Status;
}

export interface CreateCategoria {
  nome: string;
  descricao: string | null;
  tipo: CategoryType;
}

export interface UpdateCategoria extends CreateCategoria {
  status: Status;
}

export interface CategoriaFiltro {
  nome?: string;
  tipo?: CategoryType;
  status?: Status;
}

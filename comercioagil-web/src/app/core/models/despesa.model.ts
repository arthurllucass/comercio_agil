import { PaymentStatus } from './venda.model';

export interface Despesa {
  id: number;
  descricao: string;
  valor: number;
  dataDespesa: string;
  dataPagamento: string | null;
  statusPagamento: PaymentStatus;
  categoriaId: number;
  categoriaNome: string;
  usuarioId: number;
  usuarioNome: string;
  dataCriacao: string;
}

export interface CreateDespesa {
  descricao: string;
  valor: number;
  dataDespesa: string;
  dataPagamento: string | null;
  statusPagamento: PaymentStatus;
  categoriaId: number;
}

export type UpdateDespesa = CreateDespesa;

export interface DespesaFiltro {
  descricao?: string;
  categoriaId?: number;
  dataInicio?: string;
  dataFim?: string;
  statusPagamento?: PaymentStatus;
}

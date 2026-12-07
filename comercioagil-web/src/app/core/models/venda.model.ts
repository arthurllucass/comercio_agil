export type SaleStatus = 'CONCLUIDA' | 'CANCELADA';
export type PaymentStatus = 'PENDENTE' | 'PAGO';

export interface ItemVenda {
  id: number;
  produtoId: number | null;
  produtoNome: string | null;
  servicoId: number | null;
  servicoNome: string | null;
  quantidade: number;
  precoUnitario: number;
  subtotal: number;
}

export interface Venda {
  id: number;
  clienteId: number;
  clienteNome: string;
  usuarioId: number;
  usuarioNome: string;
  dataVenda: string;
  valorTotal: number;
  status: SaleStatus;
  statusPagamento: PaymentStatus;
  itens: ItemVenda[];
}

export interface CreateItemVenda {
  produtoId: number | null;
  servicoId: number | null;
  quantidade: number;
}

export interface CreateVenda {
  clienteId: number;
  statusPagamento: PaymentStatus;
  itens: CreateItemVenda[];
}

export interface VendaFiltro {
  dataInicio?: string;
  dataFim?: string;
  clienteId?: number;
  status?: SaleStatus;
  statusPagamento?: PaymentStatus;
  usuarioId?: number;
}

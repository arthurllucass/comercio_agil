export type MovementType = 'ENTRADA' | 'SAIDA';

export interface MovimentacaoEstoque {
  id: number;
  produtoId: number;
  produtoNome: string;
  fornecedorId: number | null;
  fornecedorNome: string | null;
  usuarioId: number;
  usuarioNome: string;
  tipo: MovementType;
  quantidade: number;
  dataMovimentacao: string;
}

export interface CreateMovimentacaoEstoque {
  produtoId: number;
  fornecedorId: number | null;
  tipo: MovementType;
  quantidade: number;
}

export interface MovimentacaoEstoqueFiltro {
  produtoId?: number;
  tipo?: MovementType;
  usuarioId?: number;
  dataInicio?: string;
  dataFim?: string;
}

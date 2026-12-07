export interface PeriodoRelatorio {
  dataInicio: string;
  dataFim: string;
}

export interface FaturamentoDiario {
  data: string;
  quantidadeVendas: number;
  valorFaturado: number;
  ticketMedio: number;
}

export interface Faturamento {
  dataInicio: string;
  dataFim: string;
  quantidadeVendas: number;
  valorFaturado: number;
  ticketMedio: number;
  mensagem: string | null;
  dias: FaturamentoDiario[];
}

export interface ProdutoMaisVendido {
  posicao: number;
  produtoId: number;
  nome: string;
  quantidadeVendida: number;
  valorVendido: number;
  numeroVendas: number;
}

export interface ProdutosMaisVendidos {
  dataInicio: string;
  dataFim: string;
  totalProdutos: number;
  quantidadeTotal: number;
  valorTotal: number;
  mensagem: string | null;
  produtos: ProdutoMaisVendido[];
}

export type ClasseAbc = 'A' | 'B' | 'C';

export interface ItemCurvaAbc {
  posicao: number;
  produtoId: number;
  nome: string;
  quantidadeVendida: number;
  valorVendido: number;
  participacao: number;
  participacaoAcumulada: number;
  classe: ClasseAbc;
  justificativa: string;
}

export interface CurvaAbc {
  dataInicio: string;
  dataFim: string;
  valorTotal: number;
  totalProdutos: number;
  regra: string;
  produtos: ItemCurvaAbc[];
}

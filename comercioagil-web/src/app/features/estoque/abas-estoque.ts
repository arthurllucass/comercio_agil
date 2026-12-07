import { AbaNavegacao } from '../../shared/components/abas-navegacao/abas-navegacao';

export const ABAS_ESTOQUE: AbaNavegacao[] = [
  { rotulo: 'Visão geral', rota: '/estoque', icone: 'bi-building' },
  { rotulo: 'Movimentações', rota: '/estoque/movimentacoes', icone: 'bi-arrow-left-right' },
  { rotulo: 'Fornecedores', rota: '/estoque/fornecedores', icone: 'bi-truck' },
];

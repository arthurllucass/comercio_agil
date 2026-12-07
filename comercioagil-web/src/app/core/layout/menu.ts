import { UserRole } from '../models/auth.model';

export interface ItemMenu {
  rotulo: string;
  icone: string;
  rota: string;
  perfis?: UserRole[];
  exato?: boolean;
}

export interface GrupoMenu {
  rotulo: string;
  itens: ItemMenu[];
}

export const MENU: GrupoMenu[] = [
  {
    rotulo: 'Comercial',
    itens: [
      { rotulo: 'Vendas', icone: 'bi-cart', rota: '/vendas' },
      { rotulo: 'Clientes', icone: 'bi-people', rota: '/clientes' },
      { rotulo: 'Produtos', icone: 'bi-box-seam', rota: '/produtos' },
      { rotulo: 'Serviços', icone: 'bi-tools', rota: '/servicos' },
    ],
  },
  {
    rotulo: 'Estoque',
    itens: [
      { rotulo: 'Visão geral', icone: 'bi-building', rota: '/estoque', exato: true },
      { rotulo: 'Movimentações', icone: 'bi-arrow-left-right', rota: '/estoque/movimentacoes' },
      { rotulo: 'Fornecedores', icone: 'bi-truck', rota: '/estoque/fornecedores' },
    ],
  },
  {
    rotulo: 'Financeiro',
    itens: [
      { rotulo: 'Despesas', icone: 'bi-receipt', rota: '/despesas', perfis: ['ADMIN'] },
      { rotulo: 'Relatórios', icone: 'bi-bar-chart', rota: '/relatorios', perfis: ['ADMIN'] },
    ],
  },
  {
    rotulo: 'Inteligência',
    itens: [{ rotulo: 'Alertas e recomendações', icone: 'bi-stars', rota: '/alertas', perfis: ['ADMIN'] }],
  },
  {
    rotulo: 'Administração',
    itens: [
      { rotulo: 'Categorias', icone: 'bi-tags', rota: '/categorias' },
      { rotulo: 'Usuários', icone: 'bi-person-gear', rota: '/usuarios', perfis: ['ADMIN'] },
    ],
  },
  {
    rotulo: 'Conta',
    itens: [{ rotulo: 'Meu perfil', icone: 'bi-person-circle', rota: '/perfil' }],
  },
];

export function rotaInicial(perfil: UserRole | undefined): string {
  const itens = MENU.flatMap((grupo) => grupo.itens);
  const permitido = itens.find((item) => !item.perfis || (perfil !== undefined && item.perfis.includes(perfil)));
  return permitido?.rota ?? '/perfil';
}

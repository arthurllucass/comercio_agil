import { inject } from '@angular/core';
import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';
import { guestGuard } from './core/guards/guest.guard';
import { perfilGuard } from './core/guards/perfil.guard';
import { rotaInicial } from './core/layout/menu';
import { Shell } from './core/layout/shell/shell';
import { AuthService } from './core/services/auth.service';

export const routes: Routes = [
  {
    path: 'login',
    canMatch: [guestGuard],
    loadComponent: () => import('./features/auth/login/login').then((m) => m.Login),
  },
  {
    path: '',
    component: Shell,
    canMatch: [authGuard],
    children: [
      {
        path: 'categorias',
        data: { grupo: 'Administração', titulo: 'Categorias' },
        loadComponent: () =>
          import('./features/categorias/categoria-lista/categoria-lista').then((m) => m.CategoriaLista),
      },
      {
        path: 'vendas',
        data: { grupo: 'Comercial', titulo: 'Vendas' },
        loadComponent: () => import('./features/vendas/venda-lista/venda-lista').then((m) => m.VendaLista),
      },
      {
        path: 'vendas/nova',
        data: { grupo: 'Comercial · Vendas', titulo: 'Nova venda', voltar: '/vendas' },
        loadComponent: () => import('./features/vendas/venda-nova/venda-nova').then((m) => m.VendaNova),
      },
      {
        path: 'vendas/:id',
        data: { grupo: 'Comercial · Vendas', titulo: 'Detalhe da venda', voltar: '/vendas' },
        loadComponent: () => import('./features/vendas/venda-detalhe/venda-detalhe').then((m) => m.VendaDetalhe),
      },
      {
        path: 'clientes',
        data: { grupo: 'Comercial', titulo: 'Clientes' },
        loadComponent: () => import('./features/clientes/cliente-lista/cliente-lista').then((m) => m.ClienteLista),
      },
      {
        path: 'produtos',
        data: { grupo: 'Comercial', titulo: 'Produtos' },
        loadComponent: () => import('./features/produtos/produto-lista/produto-lista').then((m) => m.ProdutoLista),
      },
      {
        path: 'servicos',
        data: { grupo: 'Comercial', titulo: 'Serviços' },
        loadComponent: () => import('./features/servicos/servico-lista/servico-lista').then((m) => m.ServicoLista),
      },
      {
        path: 'estoque',
        pathMatch: 'full',
        data: { grupo: 'Estoque', titulo: 'Visão geral' },
        loadComponent: () => import('./features/estoque/estoque-visao/estoque-visao').then((m) => m.EstoqueVisao),
      },
      {
        path: 'estoque/movimentacoes',
        data: { grupo: 'Estoque', titulo: 'Movimentações' },
        loadComponent: () =>
          import('./features/movimentacoes/movimentacao-lista/movimentacao-lista').then((m) => m.MovimentacaoLista),
      },
      {
        path: 'estoque/fornecedores',
        data: { grupo: 'Estoque', titulo: 'Fornecedores' },
        loadComponent: () =>
          import('./features/fornecedores/fornecedor-lista/fornecedor-lista').then((m) => m.FornecedorLista),
      },
      {
        path: 'despesas',
        canMatch: [perfilGuard('ADMIN')],
        data: { grupo: 'Financeiro', titulo: 'Despesas' },
        loadComponent: () => import('./features/despesas/despesa-lista/despesa-lista').then((m) => m.DespesaLista),
      },
      {
        path: 'alertas',
        canMatch: [perfilGuard('ADMIN')],
        data: { grupo: 'Inteligência', titulo: 'Alertas e recomendações' },
        loadComponent: () => import('./features/alertas/alerta-lista/alerta-lista').then((m) => m.AlertaLista),
      },
      {
        path: 'relatorios',
        canMatch: [perfilGuard('ADMIN')],
        data: { grupo: 'Financeiro', titulo: 'Relatórios' },
        loadComponent: () =>
          import('./features/relatorios/relatorio-pagina/relatorio-pagina').then((m) => m.RelatorioPagina),
      },
      {
        path: 'usuarios',
        canMatch: [perfilGuard('ADMIN')],
        data: { grupo: 'Administração', titulo: 'Usuários' },
        loadComponent: () => import('./features/usuarios/usuario-lista/usuario-lista').then((m) => m.UsuarioLista),
      },
      {
        path: 'perfil',
        data: { grupo: 'Conta', titulo: 'Meu perfil' },
        loadComponent: () => import('./features/perfil/perfil').then((m) => m.Perfil),
      },
      { path: '', pathMatch: 'full', redirectTo: () => rotaInicial(inject(AuthService).usuario()?.role) },
    ],
  },
  { path: '**', redirectTo: '' },
];

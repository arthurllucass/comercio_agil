import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, computed, inject, linkedSignal, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { Router } from '@angular/router';
import { forkJoin, map, of } from 'rxjs';
import { VendaFiltro } from '../../../core/models/venda.model';
import { AuthService } from '../../../core/services/auth.service';
import { ClienteService } from '../../../core/services/cliente.service';
import { UsuarioService } from '../../../core/services/usuario.service';
import { VendaService } from '../../../core/services/venda.service';
import { Aba, Abas } from '../../../shared/components/abas/abas';
import { Avatar } from '../../../shared/components/avatar/avatar';
import { Badge } from '../../../shared/components/badge/badge';
import { Botao } from '../../../shared/components/botao/botao';
import { BotaoIcone } from '../../../shared/components/botao-icone/botao-icone';
import { Filtro, OpcaoFiltro } from '../../../shared/components/filtro/filtro';
import { FiltroPeriodo, Periodo } from '../../../shared/components/filtro-periodo/filtro-periodo';
import { LinhaTabela } from '../../../shared/components/tabela/linha-tabela';
import { ColunaTabela, Tabela } from '../../../shared/components/tabela/tabela';
import { PAGAMENTO_VENDA, SITUACAO_VENDA } from '../venda-rotulos';

type AbaVenda = 'TODAS' | 'CONCLUIDAS' | 'CANCELADAS' | 'PENDENTES';

const FILTRO_DA_ABA: Record<AbaVenda, VendaFiltro> = {
  TODAS: {},
  CONCLUIDAS: { status: 'CONCLUIDA' },
  CANCELADAS: { status: 'CANCELADA' },
  PENDENTES: { status: 'CONCLUIDA', statusPagamento: 'PENDENTE' },
};

@Component({
  imports: [Abas, Avatar, Badge, Botao, BotaoIcone, CurrencyPipe, DatePipe, Filtro, FiltroPeriodo, LinhaTabela, Tabela],
  selector: 'app-venda-lista',
  styleUrl: './venda-lista.scss',
  templateUrl: './venda-lista.html',
})
export class VendaLista {
  private readonly vendaService = inject(VendaService);
  private readonly clienteService = inject(ClienteService);
  private readonly usuarioService = inject(UsuarioService);
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  protected readonly ehAdmin = computed(() => this.authService.usuario()?.role === 'ADMIN');
  protected readonly situacoes = SITUACAO_VENDA;
  protected readonly pagamentos = PAGAMENTO_VENDA;
  protected readonly colunas: ColunaTabela[] = [
    { rotulo: 'Data e hora', largura: '120px' },
    { rotulo: 'Cliente' },
    { rotulo: 'Itens', largura: '70px', centralizada: true },
    { rotulo: 'Responsável', largura: '19%' },
    { rotulo: 'Total', largura: '120px', direita: true },
    { rotulo: 'Pagamento', largura: '110px', centralizada: true },
    { rotulo: 'Situação', largura: '115px', centralizada: true },
  ];

  protected readonly aba = signal<AbaVenda>('TODAS');
  protected readonly clienteId = signal<number | undefined>(undefined);
  protected readonly usuarioId = signal<number | undefined>(undefined);
  protected readonly periodo = signal<Periodo>({});
  protected readonly tamanho = signal(10);

  private readonly filtroBase = computed<VendaFiltro>(() => ({
    clienteId: this.clienteId(),
    usuarioId: this.usuarioId(),
    dataInicio: this.periodo().inicio,
    dataFim: this.periodo().fim,
  }));

  private readonly filtro = computed<VendaFiltro>(() => ({ ...this.filtroBase(), ...FILTRO_DA_ABA[this.aba()] }));

  protected readonly pagina = linkedSignal({
    source: () => ({ filtro: this.filtro(), tamanho: this.tamanho() }),
    computation: () => 0,
  });

  protected readonly vendas = rxResource({
    params: () => ({ filtro: this.filtro(), pagina: this.pagina(), tamanho: this.tamanho() }),
    stream: ({ params }) => this.vendaService.listar(params.filtro, params.pagina, params.tamanho),
  });

  private readonly contagens = rxResource({
    params: () => this.filtroBase(),
    stream: ({ params }) =>
      forkJoin({
        TODAS: this.vendaService.listar({ ...params, ...FILTRO_DA_ABA.TODAS }, 0, 1),
        CONCLUIDAS: this.vendaService.listar({ ...params, ...FILTRO_DA_ABA.CONCLUIDAS }, 0, 1),
        CANCELADAS: this.vendaService.listar({ ...params, ...FILTRO_DA_ABA.CANCELADAS }, 0, 1),
        PENDENTES: this.vendaService.listar({ ...params, ...FILTRO_DA_ABA.PENDENTES }, 0, 1),
      }).pipe(
        map((resultado) => ({
          TODAS: resultado.TODAS.page.totalElements,
          CONCLUIDAS: resultado.CONCLUIDAS.page.totalElements,
          CANCELADAS: resultado.CANCELADAS.page.totalElements,
          PENDENTES: resultado.PENDENTES.page.totalElements,
        })),
      ),
  });

  protected readonly abas = computed<Aba<AbaVenda>[]>(() => {
    const contagem = this.contagens.value();
    return [
      { rotulo: 'Todas', valor: 'TODAS', icone: 'bi-list-ul', contagem: contagem?.TODAS },
      { rotulo: 'Concluídas', valor: 'CONCLUIDAS', icone: 'bi-check-circle', contagem: contagem?.CONCLUIDAS },
      { rotulo: 'Canceladas', valor: 'CANCELADAS', icone: 'bi-x-circle', contagem: contagem?.CANCELADAS },
      { rotulo: 'Pagamento pendente', valor: 'PENDENTES', icone: 'bi-clock', contagem: contagem?.PENDENTES },
    ];
  });

  protected readonly clientes = rxResource({
    stream: () => this.clienteService.listarTodos({}),
  });

  protected readonly opcoesCliente = computed<OpcaoFiltro<number>[]>(() =>
    (this.clientes.value() ?? []).map((cliente) => ({
      rotulo: cliente.status === 'ATIVO' ? cliente.nome : `${cliente.nome} (inativo)`,
      valor: cliente.id,
    })),
  );

  private readonly usuarios = rxResource({
    params: () => ({ admin: this.ehAdmin() }),
    stream: ({ params }) => (params.admin ? this.usuarioService.listarTodos({}) : of([])),
  });

  protected readonly opcoesUsuario = computed<OpcaoFiltro<number>[]>(() =>
    (this.usuarios.value() ?? []).map((usuario) => ({ rotulo: usuario.nome, valor: usuario.id })),
  );

  protected nova(): void {
    this.router.navigate(['/vendas/nova']);
  }

  protected abrir(id: number): void {
    this.router.navigate(['/vendas', id]);
  }
}

import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, computed, inject, linkedSignal, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { Despesa, DespesaFiltro } from '../../../core/models/despesa.model';
import { PaymentStatus } from '../../../core/models/venda.model';
import { CategoriaService } from '../../../core/services/categoria.service';
import { ConfirmacaoService } from '../../../core/services/confirmacao.service';
import { DespesaService } from '../../../core/services/despesa.service';
import { ToastService } from '../../../core/services/toast.service';
import { Badge } from '../../../shared/components/badge/badge';
import { BlocoIcone } from '../../../shared/components/bloco-icone/bloco-icone';
import { Botao } from '../../../shared/components/botao/botao';
import { BotaoIcone } from '../../../shared/components/botao-icone/botao-icone';
import { CampoBusca } from '../../../shared/components/campo-busca/campo-busca';
import { Filtro, OpcaoFiltro } from '../../../shared/components/filtro/filtro';
import { FiltroPeriodo, Periodo } from '../../../shared/components/filtro-periodo/filtro-periodo';
import { LinhaTabela } from '../../../shared/components/tabela/linha-tabela';
import { ColunaTabela, Tabela } from '../../../shared/components/tabela/tabela';
import { DespesaDetalhe } from '../despesa-detalhe/despesa-detalhe';
import { DespesaForm } from '../despesa-form/despesa-form';

@Component({
  imports: [
    Badge,
    BlocoIcone,
    Botao,
    BotaoIcone,
    CampoBusca,
    CurrencyPipe,
    DatePipe,
    DespesaDetalhe,
    DespesaForm,
    Filtro,
    FiltroPeriodo,
    LinhaTabela,
    Tabela,
  ],
  selector: 'app-despesa-lista',
  styleUrl: './despesa-lista.scss',
  templateUrl: './despesa-lista.html',
})
export class DespesaLista {
  private readonly despesaService = inject(DespesaService);
  private readonly categoriaService = inject(CategoriaService);
  private readonly confirmacao = inject(ConfirmacaoService);
  private readonly toast = inject(ToastService);

  protected readonly colunas: ColunaTabela[] = [
    { rotulo: 'Despesa' },
    { rotulo: 'Valor', largura: '130px', direita: true },
    { rotulo: 'Data da despesa', largura: '130px', centralizada: true },
    { rotulo: 'Data do pagamento', largura: '140px', centralizada: true },
    { rotulo: 'Pagamento', largura: '120px', centralizada: true },
    { rotulo: 'Responsável', largura: '180px' },
  ];

  protected readonly opcoesPagamento: OpcaoFiltro<PaymentStatus>[] = [
    { rotulo: 'Pago', valor: 'PAGO' },
    { rotulo: 'Pendente', valor: 'PENDENTE' },
  ];

  protected readonly descricao = signal('');
  protected readonly categoriaId = signal<number | undefined>(undefined);
  protected readonly periodo = signal<Periodo>({});
  protected readonly statusPagamento = signal<PaymentStatus | undefined>(undefined);
  protected readonly tamanho = signal(10);

  private readonly filtro = computed<DespesaFiltro>(() => ({
    descricao: this.descricao(),
    categoriaId: this.categoriaId(),
    dataInicio: this.periodo().inicio,
    dataFim: this.periodo().fim,
    statusPagamento: this.statusPagamento(),
  }));

  protected readonly pagina = linkedSignal({
    source: () => ({ filtro: this.filtro(), tamanho: this.tamanho() }),
    computation: () => 0,
  });

  protected readonly despesas = rxResource({
    params: () => ({ filtro: this.filtro(), pagina: this.pagina(), tamanho: this.tamanho() }),
    stream: ({ params }) =>
      this.despesaService.listar(params.filtro, params.pagina, params.tamanho),
  });

  protected readonly categorias = rxResource({
    stream: () => this.categoriaService.listarTodas({ tipo: 'DESPESA' }),
  });

  protected readonly opcoesCategoria = computed<OpcaoFiltro<number>[]>(() =>
    (this.categorias.value() ?? []).map((categoria) => ({
      rotulo: categoria.status === 'ATIVO' ? categoria.nome : `${categoria.nome} (inativa)`,
      valor: categoria.id,
    })),
  );

  protected readonly formulario = signal<{ despesa: Despesa | null } | null>(null);
  protected readonly detalhe = signal<Despesa | null>(null);

  protected novo(): void {
    this.formulario.set({ despesa: null });
  }

  protected editar(despesa: Despesa): void {
    this.detalhe.set(null);
    this.formulario.set({ despesa });
  }

  protected aoSalvar(): void {
    this.formulario.set(null);
    this.despesas.reload();
  }

  protected async excluir(despesa: Despesa): Promise<void> {
    const excluido = await this.confirmacao.confirmar({
      titulo: 'Excluir registro?',
      descricao: `“${despesa.descricao}” será removida permanentemente. Esta ação não poderá ser desfeita.`,
      acao: () => this.despesaService.excluir(despesa.id),
    });
    if (!excluido) {
      return;
    }
    this.toast.mostrar('Registro excluído com sucesso.');
    const eraOUnicoDaPagina = this.despesas.value()?.content.length === 1;
    if (eraOUnicoDaPagina && this.pagina() > 0) {
      this.pagina.update((pagina) => pagina - 1);
    } else {
      this.despesas.reload();
    }
  }
}

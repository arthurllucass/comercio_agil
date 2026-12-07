import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, computed, inject, linkedSignal, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { Status } from '../../../core/models/api.model';
import { Servico, ServicoFiltro } from '../../../core/models/servico.model';
import { AuthService } from '../../../core/services/auth.service';
import { CategoriaService } from '../../../core/services/categoria.service';
import { ConfirmacaoService } from '../../../core/services/confirmacao.service';
import { ServicoService } from '../../../core/services/servico.service';
import { ToastService } from '../../../core/services/toast.service';
import { Badge } from '../../../shared/components/badge/badge';
import { BlocoIcone } from '../../../shared/components/bloco-icone/bloco-icone';
import { Botao } from '../../../shared/components/botao/botao';
import { BotaoIcone } from '../../../shared/components/botao-icone/botao-icone';
import { CampoBusca } from '../../../shared/components/campo-busca/campo-busca';
import { Filtro, OpcaoFiltro } from '../../../shared/components/filtro/filtro';
import { FiltroSituacao } from '../../../shared/components/filtro-situacao/filtro-situacao';
import { LinhaTabela } from '../../../shared/components/tabela/linha-tabela';
import { ColunaTabela, Tabela } from '../../../shared/components/tabela/tabela';
import { ServicoDetalhe } from '../servico-detalhe/servico-detalhe';
import { ServicoForm } from '../servico-form/servico-form';

@Component({
  imports: [
    Badge,
    BlocoIcone,
    Botao,
    BotaoIcone,
    CampoBusca,
    CurrencyPipe,
    DatePipe,
    Filtro,
    FiltroSituacao,
    LinhaTabela,
    ServicoDetalhe,
    ServicoForm,
    Tabela,
  ],
  selector: 'app-servico-lista',
  styleUrl: './servico-lista.scss',
  templateUrl: './servico-lista.html',
})
export class ServicoLista {
  private readonly servicoService = inject(ServicoService);
  private readonly categoriaService = inject(CategoriaService);
  private readonly authService = inject(AuthService);
  private readonly confirmacao = inject(ConfirmacaoService);
  private readonly toast = inject(ToastService);

  protected readonly ehAdmin = computed(() => this.authService.usuario()?.role === 'ADMIN');
  protected readonly colunas: ColunaTabela[] = [
    { rotulo: 'Serviço', largura: '24%' },
    { rotulo: 'Descrição' },
    { rotulo: 'Categoria', largura: '150px' },
    { rotulo: 'Preço', largura: '120px', direita: true },
    { rotulo: 'Situação', largura: '110px', centralizada: true },
    { rotulo: 'Cadastro', largura: '110px', centralizada: true },
  ];

  protected readonly nome = signal('');
  protected readonly categoriaId = signal<number | undefined>(undefined);
  protected readonly status = signal<Status | undefined>(undefined);
  protected readonly tamanho = signal(10);

  private readonly filtro = computed<ServicoFiltro>(() => ({
    nome: this.nome(),
    categoriaId: this.categoriaId(),
    status: this.status(),
  }));

  protected readonly pagina = linkedSignal({
    source: () => ({ filtro: this.filtro(), tamanho: this.tamanho() }),
    computation: () => 0,
  });

  protected readonly servicos = rxResource({
    params: () => ({ filtro: this.filtro(), pagina: this.pagina(), tamanho: this.tamanho() }),
    stream: ({ params }) => this.servicoService.listar(params.filtro, params.pagina, params.tamanho),
  });

  protected readonly categorias = rxResource({
    stream: () => this.categoriaService.listarTodas({ tipo: 'SERVICO' }),
  });

  protected readonly opcoesCategoria = computed<OpcaoFiltro<number>[]>(() =>
    (this.categorias.value() ?? []).map((categoria) => ({
      rotulo: categoria.status === 'ATIVO' ? categoria.nome : `${categoria.nome} (inativa)`,
      valor: categoria.id,
    })),
  );

  protected readonly formulario = signal<{ servico: Servico | null } | null>(null);
  protected readonly detalhe = signal<Servico | null>(null);

  protected novo(): void {
    this.formulario.set({ servico: null });
  }

  protected editar(servico: Servico): void {
    this.detalhe.set(null);
    this.formulario.set({ servico });
  }

  protected aoSalvar(): void {
    this.formulario.set(null);
    this.servicos.reload();
  }

  protected async excluir(servico: Servico): Promise<void> {
    const excluido = await this.confirmacao.confirmar({
      titulo: 'Excluir registro?',
      descricao: `“${servico.nome}” será removido permanentemente. Esta ação não poderá ser desfeita.`,
      acao: () => this.servicoService.excluir(servico.id),
    });
    if (!excluido) {
      return;
    }
    this.toast.mostrar('Registro excluído com sucesso.');
    const eraOUnicoDaPagina = this.servicos.value()?.content.length === 1;
    if (eraOUnicoDaPagina && this.pagina() > 0) {
      this.pagina.update((pagina) => pagina - 1);
    } else {
      this.servicos.reload();
    }
  }
}

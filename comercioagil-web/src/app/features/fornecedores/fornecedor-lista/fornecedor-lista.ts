import { DatePipe } from '@angular/common';
import { Component, computed, inject, linkedSignal, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { Status } from '../../../core/models/api.model';
import { Fornecedor, FornecedorFiltro } from '../../../core/models/fornecedor.model';
import { AuthService } from '../../../core/services/auth.service';
import { ConfirmacaoService } from '../../../core/services/confirmacao.service';
import { FornecedorService } from '../../../core/services/fornecedor.service';
import { ToastService } from '../../../core/services/toast.service';
import { AbasNavegacao } from '../../../shared/components/abas-navegacao/abas-navegacao';
import { Badge } from '../../../shared/components/badge/badge';
import { BlocoIcone } from '../../../shared/components/bloco-icone/bloco-icone';
import { Botao } from '../../../shared/components/botao/botao';
import { BotaoIcone } from '../../../shared/components/botao-icone/botao-icone';
import { CampoBusca } from '../../../shared/components/campo-busca/campo-busca';
import { Filtro, OpcaoFiltro } from '../../../shared/components/filtro/filtro';
import { FiltroSituacao } from '../../../shared/components/filtro-situacao/filtro-situacao';
import { LinhaTabela } from '../../../shared/components/tabela/linha-tabela';
import { ColunaTabela, Tabela } from '../../../shared/components/tabela/tabela';
import { DocumentoPipe } from '../../../shared/pipes/documento.pipe';
import { UFS } from '../../../shared/utils/uf';
import { ABAS_ESTOQUE } from '../../estoque/abas-estoque';
import { FornecedorDetalhe } from '../fornecedor-detalhe/fornecedor-detalhe';
import { FornecedorForm } from '../fornecedor-form/fornecedor-form';

@Component({
  imports: [
    AbasNavegacao,
    Badge,
    BlocoIcone,
    Botao,
    BotaoIcone,
    CampoBusca,
    DatePipe,
    DocumentoPipe,
    Filtro,
    FiltroSituacao,
    FornecedorDetalhe,
    FornecedorForm,
    LinhaTabela,
    Tabela,
  ],
  selector: 'app-fornecedor-lista',
  styleUrl: './fornecedor-lista.scss',
  templateUrl: './fornecedor-lista.html',
})
export class FornecedorLista {
  private readonly fornecedorService = inject(FornecedorService);
  private readonly authService = inject(AuthService);
  private readonly confirmacao = inject(ConfirmacaoService);
  private readonly toast = inject(ToastService);

  protected readonly abasEstoque = ABAS_ESTOQUE;
  protected readonly ehAdmin = computed(() => this.authService.usuario()?.role === 'ADMIN');
  protected readonly colunas: ColunaTabela[] = [
    { rotulo: 'Razão social' },
    { rotulo: 'CNPJ', largura: '190px' },
    { rotulo: 'Telefone', largura: '150px' },
    { rotulo: 'Cidade / UF', largura: '18%' },
    { rotulo: 'Situação', largura: '110px', centralizada: true },
    { rotulo: 'Cadastro', largura: '110px', centralizada: true },
  ];
  protected readonly opcoesUf: OpcaoFiltro<string>[] = UFS.map((uf) => ({ rotulo: uf, valor: uf }));

  protected readonly busca = signal('');
  protected readonly uf = signal<string | undefined>(undefined);
  protected readonly status = signal<Status | undefined>(undefined);
  protected readonly tamanho = signal(10);

  private readonly filtro = computed<FornecedorFiltro>(() => ({
    busca: this.busca(),
    uf: this.uf(),
    status: this.status(),
  }));

  protected readonly pagina = linkedSignal({
    source: () => ({ filtro: this.filtro(), tamanho: this.tamanho() }),
    computation: () => 0,
  });

  protected readonly fornecedores = rxResource({
    params: () => ({ filtro: this.filtro(), pagina: this.pagina(), tamanho: this.tamanho() }),
    stream: ({ params }) => this.fornecedorService.listar(params.filtro, params.pagina, params.tamanho),
  });

  protected readonly formulario = signal<{ fornecedor: Fornecedor | null } | null>(null);
  protected readonly detalhe = signal<Fornecedor | null>(null);

  protected novo(): void {
    this.formulario.set({ fornecedor: null });
  }

  protected editar(fornecedor: Fornecedor): void {
    this.detalhe.set(null);
    this.formulario.set({ fornecedor });
  }

  protected aoSalvar(): void {
    this.formulario.set(null);
    this.fornecedores.reload();
  }

  protected async excluir(fornecedor: Fornecedor): Promise<void> {
    const excluido = await this.confirmacao.confirmar({
      titulo: 'Excluir registro?',
      descricao: `“${fornecedor.razaoSocial}” será removido permanentemente. Esta ação não poderá ser desfeita.`,
      acao: () => this.fornecedorService.excluir(fornecedor.id),
    });
    if (!excluido) {
      return;
    }
    this.toast.mostrar('Registro excluído com sucesso.');
    const eraOUnicoDaPagina = this.fornecedores.value()?.content.length === 1;
    if (eraOUnicoDaPagina && this.pagina() > 0) {
      this.pagina.update((pagina) => pagina - 1);
    } else {
      this.fornecedores.reload();
    }
  }
}

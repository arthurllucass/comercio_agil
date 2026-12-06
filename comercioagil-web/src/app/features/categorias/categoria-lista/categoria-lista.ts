import { Component, computed, inject, linkedSignal, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { forkJoin, map } from 'rxjs';
import { Status } from '../../../core/models/api.model';
import { Categoria, CategoryType, CategoriaFiltro, TIPOS_CATEGORIA } from '../../../core/models/categoria.model';
import { AuthService } from '../../../core/services/auth.service';
import { CategoriaService } from '../../../core/services/categoria.service';
import { ConfirmacaoService } from '../../../core/services/confirmacao.service';
import { ToastService } from '../../../core/services/toast.service';
import { Aba, Abas } from '../../../shared/components/abas/abas';
import { Badge, TomBadge } from '../../../shared/components/badge/badge';
import { BlocoIcone } from '../../../shared/components/bloco-icone/bloco-icone';
import { Botao } from '../../../shared/components/botao/botao';
import { BotaoIcone } from '../../../shared/components/botao-icone/botao-icone';
import { CampoBusca } from '../../../shared/components/campo-busca/campo-busca';
import { FiltroSituacao } from '../../../shared/components/filtro-situacao/filtro-situacao';
import { LinhaTabela } from '../../../shared/components/tabela/linha-tabela';
import { ColunaTabela, Tabela } from '../../../shared/components/tabela/tabela';
import { CategoriaForm } from '../categoria-form/categoria-form';

const ESTILO_TIPO: Record<CategoryType, { tom: TomBadge; icone: string }> = {
  PRODUTO: { tom: 'info', icone: 'bi-box-seam' },
  SERVICO: { tom: 'blue', icone: 'bi-tools' },
  DESPESA: { tom: 'rose', icone: 'bi-receipt' },
};

@Component({
  imports: [
    Abas,
    Badge,
    BlocoIcone,
    Botao,
    BotaoIcone,
    CampoBusca,
    CategoriaForm,
    FiltroSituacao,
    LinhaTabela,
    Tabela,
  ],
  selector: 'app-categoria-lista',
  styleUrl: './categoria-lista.scss',
  templateUrl: './categoria-lista.html',
})
export class CategoriaLista {
  private readonly categoriaService = inject(CategoriaService);
  private readonly authService = inject(AuthService);
  private readonly confirmacao = inject(ConfirmacaoService);
  private readonly toast = inject(ToastService);

  protected readonly ehAdmin = computed(() => this.authService.usuario()?.role === 'ADMIN');

  protected readonly tipos = TIPOS_CATEGORIA;
  protected readonly estilos = ESTILO_TIPO;
  protected readonly colunas: ColunaTabela[] = [
    { rotulo: 'Categoria' },
    { rotulo: 'Tipo', largura: '140px', centralizada: true },
    { rotulo: 'Situação', largura: '130px', centralizada: true },
  ];

  protected readonly tipo = signal<CategoryType | undefined>(undefined);
  protected readonly status = signal<Status | undefined>(undefined);
  protected readonly nome = signal('');

  private readonly filtro = computed<CategoriaFiltro>(() => ({
    nome: this.nome(),
    tipo: this.tipo(),
    status: this.status(),
  }));

  protected readonly tamanho = signal(10);

  protected readonly pagina = linkedSignal({
    source: () => ({ filtro: this.filtro(), tamanho: this.tamanho() }),
    computation: () => 0,
  });

  protected readonly categorias = rxResource({
    params: () => ({ filtro: this.filtro(), pagina: this.pagina(), tamanho: this.tamanho() }),
    stream: ({ params }) => this.categoriaService.listar(params.filtro, params.pagina, params.tamanho),
  });

  private readonly contagens = rxResource({
    stream: () =>
      forkJoin({
        todas: this.categoriaService.listar({}, 0, 1),
        produtos: this.categoriaService.listar({ tipo: 'PRODUTO' }, 0, 1),
        servicos: this.categoriaService.listar({ tipo: 'SERVICO' }, 0, 1),
        despesas: this.categoriaService.listar({ tipo: 'DESPESA' }, 0, 1),
      }).pipe(
        map((resultado) => ({
          todas: resultado.todas.page.totalElements,
          produtos: resultado.produtos.page.totalElements,
          servicos: resultado.servicos.page.totalElements,
          despesas: resultado.despesas.page.totalElements,
        })),
      ),
  });

  protected readonly abas = computed<Aba<CategoryType | undefined>[]>(() => {
    const contagem = this.contagens.value();
    return [
      { rotulo: 'Todas', valor: undefined, icone: 'bi-tags', contagem: contagem?.todas },
      { rotulo: 'Produtos', valor: 'PRODUTO', icone: 'bi-box-seam', contagem: contagem?.produtos },
      { rotulo: 'Serviços', valor: 'SERVICO', icone: 'bi-tools', contagem: contagem?.servicos },
      { rotulo: 'Despesas', valor: 'DESPESA', icone: 'bi-receipt', contagem: contagem?.despesas },
    ];
  });

  protected readonly formulario = signal<{ categoria: Categoria | null } | null>(null);

  protected novo(): void {
    this.formulario.set({ categoria: null });
  }

  protected editar(categoria: Categoria): void {
    this.formulario.set({ categoria });
  }

  protected fecharFormulario(): void {
    this.formulario.set(null);
  }

  protected aoSalvar(): void {
    this.formulario.set(null);
    this.categorias.reload();
    this.contagens.reload();
  }

  protected async excluir(categoria: Categoria): Promise<void> {
    const excluida = await this.confirmacao.confirmar({
      titulo: 'Excluir registro?',
      descricao: `“${categoria.nome}” será removido permanentemente. Esta ação não poderá ser desfeita.`,
      acao: () => this.categoriaService.excluir(categoria.id),
    });
    if (!excluida) {
      return;
    }
    this.toast.mostrar('Registro excluído com sucesso.');
    this.contagens.reload();
    const eraOUnicoDaPagina = this.categorias.value()?.content.length === 1;
    if (eraOUnicoDaPagina && this.pagina() > 0) {
      this.pagina.update((pagina) => pagina - 1);
    } else {
      this.categorias.reload();
    }
  }
}

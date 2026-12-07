import { DatePipe } from '@angular/common';
import { Component, computed, inject, linkedSignal, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { forkJoin, map } from 'rxjs';
import { Status } from '../../../core/models/api.model';
import { ClientType, Cliente, ClienteFiltro, TIPOS_CLIENTE } from '../../../core/models/cliente.model';
import { AuthService } from '../../../core/services/auth.service';
import { ClienteService } from '../../../core/services/cliente.service';
import { ConfirmacaoService } from '../../../core/services/confirmacao.service';
import { ToastService } from '../../../core/services/toast.service';
import { Aba, Abas } from '../../../shared/components/abas/abas';
import { Avatar } from '../../../shared/components/avatar/avatar';
import { Badge } from '../../../shared/components/badge/badge';
import { Botao } from '../../../shared/components/botao/botao';
import { BotaoIcone } from '../../../shared/components/botao-icone/botao-icone';
import { CampoBusca } from '../../../shared/components/campo-busca/campo-busca';
import { FiltroSituacao } from '../../../shared/components/filtro-situacao/filtro-situacao';
import { LinhaTabela } from '../../../shared/components/tabela/linha-tabela';
import { ColunaTabela, Tabela } from '../../../shared/components/tabela/tabela';
import { DocumentoPipe } from '../../../shared/pipes/documento.pipe';
import { ClienteDetalhe } from '../cliente-detalhe/cliente-detalhe';
import { ClienteForm } from '../cliente-form/cliente-form';

@Component({
  imports: [
    Abas,
    Avatar,
    Badge,
    Botao,
    BotaoIcone,
    CampoBusca,
    ClienteDetalhe,
    ClienteForm,
    DatePipe,
    DocumentoPipe,
    FiltroSituacao,
    LinhaTabela,
    Tabela,
  ],
  selector: 'app-cliente-lista',
  styleUrl: './cliente-lista.scss',
  templateUrl: './cliente-lista.html',
})
export class ClienteLista {
  private readonly clienteService = inject(ClienteService);
  private readonly authService = inject(AuthService);
  private readonly confirmacao = inject(ConfirmacaoService);
  private readonly toast = inject(ToastService);

  protected readonly ehAdmin = computed(() => this.authService.usuario()?.role === 'ADMIN');
  protected readonly tipos = TIPOS_CLIENTE;
  protected readonly colunas: ColunaTabela[] = [
    { rotulo: 'Nome e contato' },
    { rotulo: 'CPF / CNPJ', largura: '180px' },
    { rotulo: 'Telefone', largura: '145px' },
    { rotulo: 'Cidade / UF', largura: '17%' },
    { rotulo: 'Situação', largura: '110px', centralizada: true },
    { rotulo: 'Cadastro', largura: '110px', centralizada: true },
  ];

  protected readonly busca = signal('');
  protected readonly tipo = signal<ClientType | undefined>(undefined);
  protected readonly status = signal<Status | undefined>(undefined);
  protected readonly tamanho = signal(10);

  private readonly filtro = computed<ClienteFiltro>(() => ({
    busca: this.busca(),
    tipo: this.tipo(),
    status: this.status(),
  }));

  protected readonly pagina = linkedSignal({
    source: () => ({ filtro: this.filtro(), tamanho: this.tamanho() }),
    computation: () => 0,
  });

  protected readonly clientes = rxResource({
    params: () => ({ filtro: this.filtro(), pagina: this.pagina(), tamanho: this.tamanho() }),
    stream: ({ params }) => this.clienteService.listar(params.filtro, params.pagina, params.tamanho),
  });

  private readonly contagens = rxResource({
    params: () => ({ busca: this.busca(), status: this.status() }),
    stream: ({ params }) =>
      forkJoin({
        todos: this.clienteService.listar(params, 0, 1),
        fisica: this.clienteService.listar({ ...params, tipo: 'PESSOA_FISICA' }, 0, 1),
        juridica: this.clienteService.listar({ ...params, tipo: 'PESSOA_JURIDICA' }, 0, 1),
      }).pipe(
        map((resultado) => ({
          todos: resultado.todos.page.totalElements,
          fisica: resultado.fisica.page.totalElements,
          juridica: resultado.juridica.page.totalElements,
        })),
      ),
  });

  protected readonly abas = computed<Aba<ClientType | undefined>[]>(() => {
    const contagem = this.contagens.value();
    return [
      { rotulo: 'Todos', valor: undefined, icone: 'bi-people', contagem: contagem?.todos },
      { rotulo: 'Pessoa física', valor: 'PESSOA_FISICA', icone: 'bi-person', contagem: contagem?.fisica },
      { rotulo: 'Pessoa jurídica', valor: 'PESSOA_JURIDICA', icone: 'bi-building', contagem: contagem?.juridica },
    ];
  });

  protected readonly formulario = signal<{ cliente: Cliente | null } | null>(null);
  protected readonly detalhe = signal<Cliente | null>(null);

  protected novo(): void {
    this.formulario.set({ cliente: null });
  }

  protected editar(cliente: Cliente): void {
    this.detalhe.set(null);
    this.formulario.set({ cliente });
  }

  protected aoSalvar(): void {
    this.formulario.set(null);
    this.clientes.reload();
    this.contagens.reload();
  }

  protected async excluir(cliente: Cliente): Promise<void> {
    const excluido = await this.confirmacao.confirmar({
      titulo: 'Excluir registro?',
      descricao: `“${cliente.nome}” será removido permanentemente. Esta ação não poderá ser desfeita.`,
      acao: () => this.clienteService.excluir(cliente.id),
    });
    if (!excluido) {
      return;
    }
    this.toast.mostrar('Registro excluído com sucesso.');
    this.contagens.reload();
    const eraOUnicoDaPagina = this.clientes.value()?.content.length === 1;
    if (eraOUnicoDaPagina && this.pagina() > 0) {
      this.pagina.update((pagina) => pagina - 1);
    } else {
      this.clientes.reload();
    }
  }
}

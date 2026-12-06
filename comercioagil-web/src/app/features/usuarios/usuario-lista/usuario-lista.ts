import { DatePipe } from '@angular/common';
import { Component, computed, inject, linkedSignal, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { Status } from '../../../core/models/api.model';
import { NOMES_PERFIL, UserRole } from '../../../core/models/auth.model';
import { Usuario, UsuarioFiltro } from '../../../core/models/usuario.model';
import { AuthService } from '../../../core/services/auth.service';
import { ConfirmacaoService } from '../../../core/services/confirmacao.service';
import { ToastService } from '../../../core/services/toast.service';
import { UsuarioService } from '../../../core/services/usuario.service';
import { Avatar } from '../../../shared/components/avatar/avatar';
import { Badge } from '../../../shared/components/badge/badge';
import { Botao } from '../../../shared/components/botao/botao';
import { BotaoIcone } from '../../../shared/components/botao-icone/botao-icone';
import { CampoBusca } from '../../../shared/components/campo-busca/campo-busca';
import { Filtro, OpcaoFiltro } from '../../../shared/components/filtro/filtro';
import { FiltroSituacao } from '../../../shared/components/filtro-situacao/filtro-situacao';
import { LinhaTabela } from '../../../shared/components/tabela/linha-tabela';
import { ColunaTabela, Tabela } from '../../../shared/components/tabela/tabela';
import { DocumentoPipe } from '../../../shared/pipes/documento.pipe';
import { UsuarioForm } from '../usuario-form/usuario-form';
import { UsuarioSenha } from '../usuario-senha/usuario-senha';

@Component({
  imports: [
    Avatar,
    Badge,
    Botao,
    BotaoIcone,
    CampoBusca,
    DatePipe,
    DocumentoPipe,
    Filtro,
    FiltroSituacao,
    LinhaTabela,
    Tabela,
    UsuarioForm,
    UsuarioSenha,
  ],
  selector: 'app-usuario-lista',
  styleUrl: './usuario-lista.scss',
  templateUrl: './usuario-lista.html',
})
export class UsuarioLista {
  private readonly usuarioService = inject(UsuarioService);
  private readonly authService = inject(AuthService);
  private readonly confirmacao = inject(ConfirmacaoService);
  private readonly toast = inject(ToastService);

  protected readonly nomesPerfil = NOMES_PERFIL;
  protected readonly idLogado = computed(() => this.authService.usuario()?.userId);
  protected readonly colunas: ColunaTabela[] = [
    { rotulo: 'Usuário' },
    { rotulo: 'CPF', largura: '160px' },
    { rotulo: 'Perfil de acesso', largura: '160px', centralizada: true },
    { rotulo: 'Situação', largura: '120px', centralizada: true },
    { rotulo: 'Cadastro', largura: '120px', centralizada: true },
  ];
  protected readonly opcoesPerfil: OpcaoFiltro<UserRole>[] = [
    { rotulo: 'Administrador', valor: 'ADMIN' },
    { rotulo: 'Operador', valor: 'OPERADOR' },
  ];

  protected readonly busca = signal('');
  protected readonly role = signal<UserRole | undefined>(undefined);
  protected readonly status = signal<Status | undefined>(undefined);
  protected readonly tamanho = signal(10);

  private readonly filtro = computed<UsuarioFiltro>(() => ({
    busca: this.busca(),
    role: this.role(),
    status: this.status(),
  }));

  protected readonly pagina = linkedSignal({
    source: () => ({ filtro: this.filtro(), tamanho: this.tamanho() }),
    computation: () => 0,
  });

  protected readonly usuarios = rxResource({
    params: () => ({ filtro: this.filtro(), pagina: this.pagina(), tamanho: this.tamanho() }),
    stream: ({ params }) => this.usuarioService.listar(params.filtro, params.pagina, params.tamanho),
  });

  protected readonly formulario = signal<{ usuario: Usuario | null } | null>(null);
  protected readonly redefinindo = signal<Usuario | null>(null);

  protected novo(): void {
    this.formulario.set({ usuario: null });
  }

  protected editar(usuario: Usuario): void {
    this.formulario.set({ usuario });
  }

  protected aoSalvar(): void {
    this.formulario.set(null);
    this.usuarios.reload();
  }

  protected async excluir(usuario: Usuario): Promise<void> {
    const excluido = await this.confirmacao.confirmar({
      titulo: 'Excluir registro?',
      descricao: `“${usuario.nome}” será removido permanentemente. Esta ação não poderá ser desfeita.`,
      acao: () => this.usuarioService.excluir(usuario.id),
    });
    if (!excluido) {
      return;
    }
    this.toast.mostrar('Registro excluído com sucesso.');
    const eraOUnicoDaPagina = this.usuarios.value()?.content.length === 1;
    if (eraOUnicoDaPagina && this.pagina() > 0) {
      this.pagina.update((pagina) => pagina - 1);
    } else {
      this.usuarios.reload();
    }
  }
}

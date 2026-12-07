import { CurrencyPipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, signal } from '@angular/core';
import { rxResource, toSignal } from '@angular/core/rxjs-interop';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { finalize } from 'rxjs';
import { PaymentStatus } from '../../../core/models/venda.model';
import { AuthService } from '../../../core/services/auth.service';
import { ClienteService } from '../../../core/services/cliente.service';
import { ProdutoService } from '../../../core/services/produto.service';
import { ServicoService } from '../../../core/services/servico.service';
import { ToastService } from '../../../core/services/toast.service';
import { VendaService } from '../../../core/services/venda.service';
import { mensagemDeErro } from '../../../core/utils/erro-api';
import { BotaoIcone } from '../../../shared/components/botao-icone/botao-icone';
import { CampoBusca } from '../../../shared/components/campo-busca/campo-busca';
import { Quantidade } from '../../../shared/components/quantidade/quantidade';
import { OpcaoSegmentado, Segmentado } from '../../../shared/components/segmentado/segmentado';
import { normalizarTexto } from '../../../shared/utils/texto';
import { VendaResumo } from '../venda-resumo/venda-resumo';

type TipoCatalogo = 'TODOS' | 'PRODUTOS' | 'SERVICOS';

interface ItemCatalogo {
  chave: string;
  tipo: 'PRODUTO' | 'SERVICO';
  id: number;
  nome: string;
  preco: number;
  estoque: number | null;
}

interface ItemVendaNova extends ItemCatalogo {
  quantidade: number;
}

@Component({
  imports: [BotaoIcone, CampoBusca, CurrencyPipe, Quantidade, ReactiveFormsModule, Segmentado, VendaResumo],
  selector: 'app-venda-nova',
  styleUrl: './venda-nova.scss',
  templateUrl: './venda-nova.html',
})
export class VendaNova {
  private readonly produtoService = inject(ProdutoService);
  private readonly servicoService = inject(ServicoService);
  private readonly clienteService = inject(ClienteService);
  private readonly vendaService = inject(VendaService);
  private readonly authService = inject(AuthService);
  private readonly toast = inject(ToastService);
  private readonly router = inject(Router);

  protected readonly responsavel = computed(
    () => this.authService.perfil()?.nome || this.authService.usuario()?.sub || '',
  );
  protected readonly opcoesCatalogo: OpcaoSegmentado<TipoCatalogo>[] = [
    { rotulo: 'Todos', valor: 'TODOS' },
    { rotulo: 'Produtos', valor: 'PRODUTOS', icone: 'bi-box-seam' },
    { rotulo: 'Serviços', valor: 'SERVICOS', icone: 'bi-tools' },
  ];

  protected readonly tipoCatalogoControle = new FormControl<TipoCatalogo>('TODOS', { nonNullable: true });
  protected readonly pagamentoControle = new FormControl<PaymentStatus>('PAGO', { nonNullable: true });
  private readonly tipoCatalogo = toSignal(this.tipoCatalogoControle.valueChanges, { initialValue: 'TODOS' });

  private readonly produtos = rxResource({ stream: () => this.produtoService.listarTodos({ status: 'ATIVO' }) });
  private readonly servicos = rxResource({ stream: () => this.servicoService.listarTodos({ status: 'ATIVO' }) });
  protected readonly clientes = rxResource({ stream: () => this.clienteService.listarTodos({ status: 'ATIVO' }) });

  protected readonly carregandoCatalogo = computed(() => this.produtos.isLoading() || this.servicos.isLoading());
  protected readonly falhaCatalogo = computed(() => !!this.produtos.error() || !!this.servicos.error());

  private readonly catalogo = computed<ItemCatalogo[]>(() => [
    ...(this.produtos.value() ?? []).map((produto) => ({
      chave: `p-${produto.id}`,
      tipo: 'PRODUTO' as const,
      id: produto.id,
      nome: produto.nome,
      preco: produto.preco,
      estoque: produto.quantidadeEstoque,
    })),
    ...(this.servicos.value() ?? []).map((servico) => ({
      chave: `s-${servico.id}`,
      tipo: 'SERVICO' as const,
      id: servico.id,
      nome: servico.nome,
      preco: servico.preco,
      estoque: null,
    })),
  ]);

  protected readonly busca = signal('');

  protected readonly itensCatalogo = computed(() => {
    const termo = normalizarTexto(this.busca().trim());
    const tipo = this.tipoCatalogo();
    return this.catalogo()
      .filter(
        (item) =>
          (tipo === 'TODOS' || (tipo === 'PRODUTOS') === (item.tipo === 'PRODUTO')) &&
          (!termo || normalizarTexto(item.nome).includes(termo)),
      )
      .sort((a, b) => a.nome.localeCompare(b.nome));
  });

  protected readonly itens = signal<ItemVendaNova[]>([]);

  protected readonly totais = computed(() => {
    const subtotal = (tipo: ItemCatalogo['tipo']) =>
      this.itens()
        .filter((item) => item.tipo === tipo)
        .reduce((total, item) => total + item.preco * item.quantidade, 0);
    const produtos = subtotal('PRODUTO');
    const servicos = subtotal('SERVICO');
    return { produtos, servicos, total: produtos + servicos };
  });

  protected readonly clienteId = signal<number | null>(null);
  protected readonly erro = signal<string | null>(null);
  protected readonly enviando = signal(false);

  protected quantidadeNaVenda(chave: string): number {
    return this.itens().find((item) => item.chave === chave)?.quantidade ?? 0;
  }

  protected podeAdicionar(item: ItemCatalogo): boolean {
    return item.estoque === null || this.quantidadeNaVenda(item.chave) < item.estoque;
  }

  protected adicionar(item: ItemCatalogo): void {
    if (!this.podeAdicionar(item)) {
      return;
    }
    this.erro.set(null);
    this.itens.update((itens) =>
      itens.some((existente) => existente.chave === item.chave)
        ? itens.map((existente) =>
            existente.chave === item.chave ? { ...existente, quantidade: existente.quantidade + 1 } : existente,
          )
        : [...itens, { ...item, quantidade: 1 }],
    );
  }

  protected alterarQuantidade(chave: string, quantidade: number): void {
    this.itens.update((itens) => itens.map((item) => (item.chave === chave ? { ...item, quantidade } : item)));
  }

  protected remover(chave: string): void {
    this.itens.update((itens) => itens.filter((item) => item.chave !== chave));
  }

  protected aoEscolherCliente(): void {
    this.erro.set(null);
  }

  protected cancelar(): void {
    this.router.navigate(['/vendas']);
  }

  protected confirmar(): void {
    if (this.enviando()) {
      return;
    }
    const clienteId = this.clienteId();
    if (clienteId === null) {
      this.erro.set('Selecione o cliente da venda.');
      return;
    }
    if (this.itens().length === 0) {
      this.erro.set('Adicione ao menos um item à venda.');
      return;
    }
    this.erro.set(null);
    this.enviando.set(true);
    this.vendaService
      .criar({
        clienteId,
        statusPagamento: this.pagamentoControle.value,
        itens: this.itens().map((item) => ({
          produtoId: item.tipo === 'PRODUTO' ? item.id : null,
          servicoId: item.tipo === 'SERVICO' ? item.id : null,
          quantidade: item.quantidade,
        })),
      })
      .pipe(finalize(() => this.enviando.set(false)))
      .subscribe({
        next: (venda) => {
          this.toast.mostrar('Venda registrada com sucesso.');
          this.router.navigate(['/vendas', venda.id]);
        },
        error: (erro: HttpErrorResponse) => {
          this.erro.set(mensagemDeErro(erro));
          this.produtos.reload();
        },
      });
  }
}

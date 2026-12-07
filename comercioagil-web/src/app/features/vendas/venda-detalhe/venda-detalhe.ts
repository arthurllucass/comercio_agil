import { CurrencyPipe, DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject } from '@angular/core';
import { rxResource, toSignal } from '@angular/core/rxjs-interop';
import { ActivatedRoute, Router } from '@angular/router';
import { map, of } from 'rxjs';
import { TIPOS_CLIENTE } from '../../../core/models/cliente.model';
import { ItemVenda } from '../../../core/models/venda.model';
import { AuthService } from '../../../core/services/auth.service';
import { ClienteService } from '../../../core/services/cliente.service';
import { ConfirmacaoService } from '../../../core/services/confirmacao.service';
import { ToastService } from '../../../core/services/toast.service';
import { VendaService } from '../../../core/services/venda.service';
import { Avatar } from '../../../shared/components/avatar/avatar';
import { Badge } from '../../../shared/components/badge/badge';
import { Botao } from '../../../shared/components/botao/botao';
import { DocumentoPipe } from '../../../shared/pipes/documento.pipe';
import { PAGAMENTO_VENDA, SITUACAO_VENDA } from '../venda-rotulos';

type EstadoEtapa = 'feita' | 'pendente' | 'erro';

interface Etapa {
  rotulo: string;
  descricao: string;
  estado: EstadoEtapa;
}

@Component({
  imports: [Avatar, Badge, Botao, CurrencyPipe, DatePipe, DocumentoPipe],
  selector: 'app-venda-detalhe',
  styleUrl: './venda-detalhe.scss',
  templateUrl: './venda-detalhe.html',
})
export class VendaDetalhe {
  private readonly vendaService = inject(VendaService);
  private readonly clienteService = inject(ClienteService);
  private readonly authService = inject(AuthService);
  private readonly confirmacao = inject(ConfirmacaoService);
  private readonly toast = inject(ToastService);
  private readonly router = inject(Router);

  protected readonly situacoes = SITUACAO_VENDA;
  protected readonly pagamentos = PAGAMENTO_VENDA;
  protected readonly tiposCliente = TIPOS_CLIENTE;
  protected readonly ehAdmin = computed(() => this.authService.usuario()?.role === 'ADMIN');

  private readonly id = toSignal(
    inject(ActivatedRoute).paramMap.pipe(map((parametros) => Number(parametros.get('id')))),
    {
      initialValue: Number.NaN,
    },
  );

  private readonly idValido = computed(() => Number.isInteger(this.id()) && this.id() > 0);

  protected readonly venda = rxResource({
    params: () => (this.idValido() ? { id: this.id() } : undefined),
    stream: ({ params }) => this.vendaService.buscar(params.id),
  });

  protected readonly cliente = rxResource({
    params: () => ({ clienteId: this.venda.value()?.clienteId }),
    stream: ({ params }) => (params.clienteId ? this.clienteService.buscar(params.clienteId) : of(undefined)),
  });

  protected readonly naoEncontrada = computed(() => {
    if (!this.idValido()) {
      return true;
    }
    const erro = this.venda.error();
    return erro instanceof HttpErrorResponse ? erro.status === 404 || erro.status === 400 : !!erro;
  });

  protected readonly totais = computed(() => {
    const itens = this.venda.value()?.itens ?? [];
    const soma = (lista: ItemVenda[]) => lista.reduce((total, item) => total + item.subtotal, 0);
    return {
      produtos: soma(itens.filter((item) => item.produtoId !== null)),
      servicos: soma(itens.filter((item) => item.servicoId !== null)),
      unidades: itens.reduce((total, item) => total + item.quantidade, 0),
    };
  });

  protected readonly etapas = computed<Etapa[]>(() => {
    const venda = this.venda.value();
    if (!venda) {
      return [];
    }
    const cancelada = venda.status === 'CANCELADA';
    const paga = venda.statusPagamento === 'PAGO';
    const temProdutos = venda.itens.some((item) => item.produtoId !== null);
    return [
      { rotulo: 'Venda registrada', descricao: 'Itens e cliente confirmados', estado: 'feita' },
      cancelada
        ? {
            rotulo: 'Venda cancelada',
            descricao: 'Mantida no histórico, sem estorno',
            estado: 'erro',
          }
        : {
            rotulo: 'Venda concluída',
            descricao: temProdutos ? 'Baixa no estoque realizada' : 'Somente serviços, sem baixa no estoque',
            estado: 'feita',
          },
      {
        rotulo: 'Pagamento recebido',
        descricao: paga ? 'Pagamento confirmado' : cancelada ? 'Não se aplica' : 'Aguardando pagamento',
        estado: paga && !cancelada ? 'feita' : 'pendente',
      },
    ];
  });

  protected readonly podePagar = computed(() => {
    const venda = this.venda.value();
    return !!venda && venda.status === 'CONCLUIDA' && venda.statusPagamento === 'PENDENTE';
  });

  protected readonly podeCancelar = computed(() => this.ehAdmin() && this.venda.value()?.status === 'CONCLUIDA');

  protected async marcarComoPago(): Promise<void> {
    const venda = this.venda.value();
    if (!venda) {
      return;
    }
    const pago = await this.confirmacao.confirmar({
      titulo: 'Marcar venda como paga?',
      descricao:
        'O pagamento desta venda será registrado como recebido. Depois de confirmado, não é possível voltar para pendente.',
      rotuloConfirmar: 'Marcar como pago',
      icone: 'bi-cash',
      tom: 'primario',
      acao: () => this.vendaService.atualizarPagamento(venda.id, 'PAGO'),
    });
    if (pago) {
      this.toast.mostrar('Pagamento registrado com sucesso.');
      this.venda.reload();
    }
  }

  protected async cancelar(): Promise<void> {
    const venda = this.venda.value();
    if (!venda) {
      return;
    }
    const cancelada = await this.confirmacao.confirmar({
      titulo: 'Cancelar venda?',
      descricao:
        'A venda será marcada como cancelada e continuará no histórico. Os itens não voltam para o estoque e o pagamento não é estornado.',
      rotuloConfirmar: 'Cancelar venda',
      icone: 'bi-x-circle',
      acao: () => this.vendaService.cancelar(venda.id),
    });
    if (cancelada) {
      this.toast.mostrar('Venda cancelada.');
      this.venda.reload();
    }
  }

  protected voltar(): void {
    this.router.navigate(['/vendas']);
  }
}

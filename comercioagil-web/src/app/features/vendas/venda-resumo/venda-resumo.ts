import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, computed, input, model, output, signal } from '@angular/core';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { Cliente } from '../../../core/models/cliente.model';
import { PaymentStatus } from '../../../core/models/venda.model';
import { Avatar } from '../../../shared/components/avatar/avatar';
import { OpcaoSegmentado, Segmentado } from '../../../shared/components/segmentado/segmentado';
import { normalizarTexto } from '../../../shared/utils/texto';

export interface TotaisVenda {
  produtos: number;
  servicos: number;
  total: number;
}

@Component({
  imports: [Avatar, CurrencyPipe, DatePipe, ReactiveFormsModule, Segmentado],
  selector: 'app-venda-resumo',
  styleUrl: './venda-resumo.scss',
  templateUrl: './venda-resumo.html',
  host: {
    '(document:keydown.escape)': 'seletorAberto.set(false)',
  },
})
export class VendaResumo {
  readonly clientes = input.required<Cliente[]>();
  readonly totais = input.required<TotaisVenda>();
  readonly responsavel = input.required<string>();
  readonly pagamento = input.required<FormControl<PaymentStatus>>();
  readonly erro = input<string | null>(null);
  readonly enviando = input(false);
  readonly clienteId = model<number | null>(null);
  readonly cancelar = output<void>();
  readonly confirmar = output<void>();

  protected readonly hoje = new Date();
  protected readonly opcoesPagamento: OpcaoSegmentado<PaymentStatus>[] = [
    { rotulo: 'Pago', valor: 'PAGO', icone: 'bi-check-circle' },
    { rotulo: 'Pendente', valor: 'PENDENTE', icone: 'bi-clock' },
  ];

  protected readonly cliente = computed(
    () => this.clientes().find((cliente) => cliente.id === this.clienteId()) ?? null,
  );
  protected readonly seletorAberto = signal(false);
  protected readonly buscaCliente = signal('');
  protected readonly clientesFiltrados = computed(() => {
    const termo = normalizarTexto(this.buscaCliente().trim());
    const documento = termo.replace(/[^0-9a-z]/g, '');
    return this.clientes().filter(
      (cliente) =>
        !termo ||
        normalizarTexto(cliente.nome).includes(termo) ||
        (/\d/.test(documento) && cliente.documento.toLowerCase().includes(documento)),
    );
  });

  protected alternarSeletor(): void {
    this.seletorAberto.update((aberto) => !aberto);
    this.buscaCliente.set('');
  }

  protected escolher(cliente: Cliente): void {
    this.clienteId.set(cliente.id);
    this.seletorAberto.set(false);
    this.buscaCliente.set('');
  }
}

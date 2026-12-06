import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, computed, inject, input, output } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { Cliente, TIPOS_CLIENTE } from '../../../core/models/cliente.model';
import { VendaService } from '../../../core/services/venda.service';
import { Badge } from '../../../shared/components/badge/badge';
import { Botao } from '../../../shared/components/botao/botao';
import { Drawer } from '../../../shared/components/drawer/drawer';
import { DocumentoPipe } from '../../../shared/pipes/documento.pipe';

@Component({
  imports: [Badge, Botao, CurrencyPipe, DatePipe, DocumentoPipe, Drawer],
  selector: 'app-cliente-detalhe',
  styleUrl: './cliente-detalhe.scss',
  templateUrl: './cliente-detalhe.html',
})
export class ClienteDetalhe {
  private readonly vendaService = inject(VendaService);

  readonly cliente = input.required<Cliente>();
  readonly fechar = output<void>();
  readonly editar = output<Cliente>();

  protected readonly tipos = TIPOS_CLIENTE;
  protected readonly juridica = computed(() => this.cliente().tipo === 'PESSOA_JURIDICA');

  protected readonly compras = rxResource({
    params: () => ({ clienteId: this.cliente().id }),
    stream: ({ params }) => this.vendaService.listar(params, 0, 5),
  });
}

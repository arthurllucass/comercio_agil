import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, input, output } from '@angular/core';
import { Servico } from '../../../core/models/servico.model';
import { Badge } from '../../../shared/components/badge/badge';
import { Botao } from '../../../shared/components/botao/botao';
import { Drawer } from '../../../shared/components/drawer/drawer';

@Component({
  imports: [Badge, Botao, CurrencyPipe, DatePipe, Drawer],
  selector: 'app-servico-detalhe',
  styleUrl: './servico-detalhe.scss',
  templateUrl: './servico-detalhe.html',
})
export class ServicoDetalhe {
  readonly servico = input.required<Servico>();
  readonly fechar = output<void>();
  readonly editar = output<Servico>();
}

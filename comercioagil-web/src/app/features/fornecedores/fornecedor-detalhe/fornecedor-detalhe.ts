import { DatePipe } from '@angular/common';
import { Component, input, output } from '@angular/core';
import { Fornecedor } from '../../../core/models/fornecedor.model';
import { Badge } from '../../../shared/components/badge/badge';
import { Botao } from '../../../shared/components/botao/botao';
import { Drawer } from '../../../shared/components/drawer/drawer';
import { DocumentoPipe } from '../../../shared/pipes/documento.pipe';

@Component({
  imports: [Badge, Botao, DatePipe, DocumentoPipe, Drawer],
  selector: 'app-fornecedor-detalhe',
  styleUrl: './fornecedor-detalhe.scss',
  templateUrl: './fornecedor-detalhe.html',
})
export class FornecedorDetalhe {
  readonly fornecedor = input.required<Fornecedor>();
  readonly fechar = output<void>();
  readonly editar = output<Fornecedor>();
}

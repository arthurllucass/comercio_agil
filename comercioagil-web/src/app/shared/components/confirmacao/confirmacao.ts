import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { finalize } from 'rxjs';
import { ConfirmacaoService } from '../../../core/services/confirmacao.service';
import { mensagemDeErro } from '../../../core/utils/erro-api';
import { Botao } from '../botao/botao';

@Component({
  imports: [Botao],
  selector: 'app-confirmacao',
  styleUrl: './confirmacao.scss',
  templateUrl: './confirmacao.html',
  host: {
    '(document:keydown.escape)': 'voltar()',
  },
})
export class Confirmacao {
  private readonly confirmacaoService = inject(ConfirmacaoService);

  protected readonly pedido = this.confirmacaoService.pedido;
  protected readonly executando = signal(false);
  protected readonly erro = signal<string | null>(null);

  protected voltar(): void {
    if (!this.pedido() || this.executando()) {
      return;
    }
    this.erro.set(null);
    this.confirmacaoService.encerrar(false);
  }

  protected confirmar(): void {
    const pedido = this.pedido();
    if (!pedido || this.executando()) {
      return;
    }
    this.erro.set(null);
    this.executando.set(true);
    pedido
      .acao()
      .pipe(finalize(() => this.executando.set(false)))
      .subscribe({
        complete: () => this.confirmacaoService.encerrar(true),
        error: (erro: HttpErrorResponse) => this.erro.set(mensagemDeErro(erro)),
      });
  }
}

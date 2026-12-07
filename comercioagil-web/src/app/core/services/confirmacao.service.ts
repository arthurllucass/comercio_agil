import { Injectable, signal } from '@angular/core';
import { Observable } from 'rxjs';

export interface OpcoesConfirmacao {
  titulo: string;
  descricao: string;
  rotuloConfirmar?: string;
  icone?: string;
  tom?: 'perigo' | 'primario';
  acao: () => Observable<unknown>;
}

interface PedidoConfirmacao extends OpcoesConfirmacao {
  responder: (confirmado: boolean) => void;
}

@Injectable({ providedIn: 'root' })
export class ConfirmacaoService {
  readonly pedido = signal<PedidoConfirmacao | null>(null);

  confirmar(opcoes: OpcoesConfirmacao): Promise<boolean> {
    return new Promise((responder) => this.pedido.set({ ...opcoes, responder }));
  }

  encerrar(confirmado: boolean): void {
    const pedido = this.pedido();
    this.pedido.set(null);
    pedido?.responder(confirmado);
  }
}

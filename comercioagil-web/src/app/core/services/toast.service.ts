import { Injectable, signal } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class ToastService {
  readonly mensagem = signal<string | null>(null);
  private temporizador?: ReturnType<typeof setTimeout>;

  mostrar(mensagem: string): void {
    clearTimeout(this.temporizador);
    this.mensagem.set(mensagem);
    this.temporizador = setTimeout(() => this.mensagem.set(null), 3000);
  }
}

import { Component, computed, input, model, signal } from '@angular/core';
import { Botao } from '../botao/botao';

export interface Periodo {
  inicio?: string;
  fim?: string;
}

const FORMATO = new Intl.DateTimeFormat('pt-BR', {
  day: '2-digit',
  month: '2-digit',
  year: 'numeric',
  timeZone: 'UTC',
});

function formatarData(data: string): string {
  return FORMATO.format(new Date(`${data}T00:00:00Z`));
}

@Component({
  imports: [Botao],
  selector: 'app-filtro-periodo',
  styleUrl: './filtro-periodo.scss',
  templateUrl: './filtro-periodo.html',
  host: {
    '(document:keydown.escape)': 'aberto.set(false)',
  },
})
export class FiltroPeriodo {
  readonly valor = model<Periodo>({});
  readonly alinhamento = input<'direita' | 'esquerda'>('direita');

  protected readonly aberto = signal(false);
  protected readonly inicio = signal('');
  protected readonly fim = signal('');

  protected readonly filtrando = computed(() => !!this.valor().inicio || !!this.valor().fim);
  protected readonly invalido = computed(() => !!this.inicio() && !!this.fim() && this.fim() < this.inicio());

  protected readonly resumo = computed(() => {
    const { inicio, fim } = this.valor();
    if (inicio && fim) {
      return `${formatarData(inicio)} – ${formatarData(fim)}`;
    }
    if (inicio) {
      return `a partir de ${formatarData(inicio)}`;
    }
    if (fim) {
      return `até ${formatarData(fim)}`;
    }
    return null;
  });

  protected alternar(): void {
    if (!this.aberto()) {
      this.inicio.set(this.valor().inicio ?? '');
      this.fim.set(this.valor().fim ?? '');
    }
    this.aberto.update((aberto) => !aberto);
  }

  protected aplicar(): void {
    if (this.invalido()) {
      return;
    }
    this.valor.set({ inicio: this.inicio() || undefined, fim: this.fim() || undefined });
    this.aberto.set(false);
  }

  protected limpar(): void {
    this.inicio.set('');
    this.fim.set('');
    this.valor.set({});
    this.aberto.set(false);
  }
}

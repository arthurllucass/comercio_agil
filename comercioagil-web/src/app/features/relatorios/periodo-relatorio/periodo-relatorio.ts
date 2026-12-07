import { DatePipe } from '@angular/common';
import { Component, computed, model, signal } from '@angular/core';
import { PeriodoRelatorio } from '../../../core/models/relatorio.model';
import { Botao } from '../../../shared/components/botao/botao';
import { dataDeIso, dataIso } from '../../../shared/utils/data';

export type AtalhoPeriodo = 'MES' | 'TRES_MESES' | 'SEIS_MESES' | 'DOZE_MESES' | 'ANO' | 'PERSONALIZADO';

export interface PeriodoEscolhido extends PeriodoRelatorio {
  atalho: AtalhoPeriodo;
}

const ROTULOS: Record<AtalhoPeriodo, string> = {
  MES: 'Este mês',
  TRES_MESES: 'Últimos 3 meses',
  SEIS_MESES: 'Últimos 6 meses',
  DOZE_MESES: 'Últimos 12 meses',
  ANO: 'Este ano',
  PERSONALIZADO: 'Personalizado',
};

function mesesAtras(meses: number): string {
  const hoje = new Date();
  return dataIso(new Date(hoje.getFullYear(), hoje.getMonth() - meses, hoje.getDate() + 1));
}

export function periodoDoAtalho(atalho: Exclude<AtalhoPeriodo, 'PERSONALIZADO'>): PeriodoEscolhido {
  const hoje = new Date();
  const inicios: Record<typeof atalho, string> = {
    MES: dataIso(new Date(hoje.getFullYear(), hoje.getMonth(), 1)),
    TRES_MESES: mesesAtras(3),
    SEIS_MESES: mesesAtras(6),
    DOZE_MESES: mesesAtras(12),
    ANO: dataIso(new Date(hoje.getFullYear(), 0, 1)),
  };
  return { atalho, dataInicio: inicios[atalho], dataFim: dataIso(hoje) };
}

@Component({
  imports: [Botao, DatePipe],
  selector: 'app-periodo-relatorio',
  styleUrl: './periodo-relatorio.scss',
  templateUrl: './periodo-relatorio.html',
  host: {
    '(document:keydown.escape)': 'aberto.set(false)',
  },
})
export class PeriodoRelatorioSeletor {
  readonly valor = model.required<PeriodoEscolhido>();

  protected readonly atalhos = (Object.keys(ROTULOS) as AtalhoPeriodo[]).filter((atalho) => atalho !== 'PERSONALIZADO');
  protected readonly rotulos = ROTULOS;
  protected readonly aberto = signal(false);
  protected readonly personalizando = signal(false);
  protected readonly inicio = signal('');
  protected readonly fim = signal('');
  protected readonly hoje = dataIso(new Date());

  protected readonly invalido = computed(() => !this.inicio() || !this.fim() || this.fim() < this.inicio());
  protected readonly inicioData = computed(() => dataDeIso(this.valor().dataInicio));
  protected readonly fimData = computed(() => dataDeIso(this.valor().dataFim));

  protected alternar(): void {
    if (!this.aberto()) {
      this.personalizando.set(this.valor().atalho === 'PERSONALIZADO');
      this.inicio.set(this.valor().dataInicio);
      this.fim.set(this.valor().dataFim);
    }
    this.aberto.update((aberto) => !aberto);
  }

  protected escolher(atalho: Exclude<AtalhoPeriodo, 'PERSONALIZADO'>): void {
    this.valor.set(periodoDoAtalho(atalho));
    this.aberto.set(false);
  }

  protected aplicar(): void {
    if (this.invalido()) {
      return;
    }
    this.valor.set({ atalho: 'PERSONALIZADO', dataInicio: this.inicio(), dataFim: this.fim() });
    this.aberto.set(false);
  }
}

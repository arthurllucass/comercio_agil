import { CurrencyPipe } from '@angular/common';
import { Component, computed, inject, input } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { FaturamentoDiario, PeriodoRelatorio } from '../../../core/models/relatorio.model';
import { RelatorioService } from '../../../core/services/relatorio.service';
import { Grafico } from '../../../shared/components/grafico/grafico';
import { Kpi } from '../../../shared/components/kpi/kpi';
import { dataDeIso, diasEntre } from '../../../shared/utils/data';
import { corDoTema, formatarMoeda, formatarMoedaCompacta, graficoDeBarras } from '../../../shared/utils/grafico';

const LIMITE_DE_DIAS = 62;
const DIA = new Intl.DateTimeFormat('pt-BR', { day: '2-digit', month: '2-digit' });
const DIA_COMPLETO = new Intl.DateTimeFormat('pt-BR', { day: '2-digit', month: '2-digit', year: 'numeric' });
const MES = new Intl.DateTimeFormat('pt-BR', { month: 'short', year: '2-digit' });
const MES_COMPLETO = new Intl.DateTimeFormat('pt-BR', { month: 'long', year: 'numeric' });

interface Grupo {
  chave: string;
  rotulo: string;
  rotuloCompleto: string;
  vendas: number;
  valor: number;
  ticket: number;
}

function agruparPorMes(dias: FaturamentoDiario[]): Grupo[] {
  const grupos = new Map<string, Grupo>();
  for (const dia of dias) {
    const chave = dia.data.slice(0, 7);
    const data = dataDeIso(`${chave}-01`);
    const grupo = grupos.get(chave) ?? {
      chave,
      rotulo: MES.format(data).replace('. de ', '/').replace('.', ''),
      rotuloCompleto: MES_COMPLETO.format(data),
      vendas: 0,
      valor: 0,
      ticket: 0,
    };
    grupo.vendas += dia.quantidadeVendas;
    grupo.valor += dia.valorFaturado;
    grupos.set(chave, grupo);
  }
  return [...grupos.values()].map((grupo) => ({ ...grupo, ticket: grupo.vendas ? grupo.valor / grupo.vendas : 0 }));
}

@Component({
  imports: [CurrencyPipe, Grafico, Kpi],
  selector: 'app-relatorio-faturamento',
  styleUrl: './relatorio-faturamento.scss',
  templateUrl: './relatorio-faturamento.html',
})
export class RelatorioFaturamento {
  private readonly relatorioService = inject(RelatorioService);

  readonly periodo = input.required<PeriodoRelatorio>();

  protected readonly relatorio = rxResource({
    params: () => this.periodo(),
    stream: ({ params }) => this.relatorioService.faturamento(params),
  });

  protected readonly porMes = computed(
    () => diasEntre(this.periodo().dataInicio, this.periodo().dataFim) > LIMITE_DE_DIAS,
  );

  protected readonly grupos = computed<Grupo[]>(() => {
    const dias = this.relatorio.value()?.dias ?? [];
    if (this.porMes()) {
      return agruparPorMes(dias);
    }
    return dias.map((dia) => {
      const data = dataDeIso(dia.data);
      return {
        chave: dia.data,
        rotulo: DIA.format(data),
        rotuloCompleto: DIA_COMPLETO.format(data),
        vendas: dia.quantidadeVendas,
        valor: dia.valorFaturado,
        ticket: dia.ticketMedio,
      };
    });
  });

  protected readonly melhor = computed(() =>
    this.grupos().reduce<Grupo | null>(
      (melhor, grupo) => (!melhor || grupo.valor > melhor.valor ? grupo : melhor),
      null,
    ),
  );

  protected readonly grafico = computed(() => {
    const grupos = this.grupos();
    return graficoDeBarras({
      rotulos: grupos.map((grupo) => grupo.rotulo),
      valores: grupos.map((grupo) => grupo.valor),
      cores: corDoTema('--chart-1'),
      formatarValor: formatarMoeda,
      formatarEixo: formatarMoedaCompacta,
    });
  });
}

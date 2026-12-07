import { Component, signal } from '@angular/core';
import { Aba, Abas } from '../../../shared/components/abas/abas';
import { PeriodoEscolhido, PeriodoRelatorioSeletor, periodoDoAtalho } from '../periodo-relatorio/periodo-relatorio';
import { RelatorioCurvaAbc } from '../relatorio-curva-abc/relatorio-curva-abc';
import { RelatorioFaturamento } from '../relatorio-faturamento/relatorio-faturamento';
import { RelatorioMaisVendidos } from '../relatorio-mais-vendidos/relatorio-mais-vendidos';

type AbaRelatorio = 'FATURAMENTO' | 'MAIS_VENDIDOS' | 'CURVA_ABC';

@Component({
  imports: [Abas, PeriodoRelatorioSeletor, RelatorioCurvaAbc, RelatorioFaturamento, RelatorioMaisVendidos],
  selector: 'app-relatorio-pagina',
  styleUrl: './relatorio-pagina.scss',
  templateUrl: './relatorio-pagina.html',
})
export class RelatorioPagina {
  protected readonly abas: Aba<AbaRelatorio>[] = [
    { rotulo: 'Faturamento', valor: 'FATURAMENTO', icone: 'bi-cash-coin' },
    { rotulo: 'Mais vendidos', valor: 'MAIS_VENDIDOS', icone: 'bi-trophy' },
    { rotulo: 'Curva ABC', valor: 'CURVA_ABC', icone: 'bi-pie-chart' },
  ];

  protected readonly aba = signal<AbaRelatorio>('FATURAMENTO');
  protected readonly periodo = signal<PeriodoEscolhido>(periodoDoAtalho('DOZE_MESES'));
}

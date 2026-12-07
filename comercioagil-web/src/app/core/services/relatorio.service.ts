import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { CurvaAbc, Faturamento, PeriodoRelatorio, ProdutosMaisVendidos } from '../models/relatorio.model';

@Injectable({ providedIn: 'root' })
export class RelatorioService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/relatorios`;

  faturamento(periodo: PeriodoRelatorio): Observable<Faturamento> {
    return this.http.get<Faturamento>(`${this.url}/faturamento`, { params: this.parametros(periodo) });
  }

  produtosMaisVendidos(periodo: PeriodoRelatorio): Observable<ProdutosMaisVendidos> {
    return this.http.get<ProdutosMaisVendidos>(`${this.url}/produtos-mais-vendidos`, {
      params: this.parametros(periodo),
    });
  }

  curvaAbc(periodo: PeriodoRelatorio): Observable<CurvaAbc> {
    return this.http.get<CurvaAbc>(`${this.url}/curva-abc`, { params: this.parametros(periodo) });
  }

  private parametros(periodo: PeriodoRelatorio): HttpParams {
    return new HttpParams().set('dataInicio', periodo.dataInicio).set('dataFim', periodo.dataFim);
  }
}

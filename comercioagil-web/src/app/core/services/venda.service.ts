import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Pagina } from '../models/api.model';
import { CreateVenda, PaymentStatus, Venda, VendaFiltro } from '../models/venda.model';
import { parametrosDeListagem } from '../utils/paginacao';

@Injectable({ providedIn: 'root' })
export class VendaService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/vendas`;

  listar(filtro: VendaFiltro, pagina = 0, tamanho = 10, ordenacao = 'dataVenda,desc'): Observable<Pagina<Venda>> {
    return this.http.get<Pagina<Venda>>(this.url, {
      params: parametrosDeListagem(filtro, pagina, tamanho, ordenacao),
    });
  }

  buscar(id: number): Observable<Venda> {
    return this.http.get<Venda>(`${this.url}/${id}`);
  }

  criar(venda: CreateVenda): Observable<Venda> {
    return this.http.post<Venda>(this.url, venda);
  }

  atualizarPagamento(id: number, statusPagamento: PaymentStatus): Observable<Venda> {
    return this.http.patch<Venda>(`${this.url}/${id}/pagamento`, { statusPagamento });
  }

  cancelar(id: number): Observable<Venda> {
    return this.http.patch<Venda>(`${this.url}/${id}/cancelamento`, {});
  }
}

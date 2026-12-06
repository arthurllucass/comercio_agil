import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Endereco } from '../models/endereco.model';

@Injectable({ providedIn: 'root' })
export class EnderecoService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/enderecos`;

  buscarPorCep(cep: string): Observable<Endereco> {
    return this.http.get<Endereco>(`${this.url}/cep/${cep}`);
  }
}

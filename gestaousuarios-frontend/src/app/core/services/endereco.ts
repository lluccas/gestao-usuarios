
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { EnderecoRequest, EnderecoResponse } from '../../shared/models/endereco.model';

@Injectable({
  providedIn: 'root'
})
export class EnderecoService {

  private readonly http = inject(HttpClient);

  private readonly apiUrl = 'http://localhost:8080/api';

  listarPorUsuario(usuarioId: string): Observable<EnderecoResponse[]> {
    return this.http.get<EnderecoResponse[]>(
      `${this.apiUrl}/usuarios/${usuarioId}/enderecos`
    );
  }

  cadastrar(usuarioId: string, dados: EnderecoRequest): Observable<EnderecoResponse> {
    return this.http.post<EnderecoResponse>(
      `${this.apiUrl}/usuarios/${usuarioId}/enderecos`,
      dados
    );
  }

  atualizar(
    enderecoId: string,
    dados: EnderecoRequest
  ): Observable<EnderecoResponse> {
    return this.http.put<EnderecoResponse>(
      `${this.apiUrl}/enderecos/${enderecoId}`,
      dados
    );
  }

  excluir(enderecoId: string): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}/enderecos/${enderecoId}`
    );
  }
}

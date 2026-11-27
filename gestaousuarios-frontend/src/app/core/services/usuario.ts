
import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

import {
  UsuarioRequest,
  UsuarioResponse,
  PaginaResponse
} from '../../shared/models/usuario.model';

@Injectable({
  providedIn: 'root'
})
export class UsuarioService {

  private readonly http = inject(HttpClient);

  private readonly apiUrl = 'http://localhost:8080/api/usuarios';

  cadastrar(dados: UsuarioRequest): Observable<UsuarioResponse> {
    return this.http.post<UsuarioResponse>(
      this.apiUrl,
      dados
    );
  }

  listar(pagina: number = 0, tamanho: number = 10): Observable<PaginaResponse<UsuarioResponse>> {
    const params = new HttpParams()
      .set('page', pagina)
      .set('size', tamanho);

    return this.http.get<PaginaResponse<UsuarioResponse>>(
      this.apiUrl,
      { params }
    );
  }

  buscarUsuarioAutenticado(): Observable<UsuarioResponse> {
    return this.http.get<UsuarioResponse>(
      `${this.apiUrl}/me`
    );
  }

}

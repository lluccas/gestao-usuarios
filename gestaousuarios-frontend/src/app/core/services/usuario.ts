
import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { UsuarioRequest, UsuarioAtualizacao, MeuPerfilAtualizacao, UsuarioResponse, PaginaResponse, PerfilUsuario} from '../../shared/models/usuario.model';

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

  listar(
    pagina: number = 0,
    tamanho: number = 10,
    perfil?: PerfilUsuario
  ): Observable<PaginaResponse<UsuarioResponse>> {

    let params = new HttpParams()
      .set('page', pagina)
      .set('size', tamanho);

    if (perfil) {
      params = params.set('perfil', perfil);
    }

    return this.http.get<PaginaResponse<UsuarioResponse>>(
      this.apiUrl,
      { params }
    );
  }
  
  atualizar(id: string, dados: UsuarioAtualizacao): Observable<UsuarioResponse> {
    return this.http.put<UsuarioResponse>(
      `${this.apiUrl}/${id}`,
      dados
    );
  }

  excluir(id: string): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}/${id}`
    );
  }

  buscarUsuarioAutenticado(): Observable<UsuarioResponse> {
    return this.http.get<UsuarioResponse>(
      `${this.apiUrl}/me`
    );
  }

  atualizarMeuPerfil(dados: MeuPerfilAtualizacao): Observable<UsuarioResponse> {
    return this.http.put<UsuarioResponse>(
      `${this.apiUrl}/me`,
      dados
    );
  }

}

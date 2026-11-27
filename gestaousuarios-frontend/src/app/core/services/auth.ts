import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { TokenService } from './token';
import { tap } from 'rxjs';

import {
  LoginRequest,
  LoginResponse
} from '../../shared/models/auth.model';

@Injectable({
  providedIn: 'root'
})
export class AuthService {

  private readonly http = inject(HttpClient);

  private readonly tokenService = inject(TokenService);

  private readonly apiUrl = 'http://localhost:8080/api/auth';

    login(dados: LoginRequest): Observable<LoginResponse> {
      return this.http.post<LoginResponse>(
      `${this.apiUrl}/login`,
      dados
      ).pipe(
        tap((resposta) => {
          this.tokenService.salvarToken(resposta.token);
        })
      );
    }

    logout(): void {
      this.tokenService.removerToken();
    }

    estaAutenticado(): boolean {
      return this.tokenService.possuiToken();
    }
}
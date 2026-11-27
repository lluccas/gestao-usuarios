
import { Injectable } from '@angular/core';

@Injectable({
  providedIn: 'root'
})
export class TokenService {

  private readonly TOKEN_KEY = 'gestao_usuarios_token';

  salvarToken(token: string): void {
    localStorage.setItem(this.TOKEN_KEY, token);
  }

  obterToken(): string | null {
    return localStorage.getItem(this.TOKEN_KEY);
  }

  obterPerfil(): string | null {
    const token = this.obterToken();

    if (!token) {
      return null;
    }

    try {
      const payloadBase64 = token.split('.')[1];

      if (!payloadBase64) {
        return null;
      }

      const payloadFormatado = payloadBase64
        .replace(/-/g, '+')
        .replace(/_/g, '/');

      const payloadComPadding = payloadFormatado.padEnd(
        Math.ceil(payloadFormatado.length / 4) * 4,
        '='
      );

      const payload = JSON.parse(
        atob(payloadComPadding)
      ) as { perfil?: string };

      return payload.perfil ?? null;

    } catch {
      return null;
    }
  }

  removerToken(): void {
    localStorage.removeItem(this.TOKEN_KEY);
  }

  possuiToken(): boolean {
    return this.obterToken() !== null;
  }
}

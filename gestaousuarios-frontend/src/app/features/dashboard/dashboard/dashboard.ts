
import { Component, inject } from '@angular/core';
import { Router } from '@angular/router';

import { AuthService } from '../../../core/services/auth';
import { NotificationService } from '../../../core/services/notification';
import { TokenService } from '../../../core/services/token';

import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';

@Component({
  selector: 'app-dashboard',
  imports: [MatButtonModule, MatIconModule],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css',
})
export class Dashboard {

  private readonly authService = inject(AuthService);
  private readonly notification = inject(NotificationService);
  private readonly router = inject(Router);
  private readonly tokenService = inject(TokenService);

  perfilUsuario = this.tokenService.obterPerfil();

  get ehAdmin(): boolean {
    return this.perfilUsuario === 'ADMIN';
  }

  acessarUsuarios(): void {
    this.router.navigate(['/usuarios']);
  }

  acessarEnderecos(): void {
    this.router.navigate(['/enderecos']);
  }

  sair(): void {
    this.authService.logout();

    this.notification.sucesso('Você saiu do sistema.');

    this.router.navigate(['/login']);
  }

  acessarMeuPerfil(): void {
    this.router.navigate(['/meu-perfil']);
  }
}


import { Component, inject } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';

import { AuthService } from '../../../core/services/auth';
import { NotificationService } from '../../../core/services/notification';
import { LoginRequest } from '../../../shared/models/auth.model';

@Component({
  selector: 'app-login',
  imports: [
    FormsModule,
    RouterLink,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatIconModule
  ],
  templateUrl: './login.html',
  styleUrl: './login.css',
})
export class Login {

  private readonly authService = inject(AuthService);
  private readonly notification = inject(NotificationService);
  private readonly router = inject(Router);

  email = '';
  senha = '';
  carregando = false;

  entrar(form: NgForm): void {

    if (form.invalid || this.carregando) {
      return;
    }

    const dados: LoginRequest = {
      email: this.email,
      senha: this.senha
    };

    this.carregando = true;

    this.authService.login(dados)
      .subscribe({
        next: () => {
          this.notification.sucesso('Login realizado com sucesso!');
          this.router.navigate(['/dashboard']);
        },
        error: () => {
          this.carregando = false;

          this.notification.erro(
            'Não foi possível realizar o login. Verifique suas credenciais e tente novamente.'
          );
        }
      });
  }
}

import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { finalize } from 'rxjs';

import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';

import { UsuarioService } from '../../../core/services/usuario';
import { NotificationService } from '../../../core/services/notification';
import { UsuarioRequest } from '../../../shared/models/usuario.model';
import { HttpErrorResponse } from '@angular/common/http';

@Component({
  selector: 'app-registro',
  imports: [
    FormsModule,
    RouterLink,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatIconModule
  ],
  templateUrl: './registro.html',
  styleUrl: './registro.css',
})
export class Registro {

  private readonly usuarioService = inject(UsuarioService);
  private readonly notification = inject(NotificationService);
  private readonly router = inject(Router);

  nome = '';
  email = '';
  senha = '';
  confirmarSenha = '';
  carregando = false;

  cadastrar(): void {

    if (this.senha !== this.confirmarSenha) {
      this.notification.aviso('As senhas não coincidem.');
      return;
    }

    const dados: UsuarioRequest = {
      nome: this.nome,
      email: this.email,
      senha: this.senha
    };

    this.carregando = true;

    this.usuarioService.cadastrar(dados)
      .pipe(
        finalize(() => {
          this.carregando = false;
        })
      )
      .subscribe({
        next: () => {
          this.notification.sucesso('Cadastro realizado com sucesso!');
          this.router.navigate(['/login']);
        },
        error: (erro: HttpErrorResponse) => {
          const mensagem =
            erro.error?.message ??
            erro.error?.mensagem ??
            'Não foi possível realizar o cadastro. Tente novamente.';

          this.notification.erro(mensagem);
        }
      });
  }
}

import { Component, OnInit, ChangeDetectorRef, inject } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { Router } from '@angular/router';

import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';

import { UsuarioService } from '../../../core/services/usuario';
import { AuthService } from '../../../core/services/auth';
import { NotificationService } from '../../../core/services/notification';

import { MeuPerfilAtualizacao } from '../../../shared/models/usuario.model';

@Component({
  selector: 'app-meu-perfil',
  standalone: true,
  imports: [
    FormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatIconModule
  ],
  templateUrl: './meu-perfil.html',
  styleUrl: './meu-perfil.css',
})
export class MeuPerfil implements OnInit {

  private readonly usuarioService = inject(UsuarioService);
  private readonly authService = inject(AuthService);
  private readonly notification = inject(NotificationService);
  private readonly router = inject(Router);
  private readonly cdr = inject(ChangeDetectorRef);

  nome = '';
  email = '';
  emailOriginal = '';
  senha = '';

  carregando = true;
  salvando = false;

  ngOnInit(): void {
    this.buscarPerfil();
  }

  buscarPerfil(): void {
    this.carregando = true;

    this.usuarioService.buscarUsuarioAutenticado().subscribe({
      next: (usuario) => {
        this.nome = usuario.nome;
        this.email = usuario.email;
        this.emailOriginal = usuario.email;
        this.carregando = false;

        this.cdr.detectChanges();
      },
      error: () => {
        this.carregando = false;
        this.cdr.detectChanges();

        this.notification.erro(
          'Não foi possível carregar seus dados.'
        );
      }
    });
  }

  salvar(form: NgForm): void {
    if (form.invalid || this.salvando) {
      return;
    }

    const emailAlterado = this.email.trim() !== this.emailOriginal;

    const dados: MeuPerfilAtualizacao = {
      nome: this.nome.trim(),
      email: this.email.trim(),
      senha: this.senha.trim() ? this.senha : null
    };

    this.salvando = true;

    this.usuarioService.atualizarMeuPerfil(dados).subscribe({
      next: () => {
        this.salvando = false;

        if (emailAlterado) {
          this.authService.logout();

          this.notification.sucesso(
            'Perfil atualizado! Entre novamente com seu novo e-mail.'
          );

          this.router.navigate(['/login']);
          return;
        }

        this.emailOriginal = this.email.trim();
        this.email = this.email.trim();
        this.nome = this.nome.trim();
        this.senha = '';

        form.resetForm({
          nome: this.nome,
          email: this.email,
          senha: ''
        });

        this.notification.sucesso(
          'Perfil atualizado com sucesso!'
        );

        this.cdr.detectChanges();

        this.router.navigate(['/dashboard']);
      },
      error: () => {
        this.salvando = false;
        this.cdr.detectChanges();

        this.notification.erro(
          'Não foi possível atualizar seu perfil. Verifique os dados e tente novamente.'
        );
      }
    });
  }

  voltar(): void {
    this.router.navigate(['/dashboard']);
  }
}

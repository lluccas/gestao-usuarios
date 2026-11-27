
import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { finalize } from 'rxjs';

import { UsuarioService } from '../../../../core/services/usuario';
import { NotificationService } from '../../../../core/services/notification';
import { UsuarioResponse } from '../../../../shared/models/usuario.model';
import { MatTableModule } from '@angular/material/table';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';


@Component({
  selector: 'app-usuarios-lista',
  imports: [
    CommonModule,
    MatTableModule,
    MatProgressSpinnerModule
  ],
  templateUrl: './usuarios-lista.html',
  styleUrl: './usuarios-lista.css',
})
export class UsuariosLista implements OnInit {

  private readonly usuarioService = inject(UsuarioService);
  private readonly notification = inject(NotificationService);
  private readonly cdr = inject(ChangeDetectorRef);

  usuarios: UsuarioResponse[] = [];
  carregando = false;
  colunas: string[] = ['id', 'nome', 'email', 'dataCriacao'];
  totalUsuarios = 0;
  paginaAtual = 0;
  tamanhoPagina = 10;
  totalPaginas = 0;

  ngOnInit(): void {
    this.carregarUsuarios();
  }

  carregarUsuarios(): void {
    this.carregando = true;

    this.usuarioService.listar(this.paginaAtual, this.tamanhoPagina)
      .pipe(finalize(() => {
        this.carregando = false;
        this.cdr.detectChanges();
      }))
      .subscribe({
        next: (resposta) => {
          console.log('Resposta da API:', resposta);
          console.log('Usuários recebidos:', resposta.content);

          this.usuarios = resposta.content;
          this.totalUsuarios = resposta.totalElements;
          this.totalPaginas = resposta.totalPages;
          this.totalUsuarios = resposta.totalElements;
          this.cdr.detectChanges();

          console.log('Total de usuários:', this.usuarios.length);
        },
        error: (erro) => {
          console.error('Erro ao carregar usuários:', erro);

          this.notification.erro(
            'Não foi possível carregar a lista de usuários.'
          );
        }
      });
  }

  paginaAnterior(): void {
    if (this.paginaAtual > 0) {
      this.paginaAtual--;
      this.carregarUsuarios();
    }
  }

  proximaPagina(): void {
    if (this.paginaAtual < this.totalPaginas - 1) {
      this.paginaAtual++;
      this.carregarUsuarios();
    }
  }
}

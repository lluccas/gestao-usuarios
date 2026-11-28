
import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { finalize } from 'rxjs';

import { UsuarioService } from '../../../../core/services/usuario';
import { NotificationService } from '../../../../core/services/notification';
import {
  UsuarioResponse,
  UsuarioAtualizacao,
  PerfilUsuario
} from '../../../../shared/models/usuario.model';

import { MatTableModule } from '@angular/material/table';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';

@Component({
  selector: 'app-usuarios-lista',
  imports: [
    CommonModule,
    FormsModule,
    RouterLink,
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
  filtroPerfil: PerfilUsuario | '' = '';
  colunas: string[] = ['id', 'nome', 'email', 'perfil', 'dataCriacao', 'acoes'];

  totalUsuarios = 0;
  paginaAtual = 0;
  tamanhoPagina = 10;
  totalPaginas = 0;

  usuarioEmEdicao: UsuarioResponse | null = null;

  dadosEdicao: UsuarioAtualizacao = {
    nome: '',
    email: '',
    perfil: 'USER'
  };

  salvando = false;
  excluindoId: string | null = null;
  paginaDigitada: number | null = null;
  get paginas(): number[] {
    const inicio = Math.floor(this.paginaAtual / 10) * 10;

    const quantidade = Math.min(10, this.totalPaginas - inicio);

    return Array.from(
      { length: quantidade },
      (_, indice) => inicio + indice + 1
    );
  }

  ngOnInit(): void {
    this.carregarUsuarios();
  }

  carregarUsuarios(): void {
    this.carregando = true;

    this.usuarioService.listar(
      this.paginaAtual,
      this.tamanhoPagina,
      this.filtroPerfil || undefined
    )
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

  iniciarEdicao(usuario: UsuarioResponse): void {
    this.usuarioEmEdicao = usuario;

    this.dadosEdicao = {
      nome: usuario.nome,
      email: usuario.email,
      perfil: usuario.perfil
    };
  }

  cancelarEdicao(): void {
    this.usuarioEmEdicao = null;

    this.dadosEdicao = {
      nome: '',
      email: '',
      perfil: 'USER'
    };
  }

  salvarEdicao(): void {
    if (!this.usuarioEmEdicao || this.salvando) {
      return;
    }

    const dados: UsuarioAtualizacao = {
      nome: this.dadosEdicao.nome,
      email: this.dadosEdicao.email,
      perfil: this.dadosEdicao.perfil
    };

    this.salvando = true;

    this.usuarioService.atualizar(this.usuarioEmEdicao.id, dados)
      .pipe(finalize(() => {
        this.salvando = false;
        this.cdr.detectChanges();
      }))
      .subscribe({
        next: (usuarioAtualizado) => {
          this.notification.sucesso('Usuário atualizado com sucesso!');

          this.usuarios = this.usuarios.map(usuario =>
            usuario.id === usuarioAtualizado.id
              ? usuarioAtualizado
              : usuario
          );

          this.cancelarEdicao();
        },
        error: (erro) => {
          console.error('Erro ao atualizar usuário:', erro);

          this.notification.erro(
            erro.error?.detail || 'Não foi possível atualizar o usuário.'
          );
        }
      });
  }

  excluirUsuario(usuario: UsuarioResponse): void {
    const confirmar = window.confirm(
      `Tem certeza que deseja excluir o usuário ${usuario.nome}?`
    );

    if (!confirmar || this.excluindoId) {
      return;
    }

    this.excluindoId = usuario.id;

    this.usuarioService.excluir(usuario.id)
      .pipe(finalize(() => {
        this.excluindoId = null;
        this.cdr.detectChanges();
      }))
      .subscribe({
        next: () => {
          this.notification.sucesso('Usuário excluído com sucesso!');

          if (this.usuarios.length === 1 && this.paginaAtual > 0) {
            this.paginaAtual--;
          }

          this.carregarUsuarios();
        },
        error: (erro) => {
          console.error('Erro ao excluir usuário:', erro);

          this.notification.erro(
            erro.error?.detail || 'Não foi possível excluir o usuário.'
          );
        }
      });
  }

  irParaPagina(pagina: number): void {
  if (pagina < 1 || pagina > this.totalPaginas) {
    return;
  }

  if (pagina === this.paginaAtual + 1) {
    return;
  }

  this.paginaAtual = pagina - 1;
  this.carregarUsuarios();
}

irParaPaginaDigitada(): void {
  if (this.paginaDigitada === null) {
    return;
  }

  this.irParaPagina(this.paginaDigitada);
  this.paginaDigitada = null;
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

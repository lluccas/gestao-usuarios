
import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { UsuarioService } from '../../../../core/services/usuario';
import { EnderecoService } from '../../../../core/services/endereco';
import { NotificationService } from '../../../../core/services/notification';

import { EnderecoRequest, EnderecoResponse } from '../../../../shared/models/endereco.model';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-enderecos-lista',
  imports: [FormsModule, RouterLink],
  templateUrl: './enderecos-lista.html',
  styleUrl: './enderecos-lista.css',
})
export class EnderecosLista implements OnInit {

  private readonly usuarioService = inject(UsuarioService);
  private readonly enderecoService = inject(EnderecoService);
  private readonly notification = inject(NotificationService);

  enderecos: EnderecoResponse[] = [];
  carregando = false;
  mostrarFormulario = false;
  editando = false;
  enderecoEditandoId: string | null = null;
  salvando = false;

  private readonly cdr = inject(ChangeDetectorRef);

  novoEndereco: EnderecoRequest = {
    logradouro: '',
    numero: '',
    complemento: '',
    bairro: '',
    cidade: '',
    estado: '',
    cep: ''
  };

  abrirFormulario(): void {
    this.mostrarFormulario = true;
  }

  cancelarFormulario(): void {
    this.mostrarFormulario = false;
    this.editando = false;
    this.enderecoEditandoId = null;

    this.novoEndereco = {
      logradouro: '',
      numero: '',
      complemento: '',
      bairro: '',
      cidade: '',
      estado: '',
      cep: ''
    };
  }

  editarEndereco(endereco: EnderecoResponse): void {

    this.editando = true;
    this.enderecoEditandoId = endereco.id;

    this.novoEndereco = {
      logradouro: endereco.logradouro,
      numero: endereco.numero,
      complemento: endereco.complemento ?? '',
      bairro: endereco.bairro,
      cidade: endereco.cidade,
      estado: endereco.estado,
      cep: endereco.cep
    };

    this.mostrarFormulario = true;
  }

  atualizarEndereco(): void {

    if (this.salvando || !this.enderecoEditandoId) {
      return;
    }

    this.salvando = true;
    this.cdr.markForCheck();

    this.enderecoService.atualizar(
      this.enderecoEditandoId,
      this.novoEndereco
    ).subscribe({
      next: () => {

        this.notification.sucesso('Endereço atualizado com sucesso!');

        this.mostrarFormulario = false;
        this.salvando = false;
        this.editando = false;
        this.enderecoEditandoId = null;

        this.novoEndereco = {
          logradouro: '',
          numero: '',
          complemento: '',
          bairro: '',
          cidade: '',
          estado: '',
          cep: ''
        };

        this.cdr.markForCheck();

        this.carregarEnderecos();
      },
      error: () => {
        this.salvando = false;
        this.cdr.markForCheck();

        this.notification.erro('Não foi possível atualizar o endereço.');
      }
    });
  }

  ngOnInit(): void {
    this.carregarEnderecos();
  }

  cadastrarEndereco(): void {

    if (this.salvando) {
      return;
    }

    this.salvando = true;
    this.cdr.markForCheck();

    this.usuarioService.buscarUsuarioAutenticado().subscribe({
      next: (usuario) => {

        this.enderecoService.cadastrar(usuario.id, this.novoEndereco).subscribe({
          next: () => {

            this.notification.sucesso('Endereço cadastrado com sucesso!');

            this.mostrarFormulario = false;
            this.salvando = false;

            this.novoEndereco = {
              logradouro: '',
              numero: '',
              complemento: '',
              bairro: '',
              cidade: '',
              estado: '',
              cep: ''
            };

            this.cdr.markForCheck();

            this.carregarEnderecos();
          },
          error: () => {
            this.salvando = false;
            this.cdr.markForCheck();

            this.notification.erro('Não foi possível cadastrar o endereço.');
          }
        });
      },
      error: () => {
        this.salvando = false;
        this.cdr.markForCheck();

        this.notification.erro('Não foi possível identificar o usuário autenticado.');
      }
    });
  }

  excluirEndereco(enderecoId: string): void {

  const confirmar = confirm(
    'Tem certeza de que deseja excluir este endereço?'
  );

  if (!confirmar) {
    return;
  }

  this.enderecoService.excluir(enderecoId).subscribe({
    next: () => {
      this.notification.sucesso('Endereço excluído com sucesso!');

      this.carregarEnderecos();
    },
    error: () => {
      this.notification.erro('Não foi possível excluir o endereço.');
    }
  });
}

  carregarEnderecos(): void {
    this.carregando = true;
    this.cdr.markForCheck();

    this.usuarioService.buscarUsuarioAutenticado().subscribe({
      next: (usuario) => {
        this.enderecoService.listarPorUsuario(usuario.id).subscribe({
          next: (enderecos) => {
            this.enderecos = enderecos;
            this.carregando = false;
            this.cdr.markForCheck();
          },
          error: () => {
            this.carregando = false;
            this.cdr.markForCheck();

            this.notification.erro(
              'Não foi possível carregar os endereços.'
            );
          }
        });
      },
      error: () => {
        this.carregando = false;
        this.cdr.markForCheck();

        this.notification.erro(
          'Não foi possível identificar o usuário autenticado.'
        );
      }
    });
  }
}

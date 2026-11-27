import { Injectable, inject } from '@angular/core';
import { ToastrService } from 'ngx-toastr';

@Injectable({
  providedIn: 'root'
})
export class NotificationService {

  private readonly toastr = inject(ToastrService);

  sucesso(mensagem: string): void {
    this.toastr.success(mensagem, 'Sucesso');
  }

  erro(mensagem: string): void {
    this.toastr.error(mensagem, 'Erro');
  }

  aviso(mensagem: string): void {
    this.toastr.warning(mensagem, 'Atenção');
  }

  informacao(mensagem: string): void {
    this.toastr.info(mensagem, 'Informação');
  }
}
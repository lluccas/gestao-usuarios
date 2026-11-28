
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { of } from 'rxjs';

import { MeuPerfil } from './meu-perfil';
import { UsuarioService } from '../../../core/services/usuario';
import { AuthService } from '../../../core/services/auth';
import { NotificationService } from '../../../core/services/notification';

describe('MeuPerfil', () => {
  let component: MeuPerfil;
  let fixture: ComponentFixture<MeuPerfil>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [MeuPerfil],
      providers: [
        {
          provide: UsuarioService,
          useValue: {
            buscarUsuarioAutenticado: () => of({
              id: '1',
              nome: 'Usuário Teste',
              email: 'teste@email.com',
              perfil: 'USER',
              dataCriacao: '2026-01-01'
            }),
            atualizarMeuPerfil: () => of({})
          }
        },
        {
          provide: AuthService,
          useValue: {
            logout: () => {}
          }
        },
        {
          provide: NotificationService,
          useValue: {
            sucesso: () => {},
            erro: () => {},
            aviso: () => {}
          }
        },
        {
          provide: Router,
          useValue: {
            navigate: () => Promise.resolve(true)
          }
        }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(MeuPerfil);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

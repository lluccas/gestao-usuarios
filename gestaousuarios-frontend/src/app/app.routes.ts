
import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth-guard';

export const routes: Routes = [
  {
    path: 'login',
    loadComponent: () =>
      import('./features/auth/login/login')
        .then(m => m.Login)
  },
  {
    path: 'registro',
    loadComponent: () =>
      import('./features/auth/registro/registro')
        .then(m => m.Registro)
  },
  {
    path: 'dashboard',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/dashboard/dashboard/dashboard')
        .then(m => m.Dashboard)
  },
  {
    path: 'meu-perfil',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/usuarios/meu-perfil/meu-perfil')
        .then(m => m.MeuPerfil)
  },
  {
    path: 'usuarios',
    canActivate: [authGuard],
    data: { perfil: 'ADMIN' },
    loadComponent: () =>
      import('./features/usuarios/lista/usuarios-lista/usuarios-lista')
        .then(m => m.UsuariosLista)
  },
  {
    path: 'enderecos',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/enderecos/lista/enderecos-lista/enderecos-lista')
        .then(m => m.EnderecosLista)
  },
  {
    path: '',
    redirectTo: 'login',
    pathMatch: 'full'
  },
  {
    path: '**',
    redirectTo: 'login'
  }
];

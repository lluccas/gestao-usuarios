
import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';

import { AuthService } from '../services/auth';
import { TokenService } from '../services/token';
export const authGuard: CanActivateFn = (route, state) => {

  const authService = inject(AuthService);
  const tokenService = inject(TokenService);
  const router = inject(Router);

  // Verifica se o usuário está autenticado.
  if (!authService.estaAutenticado()) {
    return router.createUrlTree(['/login']);
  }

  // Verifica se a rota exige um perfil específico.
  const perfilNecessario = route.data['perfil'] as string | undefined;

  if (perfilNecessario) {

    const perfilUsuario = tokenService.obterPerfil();

    if (perfilUsuario !== perfilNecessario) {
      return router.createUrlTree(['/dashboard']);
    }
  }

  return true;
};

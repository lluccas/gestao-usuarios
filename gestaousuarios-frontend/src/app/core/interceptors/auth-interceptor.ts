
import { HttpInterceptorFn, HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';

import { TokenService } from '../services/token';

export const authInterceptor: HttpInterceptorFn = (req, next) => {

  const tokenService = inject(TokenService);
  const router = inject(Router);

  const token = tokenService.obterToken();

  const requisicao = token
    ? req.clone({
        setHeaders: {
          Authorization: `Bearer ${token}`
        }
      })
    : req;

  return next(requisicao).pipe(
    catchError((erro: HttpErrorResponse) => {

      if (erro.status === 401 && token) {
        tokenService.removerToken();
        router.navigate(['/login']);
      }

      return throwError(() => erro);
    })
  );
};

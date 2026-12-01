import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { ApiService } from './api.service';

/** Ajoute « Authorization: Bearer <jeton> » à chaque requête ; si le jeton a expiré (401), retour à la connexion. */
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const api = inject(ApiService), router = inject(Router);
  const requete = api.token ? req.clone({ setHeaders: { Authorization: `Bearer ${api.token}` } }) : req;
  return next(requete).pipe(catchError(e => {
    if (e.status === 401 && !req.url.includes('/api/auth/')) { api.logout(); router.navigate(['/login']); }
    return throwError(() => e);
  }));
};

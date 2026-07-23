import { HttpInterceptorFn, HttpRequest } from '@angular/common/http';
import { inject } from '@angular/core';
import { BehaviorSubject, catchError, filter, switchMap, take, throwError } from 'rxjs';
import { AuthService } from '../services/auth.service';

let isRefreshing = false;
const refreshDone$ = new BehaviorSubject<boolean>(false);

export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);

  return next(req).pipe(
    catchError(err => {
      // Não tenta refresh em rotas de auth para evitar loop
      if (err.status !== 401 || req.url.includes('/auth/')) {
        if (err.status === 401) auth.logout();
        return throwError(() => err);
      }

      if (!isRefreshing) {
        isRefreshing = true;
        refreshDone$.next(false);

        return auth.refreshAccessToken().pipe(
          switchMap(newToken => {
            isRefreshing = false;
            refreshDone$.next(true);
            // Repete a requisição original com o novo token
            return next(addToken(req, newToken));
          }),
          catchError(refreshErr => {
            isRefreshing = false;
            auth.logout();
            return throwError(() => refreshErr);
          }),
        );
      }

      // Outras requisições aguardam o refresh em andamento
      return refreshDone$.pipe(
        filter(done => done),
        take(1),
        switchMap(() => next(addToken(req, auth.token ?? ''))),
      );
    }),
  );
};

function addToken(req: HttpRequest<unknown>, token: string): HttpRequest<unknown> {
  return req.clone({ setHeaders: { Authorization: `Bearer ${token}` } });
}

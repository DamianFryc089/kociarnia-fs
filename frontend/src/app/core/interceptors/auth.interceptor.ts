import {HttpInterceptorFn} from '@angular/common/http';
import {inject, Injector, PLATFORM_ID} from '@angular/core';
import {isPlatformBrowser} from '@angular/common';
import {AuthService} from '../services/auth.service';
import {catchError, switchMap, throwError} from 'rxjs';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const platformId = inject(PLATFORM_ID);
  if (!isPlatformBrowser(platformId)) {
    return next(req);
  }

  const injector = inject(Injector);

  const authService = () => injector.get(AuthService);
  const token = authService().accessToken;

  let clonedReq = req;
  if (token) {
    clonedReq = req.clone({
      setHeaders: { Authorization: `Bearer ${token}` }
    });
  }
  return next(clonedReq).pipe(
    catchError(err => {
      // only try to refresh on 401
      if (err.status === 401 && !authService().isRefreshing) {
        return authService().refreshAccessToken().pipe(
          switchMap(() => {
            // rebuild request with new token
            const newToken = authService().accessToken;
            const retryReq = req.clone({
              setHeaders: newToken ? { Authorization: `Bearer ${newToken}` } : {}
            });
            return next(retryReq);
          }),
          catchError(refreshErr => {
            // if refresh failed, logout and propagate error
            authService().logout();
            return throwError(() => refreshErr);
          })
        );
      }
      return throwError(() => err);
    })
  );
};

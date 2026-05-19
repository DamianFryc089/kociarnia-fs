import {inject, Injectable, PLATFORM_ID} from '@angular/core';
import {CanActivate, Router} from '@angular/router';
import {AuthService} from '../services/auth.service';
import {isPlatformBrowser} from '@angular/common';

@Injectable({
  providedIn: 'root'
})
/**
 * Guard that protects routes from unauthenticated users.
 * If the user is not authenticated, they will be redirected to the login page.
 */
export class AuthGuard implements CanActivate {

  private authService = inject(AuthService);
  private router = inject(Router);
  private readonly platformId = inject(PLATFORM_ID);

  async canActivate(): Promise<boolean> {
    if (!isPlatformBrowser(this.platformId)) {
      return true;
    }

    await this.authService.waitUntilReady();
    if (this.authService.isAuthenticated()) {
      return true;
    } else {
      const returnUrl = this.router.url.split('?')[0]
      this.router.navigate(['/login'], {queryParams: {returnUrl: returnUrl}});
      return false;
    }
  }
}

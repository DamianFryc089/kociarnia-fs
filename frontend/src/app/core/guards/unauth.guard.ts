import {inject, Injectable, PLATFORM_ID} from '@angular/core';
import {CanActivate, Router} from '@angular/router';
import {AuthService} from '../services/auth.service';
import {isPlatformBrowser} from '@angular/common';

@Injectable({
  providedIn: 'root'
})
/**
 * Guard that allows access to routes only if the user is NOT authenticated.
 * If the user is authenticated, they will be redirected to the home page.
 */
export class UnauthGuard implements CanActivate {

  private authService = inject(AuthService);
  private router = inject(Router);
  private readonly platformId = inject(PLATFORM_ID);

  async canActivate(): Promise<boolean> {
    if (!isPlatformBrowser(this.platformId)) {
      return true;
    }

    await this.authService.waitUntilReady();
    if (this.authService.isAuthenticated()) {
      this.router.navigate(['/']);
      return false;
    } else {
      return true;
    }
  }
}

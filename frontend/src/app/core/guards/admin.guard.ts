import {inject, Injectable, PLATFORM_ID} from '@angular/core';
import {CanActivate, Router} from '@angular/router';
import {AuthService} from '../services/auth.service';
import {isPlatformBrowser} from '@angular/common';

@Injectable({
  providedIn: 'root'
})
/**
 * Guard that protects routes from non-admin users.
 * If the user is not an admin, they will be redirected to the home page.
 */
export class AdminGuard implements CanActivate {

  private authService = inject(AuthService);
  private router = inject(Router);
  private readonly platformId = inject(PLATFORM_ID);

  async canActivate(): Promise<boolean> {
    if (!isPlatformBrowser(this.platformId)) {
      return false;
    }

    await this.authService.waitUntilReady();
    if (this.authService.isAdmin()) {
      return true;
    } else {
      this.router.navigate(['/']);
      return false;
    }
  }
}

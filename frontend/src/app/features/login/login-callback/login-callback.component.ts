import {Component, inject, OnInit, PLATFORM_ID, signal} from '@angular/core';
import {ActivatedRoute, Router, RouterLink} from '@angular/router';
import {AuthService} from '../../../core/services/auth.service';
import {ErrorResponse} from '../../../core/models/error.models';
import {FormResultComponent} from '../../../shared/layout/error-field/form-result.component';
import {isPlatformBrowser} from '@angular/common';
import {TranslocoPipe} from '@jsverse/transloco';

@Component({
  selector: 'mws-login-callback',
  standalone: true,
  imports: [FormResultComponent, RouterLink, TranslocoPipe],
  templateUrl: './login-callback.component.html',
  styleUrl: './login-callback.component.scss',
})
export class LoginCallbackComponent implements OnInit {
  private static readonly GOOGLE_RETURN_URL_KEY = 'google_login_return_url';

  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly authService = inject(AuthService);
  private readonly platformId = inject(PLATFORM_ID);

  protected readonly isLoading = signal(true);
  protected readonly errorMessage = signal<ErrorResponse | undefined>(undefined);

  ngOnInit(): void {
    if (!isPlatformBrowser(this.platformId)) {
      return;
    }

    const exchangeCode = this.route.snapshot.queryParamMap.get('exchangeCode');

    if (!exchangeCode) {
      this.isLoading.set(false);
      this.errorMessage.set({
        message: 'Missing login exchange code.',
        timestamp: Date.now(),
        details: null
      });
      return;
    }

    this.authService.exchangeGoogleCode(exchangeCode).subscribe({
      next: () => {
        const returnUrl = this.readReturnUrl();
        this.router.navigateByUrl(returnUrl).then(r => r);
      },
      error: (err) => {
        this.isLoading.set(false);
        this.errorMessage.set((err.error as ErrorResponse | undefined) ?? {
          message: 'Login failed.',
          timestamp: Date.now(),
          details: null
        });
      }
    });
  }

  private readReturnUrl(): string {
    if (!isPlatformBrowser(this.platformId)) {
      return '/';
    }

    const returnUrl = sessionStorage.getItem(LoginCallbackComponent.GOOGLE_RETURN_URL_KEY) || '/';
    sessionStorage.removeItem(LoginCallbackComponent.GOOGLE_RETURN_URL_KEY);
    return returnUrl.startsWith('/') ? returnUrl : '/';
  }

}

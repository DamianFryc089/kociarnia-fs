import {isPlatformBrowser} from '@angular/common';
import {Component, inject, OnInit, PLATFORM_ID, signal} from '@angular/core';
import {AbstractControl, FormBuilder, ReactiveFormsModule, ValidationErrors, Validators} from '@angular/forms';
import {ActivatedRoute, Router} from '@angular/router';
import {AuthService} from '../../core/services/auth.service';

import {ErrorResponse} from '../../core/models/error.models';
import {FormResultComponent} from '../../shared/layout/error-field/form-result.component';
import {AuthRequest, RegisterRequest} from '../../core/models/auth.models';
import {TranslocoPipe} from '@jsverse/transloco';

@Component({
  selector: 'mws-login',
  standalone: true,
  imports: [ReactiveFormsModule, FormResultComponent, TranslocoPipe],
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.scss']
})
export class LoginComponent implements OnInit {
  private static readonly GOOGLE_RETURN_URL_KEY = 'google_login_return_url';

  private readonly fb = inject(FormBuilder);
  protected readonly authService = inject(AuthService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);
  private readonly platformId = inject(PLATFORM_ID);

  errorMessage = signal<ErrorResponse | undefined>(undefined);
  successMessage = signal<string | undefined>(undefined);
  isLoading = signal<boolean>(false);
  loginMode = signal<"LOGIN" | "REGISTER">("LOGIN")
  regControlsVisible = signal(false);
  regControlsHiding = signal(false);

  returnUrl: string = '/';

  readonly usernameCtrl = this.fb.control('', [Validators.required, Validators.minLength(this.authService.usernameLengths[0]), Validators.maxLength(this.authService.usernameLengths[1])]);
  readonly passwordCtrl = this.fb.control('', [Validators.required, Validators.minLength(this.authService.passwordLengths[0]), Validators.maxLength(this.authService.passwordLengths[1])]);
  readonly emailCtrl = this.fb.control('');
  readonly confirmPasswordCtrl = this.fb.control('');

  readonly passwordGroup = this.fb.group({
    password: this.passwordCtrl,
    confirmPassword: this.confirmPasswordCtrl
  });

  readonly authForm = this.fb.group({
    username: this.usernameCtrl,
    email: this.emailCtrl,
    passwordForm: this.passwordGroup,
  });

  ngOnInit() {
    this.returnUrl = this.route.snapshot.queryParams['returnUrl'] || '/';
  }

  protected startGoogleLogin(): void {
    if (!isPlatformBrowser(this.platformId)) {
      return;
    }

    sessionStorage.setItem(LoginComponent.GOOGLE_RETURN_URL_KEY, this.returnUrl);
    globalThis.location.href = this.authService.getGoogleLoginUrl();
  }

  protected changeMode(mode: "LOGIN" | "REGISTER") {
    if (mode == this.loginMode()) {
      return;
    }

    this.loginMode.set(mode);
    if (mode == "LOGIN") {
      this.regControlsVisible.set(false);
      this.regControlsHiding.set(true);
      this.confirmPasswordCtrl.reset();
      this.emailCtrl.reset();
      this.emailCtrl.clearValidators();
      this.confirmPasswordCtrl.clearValidators();
      this.passwordGroup.clearValidators();
    } else {
      this.emailCtrl.setValidators([Validators.required, Validators.email]);
      this.confirmPasswordCtrl.setValidators([Validators.required]);
      this.passwordGroup.setValidators(LoginComponent.passwordMatch);

      this.regControlsVisible.set(true);
      this.regControlsHiding.set(false);
    }

    this.emailCtrl.updateValueAndValidity({emitEvent: false});
    this.confirmPasswordCtrl.updateValueAndValidity({emitEvent: false});
    this.passwordGroup.updateValueAndValidity({emitEvent: false});
  }


  onLoginSubmit(): void {
    if (this.authForm.invalid) {
      this.authForm.markAllAsTouched();
      return;
    }

    this.isLoading.set(true);
    this.errorMessage.set(undefined);

    if (this.loginMode() == "LOGIN") {
      const loginReq: AuthRequest = {
        username: this.authForm.value.username ?? '',
        password: this.authForm.value.passwordForm?.password ?? ''
      }

      this.authService.login(loginReq).subscribe({
        next: () => {
          this.router.navigateByUrl(this.returnUrl).then(r => r);
        },
        error: (err) => this.handleError(err)
      });
    } else if (this.loginMode() == "REGISTER") {
      const registerReq: RegisterRequest = {
        username: this.authForm.value.username ?? '',
        email: this.authForm.value.email ?? '',
        password: this.authForm.value.passwordForm?.password ?? '',
      }

      this.authService.register(registerReq).subscribe({
        next: () => {
          this.isLoading.set(false);
          this.changeMode("LOGIN");
          this.authForm.reset();
          this.errorMessage.set(undefined);
          this.successMessage.set("login.status.registered");
        },
        error: (err) => this.handleError(err)
      });
    }

  }

  handleError(err: any) {
    this.isLoading.set(false);
    const errorResponse = err.error as ErrorResponse;
    this.errorMessage.set(errorResponse);
    this.successMessage.set(undefined);
  }

  static passwordMatch(group: AbstractControl): ValidationErrors | null {
    const password = group.value.password;
    const confirm = group.value.confirmPassword;
    return password === confirm ? null : {matchingError: true};
  }

  onAnimEnd(e: AnimationEvent) {
    if (e.animationName.includes('slide-out')) {
      this.regControlsHiding.set(false);
      this.regControlsVisible.set(false);
    }
  }
}

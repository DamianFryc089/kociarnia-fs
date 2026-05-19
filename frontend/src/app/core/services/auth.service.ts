import {computed, inject, Injectable, makeStateKey, PLATFORM_ID, signal} from '@angular/core';
import {isPlatformBrowser} from '@angular/common';
import {HttpClient} from '@angular/common/http';
import {AuthRequest, AuthResponse, MeResponse, RegisterRequest, RegisterResponse, User} from '../models/auth.models';
import {catchError, finalize, firstValueFrom, of, tap} from 'rxjs';
import {ApiConfigService} from './api-config.service';

makeStateKey<AuthResponse>('user_state');
const LOCALSTORAGE_USER_KEY = 'auth_user';

@Injectable({providedIn: 'root'})
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly platformId = inject(PLATFORM_ID);

  private readonly apiConf = inject(ApiConfigService);
  private readonly API_URL = this.apiConf.baseUrl + '/auth';

  public readonly usernameLengths = [3, 25];
  public readonly passwordLengths = [8, 50];

  readonly authReady = signal(false);
  currentUser = signal<User | null>(null);
  isAuthenticated = computed(() => !!this.currentUser());
  isAdmin = computed(() => this.currentUser()?.role === 'ROLE_ADMIN');

  private _accessToken: string | null = null;
  private _isRefreshing = false;

  get accessToken(): string | null {
    return this._accessToken || null;
  }

  get isRefreshing(): boolean {
    return this._isRefreshing;
  }

  async initialize(): Promise<void> {
    if (!isPlatformBrowser(this.platformId)) {
      this.authReady.set(true);
      return;
    }

    const localUser = localStorage.getItem(LOCALSTORAGE_USER_KEY);
    if (!localUser) {
      this.authReady.set(true);
      return;
    }

    try {
      const parsedUser = JSON.parse(localUser);
      this.currentUser.set(parsedUser);

      await new Promise(r => setTimeout(r, 0));

      await firstValueFrom(
        this.refreshAccessToken().pipe(
          catchError(err => {
            this.logout();
            return of(null);
          })
        )
      );
    } catch (e) {
      this.logout();
    } finally {
      this.authReady.set(true);
    }
  }


  fetchProfile() {
    return this.http.get<MeResponse>(`${this.API_URL}/me`);
  }

  waitUntilReady(): Promise<void> {
    if (this.authReady()) {
      return Promise.resolve();
    }
    return new Promise<void>((resolve) => {
      const check = () => {
        if (this.authReady()) {
          resolve();
        } else {
          setTimeout(check, 50);
        }
      };
      check();
    });
  }


  login(credentials: AuthRequest) {
    return this.http.post<AuthResponse>(`${this.API_URL}/login`, credentials).pipe(
      tap(response => this.persistAuthResponse(response))
    );
  }

  refreshAccessToken() {
    this._accessToken = null;
    this._isRefreshing = true;
    return this.http.post<AuthResponse>(`${this.API_URL}/refresh`, {}).pipe(
      tap(response => this.persistAuthResponse(response)),
      finalize(() => this._isRefreshing = false)
    );
  }

  exchangeGoogleCode(exchangeCode: string) {
    return this.http.post<AuthResponse>(`${this.API_URL}/google/exchange`, null, {
      params: {exchangeCode}
    }).pipe(
      tap(response => this.persistAuthResponse(response))
    );
  }

  getGoogleLoginUrl(): string {
    return `${this.API_URL}/google/start`;
  }

  register(credentials: RegisterRequest) {
    return this.http.post<RegisterResponse>(`${this.API_URL}/register`, credentials);
  }

  logout() {
    this.currentUser.set(null);
    this._accessToken = null;
    if (isPlatformBrowser(this.platformId)) {
      localStorage.removeItem(LOCALSTORAGE_USER_KEY);
      this.http.post(`${this.API_URL}/logout`, {}).subscribe({
        error: () => { /* ignore logout errors (expired cookie etc.) */ }
      });
    }
  }

  private persistAuthResponse(response: AuthResponse): void {
    const user: User = {
      id: response.id,
      username: response.username,
      role: response.role
    };

    if (isPlatformBrowser(this.platformId)) {
      localStorage.setItem(LOCALSTORAGE_USER_KEY, JSON.stringify(user));
    }
    this.currentUser.set(user);
    this._accessToken = response.accessToken;
  }

}

import {computed, inject, Injectable, makeStateKey, PLATFORM_ID, signal} from '@angular/core';
import {isPlatformBrowser} from '@angular/common';
import {HttpClient} from '@angular/common/http';
import {AuthRequest, AuthResponse, MeResponse, RegisterRequest, RegisterResponse} from '../models/auth.models';
import {tap} from 'rxjs';
import {EnvDataService} from './env-data.service';

makeStateKey<AuthResponse>('user_state');
const LOCALSTORAGE_USER_KEY = 'auth_user';

@Injectable({providedIn: 'root'})
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly platformId = inject(PLATFORM_ID);

  private readonly envData = inject(EnvDataService);
  private readonly API_URL = this.envData.baseUrl + '/auth';

  public readonly usernameLengths = [3, 25];
  public readonly passwordLengths = [8, 50];

  readonly authReady = signal(false);
  currentUser = signal<AuthResponse | null>(null);
  isAuthenticated = computed(() => !!this.currentUser());
  isAdmin = computed(() => this.currentUser()?.role === 'ROLE_ADMIN');

  constructor() {
    this.initializeUser();
  }

  private initializeUser(): void {
    if (isPlatformBrowser(this.platformId)) {
      const localUser = localStorage.getItem(LOCALSTORAGE_USER_KEY);
      if (localUser) {
        try {
          const parsedUser = JSON.parse(localUser);
          this.currentUser.set(parsedUser);

        } catch (e) {
          this.logout();
        }
      }
      this.authReady.set(true);
    }
  }

  fetchProfile() {
    return this.http.get<MeResponse>(`${this.API_URL}/me`);
  }

  login(credentials: AuthRequest) {
    return this.http.post<AuthResponse>(`${this.API_URL}/login`, credentials).pipe(
      tap(response => this.persistAuthResponse(response))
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
    if (isPlatformBrowser(this.platformId)) {
      localStorage.removeItem(LOCALSTORAGE_USER_KEY);
    }
    this.currentUser.set(null);
  }

  private persistAuthResponse(response: AuthResponse): void {
    if (isPlatformBrowser(this.platformId)) {
      localStorage.setItem(LOCALSTORAGE_USER_KEY, JSON.stringify(response));
    }
    this.currentUser.set(response);
  }

}

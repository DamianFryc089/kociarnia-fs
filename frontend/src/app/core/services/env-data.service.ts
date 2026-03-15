import {Injectable} from '@angular/core';

@Injectable({
  providedIn: 'root'
})
export class EnvDataService {
  private readonly _baseUrl =
    ((import.meta as any)?.env?.NG_APP_BACKEND_URL as string | undefined) ?? '/api';

  public get baseUrl(): string {
    return this._baseUrl?.replace(/\/$/, '') || '';
  }

  public get getWSUrl(): string {
    const base = this.baseUrl;
    if (!base) return '';

    if (base.startsWith('/')) {
      const protocol = globalThis.location.protocol === 'https:' ? 'wss:' : 'ws:';
      return `${protocol}//${globalThis.location.host}${base}`;
    }

    try {
      const url = new URL(base);
      url.protocol = url.protocol === 'https:' ? 'wss:' : 'ws:';
      return url.href.replace(/\/$/, '');
    } catch (e) {
      console.error('Invalid BACKEND_URL in .env', e);
      return '';
    }
  }
}

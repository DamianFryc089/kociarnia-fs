import {inject, Injectable, PLATFORM_ID} from '@angular/core';
import {isPlatformBrowser} from '@angular/common';
import {environment} from "../../../environments/environment";

@Injectable({
  providedIn: 'root'
})
export class ApiConfigService {
  platformId = inject(PLATFORM_ID);

  readonly baseUrl = environment.baseUrl;

  get wsUrl(): string {
    if (!isPlatformBrowser(this.platformId)) return '';

    const protocol = globalThis.location.protocol === 'https:' ? 'wss:' : 'ws:';
    return `${protocol}//${globalThis.location.host}/api/ws`;
  }
}

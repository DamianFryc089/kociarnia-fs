import {ApplicationConfig, provideZoneChangeDetection} from '@angular/core';
import {provideRouter, TitleStrategy, withComponentInputBinding, withInMemoryScrolling} from '@angular/router';

import {routes} from './app.routes';
import {provideClientHydration, withEventReplay} from '@angular/platform-browser';
import {provideHttpClient, withFetch, withInterceptors} from '@angular/common/http';
import {authInterceptor} from './core/interceptors/auth.interceptor';
import {CustomTitleStrategy} from './core/strategies/title.service';

export const appConfig: ApplicationConfig = {
  providers:
    [
      provideHttpClient(withInterceptors([authInterceptor]), withFetch()),
      provideZoneChangeDetection({eventCoalescing: true}),
      provideRouter(routes, withInMemoryScrolling({scrollPositionRestoration: "enabled"}), withComponentInputBinding()),
      provideClientHydration(withEventReplay()),
      { provide: TitleStrategy, useClass: CustomTitleStrategy }
    ]
};

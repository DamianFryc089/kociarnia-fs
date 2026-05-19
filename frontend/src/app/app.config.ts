import {ApplicationConfig, inject, isDevMode, provideAppInitializer, provideZoneChangeDetection} from '@angular/core';
import {provideRouter, TitleStrategy, withComponentInputBinding, withInMemoryScrolling} from '@angular/router';
import {routes} from './app.routes';
import {provideClientHydration, withEventReplay} from '@angular/platform-browser';
import {provideHttpClient, withFetch, withInterceptors} from '@angular/common/http';
import {authInterceptor} from './core/interceptors/auth.interceptor';
import {CustomTitleStrategy} from './core/strategies/title.service';
import {LanguageService} from './core/services/language.service';
import {provideTransloco, translocoConfig} from '@jsverse/transloco';
import {AppTranslocoLoader} from './core/i18n/transloco-loader';

export const appConfig: ApplicationConfig = {
  providers:
    [
      provideHttpClient(withInterceptors([authInterceptor]), withFetch()),
      provideTransloco({
        config: translocoConfig({
          availableLangs: ['en', 'pl'],
          defaultLang: 'en',
          fallbackLang: 'en',
          reRenderOnLangChange: true,
          prodMode: !isDevMode()
        }),
        loader: AppTranslocoLoader
      }),
      provideZoneChangeDetection({eventCoalescing: true}),
      provideRouter(routes, withInMemoryScrolling({scrollPositionRestoration: "enabled"}), withComponentInputBinding()),
      provideClientHydration(withEventReplay()),
      provideAppInitializer(() => {
        const languageService = inject(LanguageService);
        return languageService.initialize();
      }),
      {provide: TitleStrategy, useClass: CustomTitleStrategy}
    ]
};

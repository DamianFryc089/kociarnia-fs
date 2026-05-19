import {provideServerRendering, withRoutes} from '@angular/ssr';
import {ApplicationConfig, mergeApplicationConfig} from '@angular/core';
import {appConfig} from './app.config';
import {serverRoutes} from './app.routes.server';
import {provideTranslocoLoader} from '@jsverse/transloco';
import {AppServerTranslocoLoader} from './core/i18n/transloco-server-loader';

const serverConfig: ApplicationConfig = {
  providers: [
    provideServerRendering(withRoutes(serverRoutes)),
    provideTranslocoLoader(AppServerTranslocoLoader)
  ]
};

export const config = mergeApplicationConfig(appConfig, serverConfig);

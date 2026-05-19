import {DOCUMENT, isPlatformBrowser} from '@angular/common';
import {inject, Injectable, PLATFORM_ID, REQUEST, signal} from '@angular/core';
import {TranslocoService} from '@jsverse/transloco';

export type AppLanguage = 'en' | 'pl';

@Injectable({providedIn: 'root'})
export class LanguageService {
  private readonly transloco = inject(TranslocoService);
  private readonly platformId = inject(PLATFORM_ID);
  private readonly document = inject(DOCUMENT);

  readonly language = signal<AppLanguage>('en');

  initialize() {
    const lang = this.readSavedLanguage();
    this.language.set(lang);
    this.transloco.setActiveLang(lang);
    return this.transloco.load(lang);
  }

  toggleLanguage() {
    this.setLanguage(this.language() === 'en' ? 'pl' : 'en');
  }

  setLanguage(language: AppLanguage) {
    this.language.set(language);
    this.transloco.setActiveLang(language);

    if (isPlatformBrowser(this.platformId)) {
      localStorage.setItem('lang', language);
      this.document.cookie = `lang=${language};path=/;max-age=31536000`;
    }
  }

  private readSavedLanguage(): AppLanguage {
    if (isPlatformBrowser(this.platformId)) {
      return (localStorage.getItem('lang') as AppLanguage) || 'en';
    }

    const request = inject(REQUEST, {optional: true});
    if (request) {
      const cookies = request.headers.get('cookie') || '';
      const langMatch = new RegExp(/lang=(pl|en)/).exec(cookies);
      if (langMatch) {
        return langMatch[1] as AppLanguage;
      }
    }

    return 'en';
  }
}

import {Injectable} from '@angular/core';
import {Translation, TranslocoLoader} from '@jsverse/transloco';
import {Observable, of} from 'rxjs';
import {join} from 'node:path';
import * as fs from 'node:fs';

@Injectable({providedIn: 'root'})
export class AppServerTranslocoLoader implements TranslocoLoader {
  getTranslation(lang: string): Observable<Translation> {
    const transPath = join(process.cwd(), 'dist', 'frontend', 'browser', 'i18n');
    const path = `${transPath}/${lang}.json`;

    if (fs.existsSync(path)) {
      const data = JSON.parse(fs.readFileSync(path, 'utf8'));
      return of(data);
    }
    return of({});
  }
}

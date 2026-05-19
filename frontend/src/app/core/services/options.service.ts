import {effect, inject, Injectable, PLATFORM_ID, signal} from '@angular/core';
import {isPlatformBrowser} from '@angular/common';
import {LanguageService} from './language.service';

export type SoundLevel = 0 | 0.5 | 1;

@Injectable({providedIn: 'root'})
export class OptionsService {
  private readonly platformId = inject(PLATFORM_ID);
  private readonly languageService = inject(LanguageService);

  isDarkMode = signal<boolean>(true);
  isPawsMode = signal<boolean>(false);
  soundLevel = signal<SoundLevel>(1);
  language = this.languageService.language;
  optionsYPosition = signal<number>(100);
  optionsEdge = signal<"left" | "right">("right");

  constructor() {
    if (isPlatformBrowser(this.platformId)) {
      const savedTheme = localStorage.getItem('theme');
      const savedPaws = localStorage.getItem('paws');
      const savedSoundLevel = localStorage.getItem('soundLevel');
      const savedY = localStorage.getItem('optionsYPosition');
      const savedEdge = localStorage.getItem('optionsEdge');

      this.isDarkMode.set(savedTheme !== 'light');
      this.isPawsMode.set(savedPaws === 'true');
      this.soundLevel.set(this.parseSoundLevel(savedSoundLevel));
      if (savedY) this.optionsYPosition.set(Number(savedY));
      if (savedEdge) this.optionsEdge.set(savedEdge as 'left' | 'right');

      effect(() => {
        const mode = this.isDarkMode() ? 'dark' : 'light';
        localStorage.setItem('theme', mode);
        localStorage.setItem('paws', String(this.isPawsMode()));
        localStorage.setItem('soundLevel', String(this.soundLevel()));
        localStorage.setItem('optionsYPosition', this.optionsYPosition().toString());
        localStorage.setItem('optionsEdge', this.optionsEdge());

        document.body.classList.toggle('light-theme', !this.isDarkMode());
      });
    }
  }

  toggleTheme() {
    this.isDarkMode.update(val => !val);
  }

  togglePaws() {
    this.isPawsMode.update(val => !val);
  }

  toggleSound() {
    const nextLevel: Record<SoundLevel, SoundLevel> = {
      0: 0.5,
      0.5: 1,
      1: 0
    };

    this.soundLevel.update(level => nextLevel[level]);
  }

  toggleLanguage() {
    this.languageService.toggleLanguage();
  }

  updatePosition(y: number, edge: 'left' | 'right') {
    this.optionsYPosition.set(y);
    this.optionsEdge.set(edge);
  }

  private parseSoundLevel(value: string | null): SoundLevel {
    if (value === '0' || value === '0.5' || value === '1') {
      return Number(value) as SoundLevel;
    }

    return 1;
  }

}

import {effect, inject, Injectable, PLATFORM_ID, signal} from '@angular/core';
import {isPlatformBrowser} from '@angular/common';

@Injectable({providedIn: 'root'})
export class OptionsService {
  private readonly platformId = inject(PLATFORM_ID);

  isDarkMode = signal<boolean>(true);
  isPawsMode = signal<boolean>(false);
  language = signal<"en" | "pl">("en");
  optionsYPosition = signal<number>(100);
  optionsEdge = signal<"left" | "right">("right");

  constructor() {
    if (isPlatformBrowser(this.platformId)) {
      const savedTheme = localStorage.getItem('theme');
      const savedPaws = localStorage.getItem('paws');
      const savedY = localStorage.getItem('optionsYPosition');
      const savedEdge = localStorage.getItem('optionsEdge');

      this.isDarkMode.set(savedTheme !== 'light');
      this.isPawsMode.set(savedPaws === 'true');
      if (savedY) this.optionsYPosition.set(Number(savedY));
      if (savedEdge) this.optionsEdge.set(savedEdge as 'left' | 'right');

      effect(() => {
        const mode = this.isDarkMode() ? 'dark' : 'light';
        localStorage.setItem('theme', mode);
        localStorage.setItem('paws', String(this.isPawsMode()));
        localStorage.setItem('optionsYPosition', this.optionsYPosition().toString());
        localStorage.setItem('optionsEdge', this.optionsEdge());

        if (this.isDarkMode()) {
          document.body.classList.add('dark-theme');
        } else {
          document.body.classList.remove('dark-theme');
        }
      });
    }
  }

  toggleTheme() {
    this.isDarkMode.update(val => !val);
  }

  togglePaws() {
    this.isPawsMode.update(val => !val);
  }

  toggleLanguage() {
    const language = this.language() === "en" ? "pl" : "en";
    this.language.set(language);
  }

  updatePosition(y: number, edge: 'left' | 'right') {
    this.optionsYPosition.set(y);
    this.optionsEdge.set(edge);
  }


}

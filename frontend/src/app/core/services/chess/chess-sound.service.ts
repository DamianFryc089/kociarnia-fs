import {inject, Injectable} from '@angular/core';
import {OptionsService} from '../options.service';

type ChessSoundName = 'move' | 'capture' | 'promotion';

@Injectable({
  providedIn: 'root'
})
export class ChessSoundService {
  private readonly optionsService = inject(OptionsService);
  private readonly sounds = {
    move: this.createAudio('/sounds/chaos-chess/move.mp3'),
    capture: this.createAudio('/sounds/chaos-chess/capture.mp3'),
    promotion: this.createAudio('/sounds/chaos-chess/promotion.mp3')
  } satisfies Record<ChessSoundName, HTMLAudioElement | null>;

  playMove() {
    this.play('move');
  }

  playCapture() {
    this.play('capture');
  }

  playPromotion() {
    this.play('promotion');
  }

  private play(name: ChessSoundName) {
    const soundLevel = this.optionsService.soundLevel();
    if (soundLevel === 0) return;

    const audio = this.sounds[name];
    if (!audio) return;

    audio.pause();
    audio.currentTime = 0;
    audio.volume = soundLevel;
    audio.playbackRate = name === 'promotion' ? 1 : this.randomPlaybackRate();

    void audio.play().catch(() => {});
  }

  private randomPlaybackRate() {
    return 0.9 + Math.random() * 0.2;
  }

  private createAudio(src: string): HTMLAudioElement | null {
    if (typeof Audio === 'undefined') {
      return null;
    }

    const audio = new Audio(src);
    audio.preload = 'auto';
    return audio;
  }
}

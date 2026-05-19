import {afterNextRender, Component, DestroyRef, effect, inject, input, signal, WritableSignal} from '@angular/core';
import {PlayerData} from '../../../../core/models/chess/chess-player.models';
import {ChessPlayerService} from '../../../../core/services/chess/chess-player.service';
import {takeUntilDestroyed} from '@angular/core/rxjs-interop';
import {TranslocoPipe} from '@jsverse/transloco';

@Component({
  selector: 'mws-chess-player-name',
  imports: [TranslocoPipe],
  templateUrl: './chess-player-name.component.html',
  styleUrl: './chess-player-name.component.scss'
})
export class ChessPlayerNameComponent {
  id = input.required<number>();
  nameOnly = input<boolean>(false);
  playerService = inject(ChessPlayerService)
  player: WritableSignal<PlayerData | undefined> = signal(undefined);
  showTooltip = false;
  private readonly destroyRef = inject(DestroyRef);

  tooltipTop = 0;
  tooltipLeft = 0;


  constructor() {
    this.playerService.dataUpdated$
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(() => {
        const updatedData = this.playerService.playersCache[String(this.id())];
        if (updatedData) {
          this.player.set(updatedData);
        }
      });

    afterNextRender(() => {
      this.loadPlayerData();
    });
    effect(() => {
      this.loadPlayerData();
    });
  }

  private loadPlayerData() {
    const currentId = String(this.id());
    const cached = this.playerService.playersCache[currentId];
    if (cached) {
      this.player.set(cached);
    }
    this.playerService.loadPlayer(String(currentId));
  }

  updatePosition(event: MouseEvent) {
    if (this.nameOnly()) return;
    const rect = (event.currentTarget as HTMLElement).getBoundingClientRect();

    this.tooltipTop = rect.top - 10;
    this.tooltipLeft = rect.left + (rect.width / 2);
    this.showTooltip = true;
  }
}

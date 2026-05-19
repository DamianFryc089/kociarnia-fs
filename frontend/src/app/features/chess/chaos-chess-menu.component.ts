import {afterNextRender, Component, DestroyRef, inject, signal} from '@angular/core';
import {Router, RouterLink} from '@angular/router';
import {AuthService} from '../../core/services/auth.service';
import {FormsModule} from '@angular/forms';
import {ChessLobbyService} from '../../core/services/chess/chess-lobby.service';
import {LobbyBrief} from '../../core/models/chess/chess-lobby.models';
import {ChessPlayerNameComponent} from './shared/player-name/chess-player-name.component';
import {catchError, EMPTY, interval, startWith, switchMap, take} from 'rxjs';
import {takeUntilDestroyed} from '@angular/core/rxjs-interop';
import {ChessGameService} from '../../core/services/chess/chess-game.service';
import {ChessPlayerService} from '../../core/services/chess/chess-player.service';
import {TranslocoPipe} from '@jsverse/transloco';

@Component({
  selector: 'mws-chaos-chess',
  imports: [
    FormsModule,
    RouterLink,
    ChessPlayerNameComponent,
    TranslocoPipe
  ],
  templateUrl: './chaos-chess-menu.component.html',
  standalone: true,
  styleUrl: './chaos-chess-menu.component.scss'
})
export class ChaosChessMenuComponent {
  public readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly lobbyService = inject(ChessLobbyService);
  private readonly gameService = inject(ChessGameService);
  private readonly playerService = inject(ChessPlayerService);
  private readonly destroyRef = inject(DestroyRef);

  lobbyIdInput = signal('');
  gameIdInput = signal('');

  openLobbies = signal<LobbyBrief[]>([]);
  onlinePlayers = signal(0);

  constructor() {
    afterNextRender(() => {
      this.startPolling();
    });
  }

  private startPolling() {
    interval(5000)
      .pipe(
        startWith(0),
        switchMap(() => this.lobbyService.getLobbies()),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe({
        next: (data) => this.openLobbies.set(data),
        error: (err) => console.error('Error loading lobbies:', err)
      });

    interval(30000)
      .pipe(
        startWith(0),
        switchMap(() => this.playerService.getOnlinePlayerCount()),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe({
        next: (data) => this.onlinePlayers.set(data.count),
        error: (err) => console.error('Error loading online player count:', err)
      });
  }

  joinLobby(id: string | number) {
    if (id == null) return;

    this.lobbyService.getLobbyCheck(Number(id)).pipe(
      take(1),
      catchError(() => EMPTY)
    ).subscribe(() => {
      this.router.navigate(['/chaos-chess/lobby', id]).then(r => r);
    });
  }

  joinGame(id: string) {
    if (!id) return;

    this.gameService.getGameCheck(Number(id)).pipe(
      take(1),
      catchError(() => EMPTY)
    ).subscribe(() => {
      this.router.navigate(['/chaos-chess/game', id]).then(r => r);
    });

  }

  createLobby() {
    if (!this.auth.isAuthenticated()) return;

    this.lobbyService.createLobby().subscribe({
      next: (res) => {
        if (res.success) {
          this.router.navigate(['/chaos-chess/lobby', res.lobbyId]).then(r => r);
        }
      }
    });
  }

}

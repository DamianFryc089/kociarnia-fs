import {effect, inject, Injectable, signal} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {bufferTime, filter, Subject} from 'rxjs';
import {PlayerData} from '../../models/chess/chess-player.models';
import {EnvDataService} from '../env-data.service';
import {AuthService} from '../auth.service';

@Injectable({
  providedIn: 'root'
})
export class ChessPlayerService {
  private readonly http = inject(HttpClient);
  private readonly auth = inject(AuthService);

  private readonly envData = inject(EnvDataService);
  private readonly API_URL = this.envData.baseUrl + '/players/info';
  private readonly ME_URL = this.envData.baseUrl + '/players/me';

  public me = signal<PlayerData | null>(null);
  public playersCache: Record<string, PlayerData> = {};
  private readonly queue$ = new Subject<string>();
  public dataUpdated$ = new Subject<void>();

  constructor() {

    effect(() => {
      this.auth.currentUser();
      this.fetchMe();
    });

    this.queue$.pipe(
      bufferTime(50),
      filter(ids => ids.length > 0)
    ).subscribe(ids => {
      const uniqueIds = [...new Set(ids)];
      this.http.post<PlayerData[]>(this.API_URL, { ids: uniqueIds })
        .subscribe(players => {
          players.forEach(p => this.playersCache[p.id] = p);
          this.dataUpdated$.next();
        });
    });
    if (this.auth.isAuthenticated()) {
      this.fetchMe();
    }
  }

  public fetchMe() {
    this.http.get<PlayerData>(this.ME_URL).subscribe({
      next: (player) => {
        this.me.set(player);
      },
      error: (err) => {
        this.me.set(null);
      }
    });
  }

  loadPlayer(id: string) {
    if (!this.playersCache[id]) {
      this.queue$.next(id);
    }
  }
}

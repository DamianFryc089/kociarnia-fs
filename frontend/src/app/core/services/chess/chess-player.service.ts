import {afterNextRender, effect, inject, Injectable, signal} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {bufferTime, filter, Subject} from 'rxjs';
import {OnlineCountValue, PlayerData} from '../../models/chess/chess-player.models';
import {ApiConfigService} from '../api-config.service';
import {AuthService} from '../auth.service';

@Injectable({
  providedIn: 'root'
})
export class ChessPlayerService {
  private readonly http = inject(HttpClient);
  private readonly auth = inject(AuthService);

  private readonly apiConf = inject(ApiConfigService);
  private readonly API_URL = this.apiConf.baseUrl;

  public me = signal<PlayerData | null>(null);
  public playersCache: Record<string, PlayerData> = {};
  private readonly queue$ = new Subject<string>();
  public dataUpdated$ = new Subject<void>();

  constructor() {

    effect(() => {
      this.auth.currentUser();
      this.fetchMe();
    });

    afterNextRender(() => {
      this.queue$.pipe(
        bufferTime(50),
        filter(ids => ids.length > 0)
      ).subscribe(ids => {
        const uniqueIds = [...new Set(ids)];
        this.http.post<PlayerData[]>(`${this.API_URL}/players/info`, {ids: uniqueIds})
          .subscribe(players => {
            players.forEach(p => this.playersCache[p.id] = p);
            this.dataUpdated$.next();
          });
      });
    })
  }

  fetchMe() {
    if (!this.auth.isAuthenticated())
      return;

    this.http.get<PlayerData>(`${this.API_URL}/players/me`).subscribe({
      next: (player) => {
        this.me.set(player);
      },
      error: () => {
        this.me.set(null);
      }
    });
  }

  loadPlayer(id: string) {
    if (!this.playersCache[id]) {
      this.queue$.next(id);
    }
  }

  getOnlinePlayerCount() {
    return this.http.get<OnlineCountValue>(`${this.API_URL}/players/online-count`);
  }
}

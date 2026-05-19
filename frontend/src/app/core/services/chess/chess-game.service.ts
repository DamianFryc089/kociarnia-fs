import {inject, Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {Observable} from 'rxjs';
import {ApiConfigService} from '../api-config.service';
import {GameInfo} from '../../models/chess/chess-game.models';
import {ArchivedGameDataRespond} from '../../models/chess/chess-game.models';

@Injectable({
  providedIn: 'root'
})
export class ChessGameService {
  private readonly http = inject(HttpClient);

  private readonly apiConf = inject(ApiConfigService);
  private readonly API_URL = this.apiConf.baseUrl;

  getGameCheck(gameId: number): Observable<GameInfo> {
    return this.http.get<GameInfo>(`${this.API_URL}/games/${gameId}`);
  }

  getArchiveGame(gameId: number): Observable<ArchivedGameDataRespond> {
    return this.http.get<ArchivedGameDataRespond>(`${this.API_URL}/games/archived/${gameId}`);
  }
}

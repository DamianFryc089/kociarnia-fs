import {inject, Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {Observable} from 'rxjs';
import {EnvDataService} from '../env-data.service';
import {GameInfo} from '../../models/chess/chess-game-ws.models';
import {ArchivedGameDataRespond} from '../../models/chess/chess-game.models';

@Injectable({
  providedIn: 'root'
})
export class ChessGameService {
  private readonly http = inject(HttpClient);

  private readonly envData = inject(EnvDataService);
  private readonly API_URL = this.envData.baseUrl;

  getGameCheck(gameId: number): Observable<GameInfo> {
    return this.http.get<GameInfo>(`${this.API_URL}/games/${gameId}`);
  }

  getArchiveGame(gameId: number): Observable<ArchivedGameDataRespond> {
    return this.http.get<ArchivedGameDataRespond>(`${this.API_URL}/games/archived/${gameId}`);
  }
}

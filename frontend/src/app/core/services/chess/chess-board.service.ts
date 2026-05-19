import {inject, Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {map, Observable, shareReplay} from 'rxjs';
import {ApiConfigService} from '../api-config.service';
import {AvailableBoard} from '../../models/chess/chess-board.models';

@Injectable({
  providedIn: 'root'
})
export class ChessBoardService {
  private readonly http = inject(HttpClient);

  private readonly apiConf = inject(ApiConfigService);
  private readonly API_URL = this.apiConf.baseUrl + '/lobbies/boards';

  private boardsCache$?: Observable<AvailableBoard[]>;

  getAvailableBoards(): Observable<AvailableBoard[]> {
    this.boardsCache$ ??= this.http.get<AvailableBoard[]>(this.API_URL).pipe(
      shareReplay(1)
    );
    return this.boardsCache$;
  }

  getBoard(id: number): Observable<AvailableBoard | undefined> {
    return this.getAvailableBoards().pipe(
      map(response => response.find(board => board.boardId === id))
    );
  }
}

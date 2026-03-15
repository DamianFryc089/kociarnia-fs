import {inject, Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {map, Observable, shareReplay} from 'rxjs';
import {AvailableBoard, BoardsDataResponse} from '../../models/chess/chess-lobby.models';
import {EnvDataService} from '../env-data.service';

@Injectable({
  providedIn: 'root'
})
export class ChessBoardService {
  private readonly http = inject(HttpClient);

  private readonly envData = inject(EnvDataService);
  private readonly API_URL = this.envData.baseUrl + '/lobbies/boards';

  private boardsCache$?: Observable<BoardsDataResponse>;

  getAvailableBoards(): Observable<BoardsDataResponse> {
    this.boardsCache$ ??= this.http.get<BoardsDataResponse>(this.API_URL).pipe(
      shareReplay(1)
    );
    return this.boardsCache$;
  }

  getBoard(id: number): Observable<AvailableBoard | undefined> {
    return this.getAvailableBoards().pipe(
      map(response => response.boards.find(board => board.boardId === id))
    );
  }
}

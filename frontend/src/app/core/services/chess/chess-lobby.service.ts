import {inject, Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {Observable} from 'rxjs';
import {CreateLobbyResponse, LobbyBrief} from '../../models/chess/chess-lobby.models';
import {EnvDataService} from '../env-data.service';

@Injectable({
  providedIn: 'root'
})
export class ChessLobbyService {
  private readonly http = inject(HttpClient);

  private readonly envData = inject(EnvDataService);
  private readonly API_URL = this.envData.baseUrl;

  getLobbies(): Observable<LobbyBrief[]> {
    return this.http.get<LobbyBrief[]>(`${this.API_URL}/lobbies`);
  }

  getLobbyCheck(lobbyId : number): Observable<LobbyBrief> {
    return this.http.get<LobbyBrief>(`${this.API_URL}/lobbies/${lobbyId}`);
  }

  createLobby(): Observable<CreateLobbyResponse> {
    return this.http.post<CreateLobbyResponse>(`${this.API_URL}/lobbies`, {});
  }
}

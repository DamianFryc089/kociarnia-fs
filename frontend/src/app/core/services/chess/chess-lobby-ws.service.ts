import {inject, Injectable} from '@angular/core';
import {Subject} from 'rxjs';
import {AuthService} from '../auth.service';
import {
  CreateGameResponse,
  LobbyChangeRequest,
  LobbyResponse,
  WsMessage
} from '../../models/chess/chess-lobby-ws.models';
import {ChatMessageIn, ChatMessageOut} from '../../models/chess/chess-chat.models';
import {EnvDataService} from '../env-data.service';
import {BaseWsService} from '../base-ws.service';

@Injectable({
  providedIn: 'root'
})
export class ChessLobbyWsService extends BaseWsService {
  private readonly auth = inject(AuthService);
  private readonly envData = inject(EnvDataService);
  private readonly WS_API_URL = this.envData.getWSUrl + '/ws/lobbies';

  public lobbyState$ = new Subject<LobbyResponse>();
  public chatMessages$ = new Subject<ChatMessageOut>();
  public gameCreated$ = new Subject<CreateGameResponse>();

  protected buildUrl(lobbyId: string): string {
    const token = this.auth.currentUser()?.token;
    let wsUrl = `${this.WS_API_URL}/${lobbyId}`;
    if (token) {
      wsUrl += `?token=${token}`;
    }
    return wsUrl;
  }

  protected requestInitialState(): void {
    this.requestLobbyState();
  }

  protected handleApplicationMessage(msg: WsMessage): void {
    switch (msg.type) {
      case 'LOBBY_STATE':
        this.lobbyState$.next(msg.payload);
        break;
      case 'CHAT_MESSAGE':
        this.chatMessages$.next(msg.payload);
        break;
      case 'GAME_CREATED':
        this.gameCreated$.next(msg.payload);
        break;
      case 'ERROR':
        console.warn('Lobby ws error:', msg.payload);
        break;
      default:
        console.warn('Unknown message type:', msg.type);
    }
  }

  public sendLobbyChange(lobbyChange: LobbyChangeRequest): void {
    this.send({ type: 'LOBBY_CHANGE', payload: lobbyChange });
  }

  public sendChatMessage(message: ChatMessageIn): void {
    this.send({ type: 'CHAT_MESSAGE', payload: message });
  }

  public requestLobbyState(): void {
    this.send({ type: 'LOBBY_STATE' });
  }

  public createGame(): void {
    this.send({ type: 'CREATE_GAME' });
  }

  protected override getSocketLabel(): string {
    return 'Lobby websocket';
  }
}

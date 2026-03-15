import {inject, Injectable} from '@angular/core';
import {webSocket, WebSocketSubject} from 'rxjs/webSocket';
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

@Injectable({
  providedIn: 'root'
})
export class ChessLobbyWsService {
  private readonly auth = inject(AuthService);
  private socket$!: WebSocketSubject<WsMessage>;

  private readonly envData = inject(EnvDataService);
  private readonly WS_API_URL = this.envData.getWSUrl + '/ws/lobbies';

  public lobbyState$ = new Subject<LobbyResponse>();
  public chatMessages$ = new Subject<ChatMessageOut>();
  public gameCreated$ = new Subject<CreateGameResponse>();
  public onError$ = new Subject<void>();

  public connect(lobbyId: string): void {
    const token = this.auth.currentUser()?.token;
    let WS_URL = this.WS_API_URL + '/' + lobbyId;
    if (token)
      WS_URL += `?token=${token}`;

    this.socket$ = webSocket<WsMessage>({
      url: WS_URL,
      closeObserver: {
        next: (closeEvent: CloseEvent) => {
          if (closeEvent.code != 1000) {
            this.onError$.next();
          }
        }
      }
    });

    this.socket$.subscribe({
      next: (msg) => this.handleMessage(msg),
      error: (err) => console.error('WebSocket Error:', err),
      complete: () => console.log('WebSocket Closed')
    });
  }

  private handleMessage(msg: WsMessage): void {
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
        console.warn("Lobby Ws error: " + msg.payload);
        break;
      default:
        console.warn('Unknown message type:', msg.type);
    }
  }

  public sendLobbyChange(lobbyChange: LobbyChangeRequest): void {
    this.socket$.next({ type: 'LOBBY_CHANGE', payload: lobbyChange });
  }

  public sendChatMessage(message: ChatMessageIn): void {
    this.socket$.next({ type: 'CHAT_MESSAGE', payload: message });
  }

  public requestLobbyState(): void {
    this.socket$.next({ type: 'LOBBY_STATE' });
  }

  public createGame(): void {
    this.socket$.next({ type: 'CREATE_GAME' });
  }

  public disconnect(): void {
    if (this.socket$) {
      this.socket$.complete();
    }
  }
}

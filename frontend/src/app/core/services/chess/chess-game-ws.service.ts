import {inject, Injectable} from '@angular/core';
import {AuthService} from '../auth.service';
import {webSocket, WebSocketSubject} from 'rxjs/webSocket';
import {Subject} from 'rxjs';
import {
  ActionRequest,
  ActionResult,
  GameInfo,
  GameOutcome,
  GameStateValue,
  OfferRequest,
  OfferResponse
} from '../../models/chess/chess-game-ws.models';
import {WsMessage} from '../../models/chess/chess-lobby-ws.models';
import {ChatMessageIn, ChatMessageOut} from '../../models/chess/chess-chat.models';
import {EnvDataService} from '../env-data.service';

@Injectable({
  providedIn: 'root'
})
export class ChessGameWsService {
  private readonly auth = inject(AuthService);
  private socket$!: WebSocketSubject<WsMessage>;

  private readonly envData = inject(EnvDataService);
  private readonly WS_API_URL = this.envData.getWSUrl + '/ws/games';

  public gameInfo$ = new Subject<GameInfo>();
  public offer$ = new Subject<OfferResponse>();
  public gameState$ = new Subject<GameStateValue>();
  public chatMessages$ = new Subject<ChatMessageOut>();
  public moves$ = new Subject<ActionResult>();
  public endGame$ = new Subject<GameOutcome>();
  public onError$ = new Subject<void>();

  public connect(gameId: string): void {
    const token = this.auth.currentUser()?.token;
    let WS_URL = this.WS_API_URL + '/' + gameId;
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
      case 'GAME_INFO':
        this.gameInfo$.next(msg.payload);
        break;
      case 'GAME_STATE':
        this.gameState$.next(msg.payload);
        break;
      case 'CHAT_MESSAGE':
        this.chatMessages$.next(msg.payload);
        break;
      case 'ACTION_RESPONSE':
        this.moves$.next(msg.payload);
        break;
      case 'GAME_OUTCOME':
        this.endGame$.next(msg.payload);
        break;
      case 'OFFER_RESPONSE':
        this.offer$.next(msg.payload);
        break;
      case 'ERROR':
        console.warn("Game Ws error: " + msg.payload);
        break;

      default:
        console.warn('Unknown message type:', msg.type);
    }
  }

  public sendAction(action: ActionRequest): void {
    this.socket$.next({type: 'ACTION', payload: action});
  }

  public sendChatMessage(message: ChatMessageIn): void {
    this.socket$.next({type: 'CHAT_MESSAGE', payload: message});
  }

  public requestGameState(): void {
    this.socket$.next({type: 'REQUEST_GAME_STATE'});
  }

  public disconnect(): void {
    if (this.socket$) {
      this.socket$.complete();
    }
  }

  public handleOffer(offerRequest: OfferRequest) {
    this.socket$.next({type: 'OFFER_REQUEST', payload: offerRequest});
  }
}

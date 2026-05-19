import {inject, Injectable} from '@angular/core';
import {AuthService} from '../auth.service';
import {Subject} from 'rxjs';
import {
  ActionRequest,
  ActionResult,
  GameInfo,
  GameOutcome,
  GameStateValue,
  OfferRequest,
  OfferResponse
} from '../../models/chess/chess-game.models';
import {WsMessage} from '../../models/chess/chess-lobby.models';
import {ChatMessageIn, ChatMessageOut} from '../../models/chess/chess-chat.models';
import {ApiConfigService} from '../api-config.service';
import {BaseWsService} from '../base-ws.service';

@Injectable({
  providedIn: 'root'
})
export class ChessGameWsService extends BaseWsService {
  private readonly auth = inject(AuthService);
  private readonly apiConf = inject(ApiConfigService);
  private readonly WS_API_URL = this.apiConf.wsUrl + '/games';

  public gameInfo$ = new Subject<GameInfo>();
  public offer$ = new Subject<OfferResponse>();
  public gameState$ = new Subject<GameStateValue>();
  public chatMessages$ = new Subject<ChatMessageOut>();
  public actions$ = new Subject<ActionResult>();
  public endGame$ = new Subject<GameOutcome>();

  protected buildUrl(gameId: string): string {
    let wsUrl = `${this.WS_API_URL}/${gameId}`;
    const token = this.auth.accessToken;
    if (token) {
      wsUrl += `?accessToken=${token}`;
    }
    return wsUrl;
  }

  protected requestInitialState(): void {
    this.requestGameInfo();
    this.requestGameState();
  }

  protected handleApplicationMessage(msg: WsMessage): void {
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
        this.actions$.next(msg.payload);
        break;
      case 'GAME_OUTCOME':
        this.endGame$.next(msg.payload);
        break;
      case 'OFFER_RESPONSE':
        this.offer$.next(msg.payload);
        break;
      case 'ERROR':
        console.warn('Game ws error:', msg.payload);
        break;
      default:
        console.warn('Unknown message type:', msg.type);
    }
  }

  public sendAction(action: ActionRequest): void {
    this.send({type: 'ACTION', payload: action});
  }

  public sendChatMessage(message: ChatMessageIn): void {
    this.send({type: 'CHAT_MESSAGE', payload: message});
  }

  public requestGameState(): void {
    this.send({type: 'REQUEST_GAME_STATE'});
  }

  public requestGameInfo(): void {
    this.send({type: 'REQUEST_GAME_INFO'});
  }

  public handleOffer(offerRequest: OfferRequest) {
    this.send({type: 'OFFER_REQUEST', payload: offerRequest});
  }

  protected override getSocketLabel(): string {
    return 'Game websocket';
  }
}

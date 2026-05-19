import {
  Component,
  computed,
  inject,
  OnDestroy,
  OnInit,
  PLATFORM_ID,
  signal,
  Signal,
  ViewChild,
  WritableSignal
} from '@angular/core';
import {ActivatedRoute, Router} from '@angular/router';
import {AuthService} from '../../../core/services/auth.service';
import {take} from 'rxjs';
import {isPlatformBrowser} from '@angular/common';
import {ChessGameWsService} from '../../../core/services/chess/chess-game-ws.service';
import {FormsModule} from '@angular/forms';
import {ChatMessageIn, ChatMessageOut} from '../../../core/models/chess/chess-chat.models';
import {ChatComponent} from '../shared/chat/chat.component';
import {
  ActionRequest,
  ActionResult,
  GameInfo, GameState,
  GameStateValue,
  OfferResponse,
  OfferType, Team,
  TeamState
} from '../../../core/models/chess/chess-game.models';
import {ChessBoardService} from '../../../core/services/chess/chess-board.service';
import {ChessBoardComponent} from '../shared/chess-board/chess-board.component';
import {ChessPlayerNameComponent} from '../shared/player-name/chess-player-name.component';
import {HandshakeIcon, LucideAngularModule} from 'lucide-angular';
import {TranslocoPipe} from '@jsverse/transloco';
import {TeamTimerManager} from './team-timer.manager';
import {AvailableBoard} from '../../../core/models/chess/chess-board.models';


@Component({
  selector: 'mws-chess-game',
  imports: [
    FormsModule,
    ChatComponent,
    ChessBoardComponent,
    ChessPlayerNameComponent,
    LucideAngularModule,
    TranslocoPipe
  ],
  templateUrl: './chess-game.component.html',
  standalone: true,
  styleUrl: './chess-game.component.scss',
})
export class ChessGameComponent implements OnInit, OnDestroy {

  private readonly auth = inject(AuthService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  protected readonly wsService = inject(ChessGameWsService);
  private readonly boardService = inject(ChessBoardService)
  private readonly platformId = inject(PLATFORM_ID);
  protected readonly HandshakeIcon = HandshakeIcon;
  gameId = signal<number | null>(null)
  chatMessages = signal<ChatMessageOut[]>([]);
  gameInfo: WritableSignal<GameInfo | undefined> = signal(undefined);
  gameState: WritableSignal<GameStateValue | undefined> = signal(undefined);
  boardInfo: WritableSignal<AvailableBoard | undefined> = signal(undefined); // not used currently
  offers: WritableSignal<OfferResponse[]> = signal([]);
  drawWaiting = signal(false)
  undoWaiting = signal(false);

  private readonly teamTimer = new TeamTimerManager((updatedTeams) => {
    this.gameState.update(state => state ? {...state, teams: updatedTeams} : state);
  });

  // Board Rotation
  manualRotation = signal<number | undefined>(undefined)
  canRotateBoard = computed<boolean>(() => {
    const gameState = this.gameState();
    if (gameState == null) return false;
    return gameState.board.at(0)?.length == gameState.board.length;
  })

  boardRotateValue = computed<0 | 1 | 2 | 3>(() => {
    const manualRotation = this.manualRotation();
    if (manualRotation != undefined) return (manualRotation % 4) as 0 | 1 | 2 | 3;
    const gameState = this.gameState();
    const currentPlayerId = this.auth.currentUser()?.id;

    if (!gameState || !currentPlayerId) return 0;
    if (gameState.board.at(0)?.length !== gameState.board.length) return 0;

    const teamId = gameState.turnOrder.find(p => p.playerId === currentPlayerId)?.teamId;
    if (teamId == null) return 0;
    return (teamId % 4) as 0 | 1 | 2 | 3;
  });

  playerTeams = computed<Team[]>(() => {
    const gameTeams = this.gameState()?.teams;
    const currentPlayerId = this.auth.currentUser()?.id;
    if (gameTeams == null || currentPlayerId == null) return [];

    return gameTeams.filter(team => team.players.includes(currentPlayerId));
  })

  playerPlayingTeams = computed<Team[]>(
    () => this.playerTeams().filter(team => team.status == "PLAYING")
  )

  isPlaying = computed<boolean>(() => this.playerPlayingTeams().length > 0)

  yourTeamTurn = computed<number | null>(() => {
    const gameState = this.gameState();
    const gameInfo = this.gameInfo();
    if (gameState === undefined || gameState.gameState === "OVER" || gameInfo === undefined)
      return null;
    const currentPlayer = gameState.turnOrder.at(gameState.turnPointer)
    if (currentPlayer == null)
      return null;
    const thisPlayerId = this.auth.currentUser()?.id;
    if (thisPlayerId == null) return currentPlayer.teamId; // spectator

    return currentPlayer.playerId === thisPlayerId ? currentPlayer.teamId : null;
  })

  showOverlay = signal(true);
  winners: Signal<{ state: TeamState, winners: number[] } | null> = computed(() => {
    const gameState = this.gameState();
    if (gameState?.gameState != "OVER") return null;

    // If the game is over, determine if it's a win/loss/draw and who the winners are.
    const teamInfos = gameState.teams;
    let state: TeamState = "PLAYING";
    if (teamInfos.some(t => t.status === 'WON'))
      state = 'WON';
    else if (teamInfos.some(t => t.status === 'DREW'))
      state = 'DREW';
    if (state == "PLAYING") return null;

    const winners = teamInfos
      .filter(team => team.status === state)
      .flatMap(team => team.players);

    const distinctWinners = Array.from(new Set(winners));
    return {state, winners: distinctWinners};
  });

  @ViewChild(ChessBoardComponent) boardComponent!: ChessBoardComponent;

  ngOnInit() {
    const gameId = this.route.snapshot.paramMap.get('id');

    if (isPlatformBrowser(this.platformId) && gameId) {
      this.gameId.set(Number(gameId));
      this.wsService.connect(gameId).then();

      this.wsService.offer$.subscribe(offer => {
        const playerId = this.auth.currentUser()?.id;
        if (playerId == null || this.playerPlayingTeams().length == 0) return;

        let offerWaiting;
        if (offer.type == "DRAW") offerWaiting = this.drawWaiting;
        if (offer.type == "UNDO") offerWaiting = this.undoWaiting;

        switch (offer.offerResult) {
          case "STARTED":
            offerWaiting?.set(true);
            // If the player is the author of the offer, do not show it in the list of active offers.
            if (playerId == offer.playerId)
              break;

            // For resignations, only show the offer if it is relevant to the player (i.e., if it's from a team the player is on).
            if (offer.type === "RESIGN" && !this.playerPlayingTeams().some(team => team.teamId === offer.teamId))
              break;

            // For other offer types, show all offers from other players.
            this.offers.set([...this.offers(), offer]);
            break;
          case "ADDED":
            offerWaiting?.set(true);
            break;
          case "ACCEPTED":
            offerWaiting?.set(false);
            if (offer.type === 'UNDO') {
              this.drawWaiting.set(false);
              this.undoWaiting.set(false);
              this.offers.set([]);
            }
            break;
          case 'REJECTED':
            // Remove the active offer notification(s) for this rejection.
            this.offers.update(prevOffers =>
              prevOffers.filter(prevOffer =>
                offer.type === 'RESIGN'
                  ? !(prevOffer.type === 'RESIGN' && prevOffer.teamId === offer.teamId)
                  : prevOffer.type !== offer.type
              )
            );
            offerWaiting?.set(false);
            break;
          case "DUPLICATE":
            console.warn("Duplicate offer not allowed")
            break;
          case "NOT_ALLOWED":
            console.warn("Not allowed action")
            break;
        }
      });

      this.wsService.gameInfo$.subscribe(gameInfo => {
        this.gameInfo.set(gameInfo);
        this.boardService.getBoard(gameInfo.boardId).pipe(take(1)).subscribe(res => {
          this.boardInfo.set(res);
        });
      });

      this.wsService.onError$.subscribe(() => {
        this.router.navigate(['/chaos-chess']).then(r => r);
      });

      this.wsService.gameState$.subscribe(gameState => {
        this.teamTimer.stop();
        this.gameState.set(gameState);
        this.teamTimer.updateTimerData(this.gameState());
      });

      this.wsService.actions$.subscribe(async actionResult => {
        await this.handleActionUpdate(actionResult)
      });

      this.wsService.chatMessages$.subscribe(msg => {
        this.chatMessages.update(msgs => [...msgs, msg]);
      });
    }
  }

  async handleActionUpdate(actionResult: ActionResult) {
    let gameState = this.gameState();
    if (gameState == null) return;

    if (actionResult.status == "MOVE_REJECTED" || !actionResult.changes) {
      console.error('Move rejected by server:', actionResult.message);
      return;
    }

    let gameEnded = false;
    let nextTurn = 0;
    let updatedTeams = gameState.teams;
    let updatedTurnOrder = gameState.turnOrder;

    for (const change of actionResult.changes) {
      nextTurn = change.turn + 1;
      if (change.type == "TEAM_STATUS") {
        updatedTeams = updatedTeams.map(team => {
          if (team.teamId === change.teamId)
            return {...team, status: change.teamStatusTo};
          return team;
        });

        // If a team lost, set playing to false
        if (change.teamStatusTo == "LOST") {
          gameState.turnOrder.forEach(
            turn => {
              if (turn.teamId === change.teamId) turn.playing = false;
            }
          )
        }

        if (change.teamStatusTo == "WON" || change.teamStatusTo == "DREW")
          gameEnded = true;
      }
    }

    updatedTeams = updatedTeams.map(team => {
      const newTime = actionResult.timeLeftForTeams?.[team.teamId];
      return {...team, time: newTime};
    });

    let newGameState: GameState = gameEnded ? "OVER" : gameState.gameState;
    newGameState = newGameState == "STOPPED" ? "RUNNING" : newGameState;

    this.gameState.set({
      ...gameState,
      turnPointer: actionResult.turnPointer,
      gameState: newGameState,
      currentTurn: nextTurn,
      teams: updatedTeams,
      turnOrder: updatedTurnOrder
    });

    this.teamTimer.updateTimerData(this.gameState());

    const wasYourTurn: boolean = actionResult.performerId == this.auth.currentUser()?.id;
    await this.boardComponent.setChanges(actionResult.changes, wasYourTurn);
  }

  handleSendMessage(message: ChatMessageIn) {
    this.wsService.sendChatMessage(message);
    if (message.type == "ENEMY") {
      const playerId = this.auth.currentUser()?.id;
      if (playerId == null) return;
      const selfMessage: ChatMessageOut = {...message, from: playerId};
      this.chatMessages.update(msgs => [...msgs, selfMessage])
    }
  }

  formatTeamTime(timeMs: number): string {
    const seconds = Math.floor(timeMs / 1000);
    const tenths = Math.floor((timeMs % 1000) / 100);
    return `${seconds}.${tenths}`;
  }

  makeAction(actionRequest: ActionRequest) {
    const state = this.gameState()?.gameState;
    if (state == undefined || state === "OVER" || !this.isPlaying()) return;
    this.wsService.sendAction(actionRequest);
  }


  protected handleOffer(selectedOffer: OfferResponse, rejected: boolean) {
    this.offers.update(prevOffers => prevOffers.filter(offer =>
      !(offer.type === selectedOffer.type &&
        offer.playerId === selectedOffer.playerId &&
        offer.offerResult === selectedOffer.offerResult &&
        offer.teamId === selectedOffer.teamId)
    ));
    const offerTeamResponse =
      this.playerPlayingTeams().some(team => team.teamId === selectedOffer.teamId)
        ? selectedOffer.teamId
        : this.playerPlayingTeams().at(0)?.teamId;
    if (offerTeamResponse == null) return;
    this.wsService.handleOffer({type: selectedOffer.type, isRejection: rejected, teamId: offerTeamResponse});
  }

  protected createOffer(offerType: OfferType) {
    const playerTeam = this.yourTeamTurn() || this.playerPlayingTeams().at(0)?.teamId;
    if (playerTeam == null)
      return;

    this.wsService.handleOffer({type: offerType, isRejection: false, teamId: playerTeam});
  }

  ngOnDestroy() {
    this.wsService.disconnect();
    this.teamTimer.dispose();
  }

}

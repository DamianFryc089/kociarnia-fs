import {ApplicationRef, Component, computed, inject, OnDestroy, OnInit, PLATFORM_ID, signal} from '@angular/core';
import {ActivatedRoute, Router} from '@angular/router';
import {isPlatformBrowser} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {ChessLobbyWsService} from '../../../core/services/chess/chess-lobby-ws.service';
import {AuthService} from '../../../core/services/auth.service';
import {debounceTime, distinctUntilChanged, Subject, Subscription} from 'rxjs';
import {ChatComponent} from '../shared/chat/chat.component';
import {LobbyChangeRequest, LobbyResponse} from '../../../core/models/chess/chess-lobby.models';
import {ChatMessageIn, ChatMessageOut} from '../../../core/models/chess/chess-chat.models';
import {ChessBoardService} from '../../../core/services/chess/chess-board.service';
import {ChessPlayerNameComponent} from '../shared/player-name/chess-player-name.component';
import {LobbyBoardConfigComponent} from './lobby-board-config/lobby-board-config.component';
import {TranslocoPipe} from '@jsverse/transloco';
import {AvailableBoard} from '../../../core/models/chess/chess-board.models';

@Component({
  selector: 'mws-chess-lobby',
  standalone: true,
  imports: [FormsModule, ChatComponent, ChessPlayerNameComponent, LobbyBoardConfigComponent, TranslocoPipe],
  templateUrl: './chess-lobby.component.html',
  styleUrl: './chess-lobby.component.scss'
})
export class ChessLobbyComponent implements OnInit, OnDestroy {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly wsService = inject(ChessLobbyWsService);
  private readonly boardService = inject(ChessBoardService)
  protected readonly auth = inject(AuthService)
  private readonly platformId = inject(PLATFORM_ID);
  private readonly appRef = inject(ApplicationRef);
  private errorDisconnectSub: Subscription | undefined = undefined;

  lobbyState = signal<LobbyResponse | undefined>(undefined);
  chatMessages = signal<ChatMessageOut[]>([]);
  selectedBoardId = 1;

  isEditing = signal(false);
  lobbyName = signal('Lobby');
  private readonly nameChange$ = new Subject<string>();


  availableBoards = signal<AvailableBoard[]>([])
  selectedBoard = signal<AvailableBoard | undefined>(undefined);

  isOwner = computed(() => {
    const currentUserId = this.auth.currentUser()?.id;
    const state = this.lobbyState();
    if (currentUserId == null || state == null) return false;
    return state.ownerId === currentUserId;
  });

  canEditGame = computed(() => {
    const state = this.lobbyState();
    if (state == null) return false;
    return this.isOwner() || state.isOpen;
  });


  teamEmpty = computed<boolean>(() => {
    const teams = this.lobbyState()?.teams;
    return teams?.some(team => team.length == 0) ?? true;
  });

  distinctPlayersInTeams = computed<number>(() => {
    const teams = this.lobbyState()?.teams;
    if (teams == null) return 0;
    return new Set(teams.flat()).size;
  });

  startingTeamTimeSeconds = computed<number>(() => {
    const teamTimeMillis = this.lobbyState()?.teamTimeMillis;
    if (teamTimeMillis == null) return -1;
    if (teamTimeMillis == -1) return -1;
    return Math.floor(teamTimeMillis / 1000);
  });

  ngOnInit() {
    const lobbyId = this.route.snapshot.paramMap.get('id');

    if (isPlatformBrowser(this.platformId) && lobbyId) {
      this.wsService.connect(lobbyId).then();

      this.errorDisconnectSub = this.wsService.onError$.subscribe(() => {
        this.router.navigate(['/chaos-chess']).then(r => r);
      });

      this.wsService.lobbyState$.subscribe(state => {
        this.lobbyState.set(state);
        this.lobbyName.set(state.name);
        this.selectedBoardId = state.boardId;
        this.syncSelectedBoard();
      });

      this.boardService.getAvailableBoards().subscribe(res => {
        this.availableBoards.set(res);
        this.syncSelectedBoard();
      });

      this.wsService.chatMessages$.subscribe(msg => {
        this.chatMessages.update(msgs => [...msgs, msg]);
      });

      this.wsService.gameCreated$.subscribe(res => {
        this.errorDisconnectSub?.unsubscribe()
        this.wsService.disconnect();
        this.router.navigate(['/chaos-chess/game', res.gameId]).then(r => r);
      });

      this.nameChange$.pipe(debounceTime(500), distinctUntilChanged()
      ).subscribe(newName => {
        this.setLobbyName(newName);
      });
    }
  }

  onNameChange(event: Event) {
    const value = (event.target as HTMLInputElement).value;
    this.nameChange$.next(value);
  }


  onStartingTimeChange(teamTimeSeconds: Event) {
    let value = Number((teamTimeSeconds.target as HTMLInputElement).value);
    if (Number.isNaN(value) || value < 0)
      value = -1;

    if (value != -1 && value < 5)
      value = 5;

    const state = this.lobbyState();
    const maxAllowedSeconds = 60 * 60 * 24; // 24h
    const valueMillis = value === -1 ? -1 : Math.min(value * 1000, 1000 * maxAllowedSeconds);
    if (state == null || state.teamTimeMillis === valueMillis) return;
    this.syncLobbyChange({teamTimeMillis: valueMillis});
  }

  changeVisibility() {
    const currentState = this.lobbyState();
    if (!this.isOwner() || !currentState) return;
    this.syncLobbyChange({
      isPrivate: !currentState.isPrivate
    });
  }

  changeLobbyOpenness() {
    const currentState = this.lobbyState();
    if (!this.isOwner() || !currentState) return;
    this.syncLobbyChange({
      isOpen: !currentState.isOpen
    });
  }

  setLobbyName(newLobbyName: string) {
    const currentState = this.lobbyState();
    if (!this.isOwner() || !currentState) return;
    this.syncLobbyChange({
      name: newLobbyName
    });
  }

  onBoardChange(board: AvailableBoard) {
    const state = this.lobbyState();
    if (state == null) return;

    const canModify = this.isOwner() || state.isOpen;
    if (!canModify) return;

    this.selectedBoardId = board.boardId;
    this.selectedBoard.set(board);
    const newTeams = Array.from({length: board.requiredTeams}, () => [] as number[]);
    this.syncLobbyChange({boardId: board.boardId, boardSeed: 0, teams: newTeams});
  }

  onSeedChange(boardSeed: number) {
    const state = this.lobbyState();
    if (state == null) return;

    const canModify = this.isOwner() || state.isOpen;
    if (!canModify || boardSeed === state.boardSeed) return;

    this.syncLobbyChange({boardSeed});
  }

  addPlayerToTeam(teamIndex: number, playerIdVal: string) {
    const state = this.lobbyState();
    if (state == null) return;

    const canModify = this.isOwner() || state.isOpen;
    if (!canModify) return;

    const playerId = Number(playerIdVal);
    if (!playerId) return;

    const updatedTeams = state.teams.map(t => [...t]);
    updatedTeams[teamIndex].push(playerId);
    this.syncLobbyChange({teams: updatedTeams});
  }

  removePlayerFromTeam(teamIndex: number, memberIndex: number) {
    const state = this.lobbyState();
    if (state == null) return;

    const canModify = this.isOwner() || state.isOpen;
    if (!canModify) return;

    const updatedTeams = state.teams.map(t => [...t]);
    updatedTeams[teamIndex].splice(memberIndex, 1);

    this.syncLobbyChange({teams: updatedTeams});
  }

  setNewOwner(newHostId: number) {
    const state = this.lobbyState();
    if (state == null || !this.isOwner() || newHostId == state.ownerId) return;
    this.syncLobbyChange({ownerId: newHostId})
  }

  private syncLobbyChange(overrides: Partial<LobbyChangeRequest>) {
    const state = this.lobbyState();
    if (!state) return;

    const request: LobbyChangeRequest = {
      isPrivate: overrides.isPrivate ?? state.isPrivate,
      boardId: overrides.boardId ?? state.boardId,
      boardSeed: overrides.boardSeed ?? state.boardSeed,
      teams: overrides.teams ?? state.teams,
      ownerId: overrides.ownerId ?? state.ownerId,
      name: overrides.name ?? state.name,
      isOpen: overrides.isOpen ?? state.isOpen,
      teamTimeMillis: overrides.teamTimeMillis ?? state.teamTimeMillis
    };
    this.wsService.sendLobbyChange(request);
  }

  private syncSelectedBoard() {
    const board = this.availableBoards().find(b => b.boardId === Number(this.selectedBoardId));
    this.selectedBoard.set(board);
  }

  handleSendMessage(message: ChatMessageIn) {
    this.wsService.sendChatMessage(message);
  }

  startGame() {
    this.wsService.createGame();
  }

  ngOnDestroy() {
    this.wsService.disconnect();
  }

}

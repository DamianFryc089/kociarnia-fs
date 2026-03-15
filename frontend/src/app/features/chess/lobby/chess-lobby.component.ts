import {Component, computed, inject, OnDestroy, OnInit, PLATFORM_ID, signal} from '@angular/core';
import {ActivatedRoute, Router} from '@angular/router';
import {CommonModule, isPlatformBrowser} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {ChessLobbyWsService} from '../../../core/services/chess/chess-lobby-ws.service';
import {AvailableBoard} from '../../../core/models/chess/chess-lobby.models';
import {AuthService} from '../../../core/services/auth.service';
import {debounceTime, distinctUntilChanged, Subject, Subscription} from 'rxjs';
import {ChatComponent} from '../shared/chat/chat.component';
import {LobbyChangeRequest, LobbyResponse} from '../../../core/models/chess/chess-lobby-ws.models';
import {ChatMessageIn, ChatMessageOut} from '../../../core/models/chess/chess-chat.models';
import {ChessBoardService} from '../../../core/services/chess/chess-board.service';
import {ChessPlayerNameComponent} from '../shared/player-name/chess-player-name.component';

@Component({
  selector: 'mws-chess-lobby',
  standalone: true,
  imports: [CommonModule, FormsModule, ChatComponent, ChessPlayerNameComponent],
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
  private errorDisconnectSub: Subscription | undefined = undefined;

  lobbyState = signal<LobbyResponse | undefined>(undefined);
  chatMessages = signal<ChatMessageOut[]>([]);
  selectedBoardId = 1;

  isEditing = signal(false);
  lobbyName = signal('Lobby');
  private readonly nameChange$ = new Subject<string>();


  availableBoards = signal<AvailableBoard[]>([])

  selectedBoard = computed(() => {
    const state = this.lobbyState();
    if (state == null) return;
    let board = this.availableBoards().find(b => b.boardId === state.boardId);
    return board ?? undefined;
  });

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

  distinctPlayersInTeams = computed<number>(() =>{
    const teams = this.lobbyState()?.teams;
    if (teams == null) return 0;
    return new Set(teams.flat()).size;
  })


  ngOnInit() {
    const lobbyId = this.route.snapshot.paramMap.get('id');

    if (isPlatformBrowser(this.platformId) && lobbyId) {
      this.wsService.connect(lobbyId);

      this.errorDisconnectSub = this.wsService.onError$.subscribe(() => {
        this.router.navigate(['/chaos-chess']).then(r => r);
      });

      this.wsService.lobbyState$.subscribe(state => {
        this.lobbyState.set(state);
        this.lobbyName.set(state.name);
        this.selectedBoardId = state.boardId;
      });

      this.boardService.getAvailableBoards().subscribe(res => {
        this.availableBoards.set(res.boards);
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

  onBoardChange() {
    const state = this.lobbyState();
    if (state == null) return;

    const canModify = this.isOwner() || state.isOpen;
    if (!canModify) return;

    const boardId = Number(this.selectedBoardId);
    const board = this.availableBoards().find(b => b.boardId === boardId);

    if (board) {
      const newTeams = Array.from({length: board.requiredTeams}, () => [] as number[]);
      this.syncLobbyChange({boardId: board.boardId, teams: newTeams});
    }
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
      teams: overrides.teams ?? state.teams,
      ownerId: overrides.ownerId ?? state.ownerId,
      name: overrides.name ?? state.name,
      isOpen: overrides.isOpen ?? state.isOpen
    };
    this.wsService.sendLobbyChange(request);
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

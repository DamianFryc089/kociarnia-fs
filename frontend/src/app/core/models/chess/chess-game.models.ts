export type GameState = 'OVER' | 'RUNNING' | 'STOPPED';
export type TeamState = 'PLAYING' | 'WON' | 'LOST' | "DREW";

export interface Team {
  status: TeamState;
  players: number[];
  teamId: number;
  time: number;
}

export type TurnOrderEntry = {
  playerId: number,
  teamId: number,
  playing: boolean
}

export interface GameInfo {
  gameName: string;
  boardId: number;
  boardSeed: number;
}

export interface GameOutcome {
  teamsLostThisTurn: number[];
  teamsWon: number[];
  teamsDrew: number[];
  gameFinished: boolean;
  timeLeftForTeams: number[];
}

export interface GameStateValue {
  gameState: GameState;
  currentTurn: number;
  turnPointer: number;
  board: string[][];
  teams: Team[];
  turnOrder: TurnOrderEntry[];
}

export interface ActionRequest {
  moveFrom: number[];
  moveTo: number[];
  piecePromotion: string;
}


export type ChangeType = 'MOVE' | 'REMOVE' | 'NEED_PROMOTION' | 'PROMOTION' | 'TEAM_STATUS';

export interface StateChange {
  turn: number;
  type: ChangeType;

  positionFrom: number[];
  positionTo: number[];
  promotionFrom: string;
  promotionTo: string;
  pieceId: number;

  teamId: number;
  teamStatusFrom: TeamState;
  teamStatusTo: TeamState;
}

export type ResultStatus =
  'MOVE_ACCEPTED'
  | 'PROMOTION_ACCEPTED'
  | 'MOVE_REJECTED'
  | 'PROMOTION_REJECTED'
  | 'NEED_PROMOTION';

export interface ActionResult {
  status: ResultStatus;
  teamStateChanged: boolean;
  turnPointer: number;
  performerId: number | null;
  message: string | null;
  changes: StateChange[] | null;
  timeLeftForTeams: number[];
}


export type OfferType = 'DRAW' | 'UNDO' | 'RESIGN';
export type OfferResult = 'NOT_ALLOWED' | 'STARTED' | 'ADDED' | 'DUPLICATE' | 'REJECTED' | 'ACCEPTED';

export interface OfferResponse {
  type: OfferType;
  playerId: number;
  offerResult: OfferResult;
  teamId: number;
}

export interface OfferRequest {
  type: OfferType;
  isRejection: boolean;
  teamId: number;
}

export interface ArchivedGameDataRespond {
  gameId: number;
  gameName: number;
  boardId: number;
  boardSeed: number;
  startedAt: string;
  finishedAt: string;
  teams: Team[];
  turnOrder: TurnOrderEntry[];
}

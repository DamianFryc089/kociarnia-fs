export type GameState = 'OVER' | 'RUNNING' | 'STOPPED';
export type TeamState = 'PLAYING' | 'WON' | 'LOST' | "DREW";

export interface TeamInfo {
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
  teams: TeamInfo[];
  turnOrder: TurnOrderEntry[];
  gameFinished: boolean;
  boardSeed: number;
}

export interface GameOutcome {
  teamsLostThisTurn: number[];
  teamsWon: number[];
  teamsDrew: number[];
  gameFinished: boolean;
}

export interface GameStateValue {
  gameState: GameState;
  currentTurn: number;
  turnPointer: number;
  board: string[][];
}

export interface ActionRequest {
  moveFrom: number[];
  moveTo: number[];
  piecePromotion: string;
}


export type ChangeType = 'MOVE' | 'REMOVE' | 'NEED_PROMOTION' | 'PROMOTION';

export interface StateChange {
  type: ChangeType;
  positionFrom: number[];
  positionTo: number[];
  promotionFrom: string;
  promotionTo: string;
  pieceId: number;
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


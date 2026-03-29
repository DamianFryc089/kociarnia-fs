import {TeamInfo, TurnOrderEntry} from './chess-game-ws.models';

export interface ArchivedGameDataRespond {
  gameId: number;
  gameName: number;
  boardId: number;
  boardSeed: number;
  startedAt: string;
  finishedAt: string;
  teams: TeamInfo[];
  turnOrder: TurnOrderEntry[];
}

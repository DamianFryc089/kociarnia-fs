export interface WsMessage<T = any> {
  type: string;
  payload?: T;
}

export interface LobbyChangeRequest {
  isPrivate: boolean;
  teams: number[][];
  boardId: number;
  boardSeed: number;
  ownerId: number;
  name: string;
  isOpen: boolean;
  teamTimeMillis: number;
}

export interface LobbyResponse {
  lobbyId: number;
  ownerId: number;
  boardId: number;
  boardSeed: number;
  teams: number[][];
  isPrivate: boolean;
  playersInLobby: number[];
  name: string;
  isOpen: boolean;
  teamTimeMillis: number;
}

export interface CreateGameResponse {
  gameId: number;
}

export interface LobbyBrief {
  lobbyId: number;
  ownerId: number;
  isPrivate: boolean;
  size: number;
}

export interface CreateLobbyResponse {
  success: boolean;
  lobbyId: number;
}

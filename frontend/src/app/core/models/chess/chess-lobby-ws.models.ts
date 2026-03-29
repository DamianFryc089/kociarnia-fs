export interface WsMessage<T = any> {
  type: string;
  payload?: T;
}

// LOBBY_CHANGE
export interface LobbyChangeRequest {
  isPrivate: boolean;
  teams: number[][];
  boardId: number;
  boardSeed: number;
  ownerId: number;
  name: string;
  isOpen: boolean;
}

// LOBBY_STATE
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
}

export interface CreateGameResponse {
  gameId: number;
}

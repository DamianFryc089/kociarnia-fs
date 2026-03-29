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

export interface AvailableBoard {
  boardId: number;
  name: string;
  description: string;
  requiredTeams: number;
  width: number;
  height: number;
  supportsSeed: boolean;
  minSeed: number;
  maxSeed: number;
}

export interface BoardsDataResponse {
  boards: AvailableBoard[];
}

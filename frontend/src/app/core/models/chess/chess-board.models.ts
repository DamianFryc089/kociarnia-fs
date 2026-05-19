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

export interface ErrorResponse {
  message: string;
  timestamp: number;
  details: string | String[] | null;
}

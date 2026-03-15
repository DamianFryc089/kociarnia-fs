export type ChatChannel = 'GLOBAL' | 'TEAM' | 'ENEMY';

export interface ChatMessageIn {
  type: ChatChannel;
  message: string;
}

export interface ChatMessageOut {
  from: number;
  type: ChatChannel;
  message: string;
}

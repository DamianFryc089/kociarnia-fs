export interface AuthRequest {
  username: string;
  password: string;
}

export interface AuthResponse {
  accessToken: string;
  id: number;
  username: string;
  role: "ROLE_USER" | "ROLE_ADMIN";
}

export interface User {
  id: number;
  username: string;
  role: string;
}

export interface MeResponse {
  id: number;
  username: string;
  role: string;
}

export interface RegisterRequest extends AuthRequest {
  email: string;
}

export interface RegisterResponse {
  success: boolean;
}

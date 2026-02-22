export interface AuthResponse {
  token: string;
  type?: string;
  userId: number;
  username: string;
  email: string;
  firstName: string;
  lastName: string;
  role: string;
}

export interface LoginRequest {
  username: string;
  password: string;
}
export interface AuthResponse {
  token: string;
  type: string;
  userId: number;
  username: string;
  role: string;
  schoolId?: number;
  schoolName?: string;
}

export interface LoginRequest {
  username: string;
  password: string;
}
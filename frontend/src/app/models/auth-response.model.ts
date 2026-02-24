export interface LoginRequest {
  username: string;
  password: string;
}

export interface AuthResponse {
  token: string;
  type: string;
  userId: number;
  username: string;
  email: string;
  firstName: string;
  lastName: string;
  role: string;
  schoolId?: number;
  schoolName?: string;
}
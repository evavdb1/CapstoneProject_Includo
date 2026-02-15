import { Injectable } from '@angular/core';
import { Router } from '@angular/router';
import { BehaviorSubject, Observable, tap } from 'rxjs';
import { ApiService } from './api';
import { AuthResponse, LoginRequest } from '../models/auth-response.model';
import { User, UserRole } from '../models/user.model';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private currentUserSubject: BehaviorSubject<AuthResponse | null>;
  public currentUser: Observable<AuthResponse | null>;

  constructor(
    private apiService: ApiService,
    private router: Router
  ) {
    const storedUser = localStorage.getItem('currentUser');
    this.currentUserSubject = new BehaviorSubject<AuthResponse | null>(
      storedUser ? JSON.parse(storedUser) : null
    );
    this.currentUser = this.currentUserSubject.asObservable();
  }

  public get currentUserValue(): AuthResponse | null {
    return this.currentUserSubject.value;
  }

  login(username: string, password: string): Observable<AuthResponse> {
    const loginRequest: LoginRequest = { username, password };
    
    return this.apiService.post<AuthResponse>('/auth/login', loginRequest).pipe(
      tap(response => {
        localStorage.setItem('token', response.token);
        localStorage.setItem('currentUser', JSON.stringify(response));
        this.currentUserSubject.next(response);
      })
    );
  }

  logout(): void {
    localStorage.removeItem('token');
    localStorage.removeItem('currentUser');
    this.currentUserSubject.next(null);
    this.router.navigate(['/login']);
  }

  isLoggedIn(): boolean {
    return !!localStorage.getItem('token');
  }

  hasRole(roles: UserRole[]): boolean {
    const currentUser = this.currentUserValue;
    if (!currentUser) return false;
    return roles.includes(currentUser.role as UserRole);
  }

  canModify(): boolean {
    return this.hasRole([
      UserRole.ADMIN,
      UserRole.LEERONDERSTEUNER,
      UserRole.ZORGLEERKRACHT,
      UserRole.LEERKRACHT
    ]);
  }

  isAdmin(): boolean {
    return this.hasRole([UserRole.ADMIN]);
  }
}
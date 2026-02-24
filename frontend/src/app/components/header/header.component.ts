import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterModule } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-header',
  templateUrl: './header.component.html',
  styleUrls: ['./header.component.css'],
  standalone: true,
  imports: [CommonModule, RouterModule]
})
export class HeaderComponent {
  constructor(
    public authService: AuthService,
    private router: Router
  ) { }

  logout(): void {
    this.authService.logout();
  }

  isDashboard(): boolean {
    return this.router.url === '/dashboard';
  }
  
  goHome(): void {
    this.router.navigate(['/dashboard']);
  }

  get currentUser() {
    return this.authService.currentUserValue;
  }
}
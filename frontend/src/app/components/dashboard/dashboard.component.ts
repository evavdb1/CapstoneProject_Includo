import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { HeaderComponent } from '../header/header.component';
import { UserRole } from '../../models/user.model';
import { FooterComponent } from '../footer/footer.component';

interface NavCard {
  title: string;
  description: string;
  route: string;
  icon: string;
  roles: UserRole[];
}

@Component({
  selector: 'app-dashboard',
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.css'],
  standalone: true,
  imports: [CommonModule, HeaderComponent, FooterComponent]
})
export class DashboardComponent implements OnInit {
  navCards: NavCard[] = [
    {
      title: 'Scholen',
      description: 'Scholen beheren',
      route: '/schools',
      icon: '🏫',
      roles: [UserRole.ADMIN]
    },
    {
      title: 'Gebruikers',
      description: 'Gebruikers beheren',
      route: '/users',
      icon: '👥',
      roles: [UserRole.ADMIN]
    },
    {
      title: 'Doelen',
      description: 'Doelen bladeren en toewijzen',
      route: '/goals',
      icon: '🎯',
      roles: [UserRole.ADMIN, UserRole.LEERONDERSTEUNER, UserRole.ZORGLEERKRACHT, UserRole.LEERKRACHT, UserRole.DIRECTEUR, UserRole.CLB, UserRole.SCHOOL]
    },
    {
      title: 'Doelen Importeren',
      description: 'Overheidsdoelen importeren',
      route: '/goals/import',
      icon: '📋',
      roles: [UserRole.ADMIN]
    },
    {
      title: 'Kinderen',
      description: 'Kinderen inschrijven en beheren',
      route: '/children',
      icon: '👶',
      roles: [UserRole.ADMIN, UserRole.LEERONDERSTEUNER, UserRole.ZORGLEERKRACHT, UserRole.LEERKRACHT]
    },
    {
      title: 'Zoeken',
      description: 'Kinderen zoeken',
      route: '/children/search',
      icon: '🔍',
      roles: [UserRole.ADMIN, UserRole.LEERONDERSTEUNER, UserRole.ZORGLEERKRACHT, UserRole.LEERKRACHT, UserRole.DIRECTEUR, UserRole.CLB, UserRole.SCHOOL]
    },
    {
      title: 'Rapporten',
      description: 'Rapporten genereren',
      route: '/reports',
      icon: '📊',
      roles: [UserRole.ADMIN, UserRole.LEERONDERSTEUNER, UserRole.ZORGLEERKRACHT, UserRole.LEERKRACHT, UserRole.DIRECTEUR, UserRole.CLB, UserRole.SCHOOL]
    },
    {
      title: 'Audit Logs',
      description: 'Audit logs bekijken',
      route: '/audit',
      icon: '📝',
      roles: [UserRole.ADMIN]
    },
    {
      title: 'Contact',
      description: 'Contactgegevens beheerder',
      route: '/contact',
      icon: '📞',
      roles: [UserRole.LEERONDERSTEUNER, UserRole.ZORGLEERKRACHT, UserRole.LEERKRACHT, UserRole.DIRECTEUR, UserRole.CLB, UserRole.SCHOOL]
    }
  ];

  visibleCards: NavCard[] = [];

  constructor(
    public authService: AuthService,
    private router: Router
  ) {}

  ngOnInit(): void {
    const currentUser = this.authService.currentUserValue;
    if (!currentUser) {
      this.router.navigate(['/login']);
      return;
    }

    this.visibleCards = this.navCards.filter(card => 
      card.roles.includes(currentUser.role as UserRole)
    );
  }

  navigateTo(route: string): void {
    this.router.navigate([route]);
  }
}
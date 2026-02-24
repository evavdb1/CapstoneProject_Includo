import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { HeaderComponent } from '../header/header.component';
import { FooterComponent } from '../footer/footer.component';
import { UserRole } from '../../models/user.model';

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
      icon: '𖠿',
      roles: [UserRole.ADMIN]
    },
    {
      title: 'Gebruikers',
      description: 'Gebruikers beheren',
      route: '/users',
      icon: '𐀪𐀪',
      roles: [UserRole.ADMIN]
    },
    {
      title: 'Doelen',
      description: 'Leer- en ontwikkelingsdoelen',
      route: '/goals/import',
      icon: '𖣠',
      roles: [UserRole.ADMIN]
    },
    {
      title: 'Leerlingen',
      description: 'Inschrijven en beheren',
      route: '/children',
      icon: '𐦂𖨆𐀪𖠋',
      roles: [UserRole.ADMIN, UserRole.LEERONDERSTEUNER, UserRole.ZORGLEERKRACHT, UserRole.LEERKRACHT]
    },
    {
      title: 'Zoeken',
      description: 'Leerlingen opzoeken',
      route: '/children/search',
      icon: '☦',
      roles: [UserRole.ADMIN, UserRole.LEERONDERSTEUNER, UserRole.ZORGLEERKRACHT, UserRole.LEERKRACHT, UserRole.DIRECTEUR, UserRole.CLB, UserRole.SCHOOL]
    },
    {
      title: 'Samenvatting',
      description: 'Verslagen en Rapporten genereren',
      route: '/reports',
      icon: '🖊',
      roles: [UserRole.ADMIN, UserRole.LEERONDERSTEUNER, UserRole.ZORGLEERKRACHT, UserRole.LEERKRACHT, UserRole.DIRECTEUR, UserRole.CLB, UserRole.SCHOOL]
    },
    {
      title: 'Audit',
      description: 'Logs bekijken',
      route: '/audit',
      icon: '🗐',
      roles: [UserRole.ADMIN]
    },
    {
      title: 'Contact',
      description: 'Contacteer de beheerder',
      route: '/contact',
      icon: '📎',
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

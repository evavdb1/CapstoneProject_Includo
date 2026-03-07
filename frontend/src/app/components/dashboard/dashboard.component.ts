import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';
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
  imports: [CommonModule]
})
export class DashboardComponent implements OnInit {
  navCards: NavCard[] = [
    {
      title: 'Doelen Importeren',
      description: 'bij eerste ingebruikname software',
      route: '/goals/import',
      icon: '⇄',
      roles: [UserRole.ADMIN]
    },
     {
      title: 'Schooljaar Update',
      description: 'school- of leerjaar updaten',
      route: '/batch-update',
      icon: '⟳',
      roles: [UserRole.ADMIN]
    },
    {
      title: 'Scholen',
      description: 'beheer',
      route: '/schools',
      icon: '⊕',
      roles: [UserRole.ADMIN]
    },
    {
      title: 'Gebruikers',
      description: 'beheer',
      route: '/users',
      icon: '⊛',
      roles: [UserRole.ADMIN]
    },
    {
      title: 'Audit',
      description: 'logs bekijken',
      route: '/audit',
      icon: '≡',
      roles: [UserRole.ADMIN]
    },
    {
      title: 'Leerlingen',
      description: 'inschrijven en beheren dossier',
      route: '/children',
      icon: '⌘',
      roles: [UserRole.ADMIN, UserRole.LEERONDERSTEUNER, UserRole.ZORGLEERKRACHT, UserRole.LEERKRACHT, UserRole.DIRECTEUR, UserRole.CLB, UserRole.SCHOOL]
    },
    {
      title: 'Doelen',
      description: 'catalogus ter inzage',
      route: '/goals',
      icon: '◎',
      roles: [UserRole.ADMIN, UserRole.LEERONDERSTEUNER, UserRole.ZORGLEERKRACHT, UserRole.LEERKRACHT, UserRole.DIRECTEUR, UserRole.CLB, UserRole.SCHOOL]
    },
    {
      title: 'Contact',
      description: 'contactgegevens beheerder en paswoord wijzigen',
      route: '/contact',
      icon: '⤓',
      roles: [UserRole.ADMIN, UserRole.LEERONDERSTEUNER, UserRole.ZORGLEERKRACHT, UserRole.LEERKRACHT, UserRole.DIRECTEUR, UserRole.CLB, UserRole.SCHOOL]
    }
  ];

  visibleCards: NavCard[] = [];

  constructor(
    public authService: AuthService,
    private router: Router
  ) { }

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

  get currentUser() {
    return this.authService.currentUserValue;
  }
}
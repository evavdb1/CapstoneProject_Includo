import { Routes } from '@angular/router';
import { LoginComponent } from './components/login/login.component';
import { DashboardComponent } from './components/dashboard/dashboard.component';
import { ContactComponent } from './components/contact/contact.component';
import { authGuard } from './guards/auth-guard';

export const routes: Routes = [
  { path: '', redirectTo: '/dashboard', pathMatch: 'full' },
  { path: 'login', component: LoginComponent },
  { path: 'dashboard', component: DashboardComponent, canActivate: [authGuard] },
  { path: 'contact', component: ContactComponent, canActivate: [authGuard] },

  // Placeholder routes for navigation cards - implement these components later
  { path: 'schools', redirectTo: '/dashboard' }, // TODO: implement SchoolsComponent
  { path: 'users', redirectTo: '/dashboard' }, // TODO: implement UsersComponent
  { path: 'goals/import', redirectTo: '/dashboard' }, // TODO: implement GoalsImportComponent
  { path: 'children', redirectTo: '/dashboard' }, // TODO: implement ChildrenComponent
  { path: 'children/search', redirectTo: '/dashboard' }, // TODO: implement ChildSearchComponent
  { path: 'reports', redirectTo: '/dashboard' }, // TODO: implement ReportsComponent
  { path: 'audit', redirectTo: '/dashboard' }, // TODO: implement AuditComponent

  { path: '**', redirectTo: '/dashboard' }
];

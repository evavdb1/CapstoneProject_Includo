import { Routes } from '@angular/router';
import { LoginComponent } from './components/login/login.component';
import { DashboardComponent } from './components/dashboard/dashboard.component';
import { ContactComponent } from './components/contact/contact.component';
import { ChildrenListComponent } from './components/children/children-list.component';
import { ChildFormComponent } from './components/children/child-form.component';
import { ChildDetailComponent } from './components/children/child-detail.component';
import { ChildGoalsComponent } from './components/children/child-goal.component';
import { ChildEvaluationsComponent } from './components/children/child-evaluations.component';
import { authGuard } from './guards/auth-guard';

export const routes: Routes = [
  { path: '', redirectTo: '/dashboard', pathMatch: 'full' },
  { path: 'login', component: LoginComponent },
  { path: 'dashboard', component: DashboardComponent, canActivate: [authGuard] },
  { path: 'contact', component: ContactComponent, canActivate: [authGuard] },
  
  // children
  { path: 'children', component: ChildrenListComponent, canActivate: [authGuard] },
  { path: 'children/new', component: ChildFormComponent, canActivate: [authGuard] },
  { path: 'children/:id', component: ChildDetailComponent, canActivate: [authGuard] },
  { path: 'children/:id/edit', component: ChildFormComponent, canActivate: [authGuard] },
  { path: 'children/:id/goals', component: ChildGoalsComponent, canActivate: [authGuard] },
  { path: 'children/:id/evaluations', component: ChildEvaluationsComponent, canActivate: [authGuard] },
  
  // Placeholder routes for other navigation cards
  { path: 'schools', redirectTo: '/dashboard' }, // TODO: implement SchoolsComponent
  { path: 'users', redirectTo: '/dashboard' }, // TODO: implement UsersComponent
  { path: 'goals', redirectTo: '/dashboard' }, // TODO: implement GoalsComponent
  { path: 'goals/import', redirectTo: '/dashboard' }, // TODO: implement GoalsImportComponent
  { path: 'goals/assign/:childId', redirectTo: '/dashboard' }, // TODO: implement GoalAssignComponent
  { path: 'reports', redirectTo: '/dashboard' }, // TODO: implement ReportsComponent
  { path: 'audit', redirectTo: '/dashboard' }, // TODO: implement AuditComponent
  
  { path: '**', redirectTo: '/dashboard' }
];
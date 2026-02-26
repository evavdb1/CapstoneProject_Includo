import { Routes } from '@angular/router';
import { LoginComponent } from './components/login/login.component';
import { DashboardComponent } from './components/dashboard/dashboard.component';
import { ContactComponent } from './components/contact/contact.component';
import { ChildrenListComponent } from './components/children/children-list.component';
import { ChildReportsComponent } from './components/children/child-reports.component';
import { ChildFormComponent } from './components/children/child-form.component';
import { ChildDetailComponent } from './components/children/child-detail.component';
import { ChildGoalsComponent } from './components/children/child-goal.component';
import { ChildOverviewComponent } from './components/children/child-overview.component';
import { ChildEvaluationsComponent } from './components/children/child-evaluations.component';
import { authGuard } from './guards/auth-guard';

export const routes: Routes = [
  { path: '', redirectTo: '/dashboard', pathMatch: 'full' },
  { path: 'login', component: LoginComponent },
  { path: 'dashboard', component: DashboardComponent, canActivate: [authGuard] },
  { path: 'contact', component: ContactComponent, canActivate: [authGuard] },
  
  { path: 'children', component: ChildrenListComponent, canActivate: [authGuard] }, 
  { path: 'children/new', component: ChildFormComponent, canActivate: [authGuard] }, 
  
  // CHILD DETAIL AS PARENT ROUTE 
  { path: 'children/:id', 
    component: ChildDetailComponent, 
    canActivate: [authGuard], 
    children: [ 
      { path: '', redirectTo: 'overview', pathMatch: 'full' }, 
      { path: 'overview', component: ChildOverviewComponent }, 
      { path: 'goals', component: ChildGoalsComponent }, 
      { path: 'evaluations', component: ChildEvaluationsComponent }, 
      { path: 'reports', component: ChildReportsComponent }, 
      { path: 'edit', component: ChildFormComponent }, 
    ] 
  },
/*
  // Placeholder routes for maybe other navigation cards
  { path: 'schools', redirectTo: '/dashboard' }, // TODO: implement SchoolsComponent
  { path: 'users', redirectTo: '/dashboard' }, // TODO: implement UsersComponent
  { path: 'goals', redirectTo: '/dashboard' }, // TODO: implement GoalsComponent
  { path: 'goals/import', redirectTo: '/dashboard' }, // TODO: implement GoalsImportComponent
  { path: 'goals/assign/:childId', redirectTo: '/dashboard' }, // TODO: implement GoalAssignComponent
  { path: 'reports', redirectTo: '/dashboard' }, // TODO: implement ReportsComponent
  { path: 'audit', redirectTo: '/dashboard' }, // TODO: implement AuditComponent
*/  
  { path: '**', redirectTo: '/dashboard' }
];
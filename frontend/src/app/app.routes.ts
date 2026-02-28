import { Routes } from '@angular/router';
import { authGuard } from './guards/auth-guard';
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
import { BatchUpdateComponent} from './components/batch/batch-update.component';
import { GoalsImportComponent } from './components/goals-import/goals-import.component';
import { GoalsCatalogComponent} from './components/goals-catalog/goals-catalog.component';
import { AuditComponent } from './components/audit/audit.component';
import { SchoolsComponent } from './components/schools/schools.component';
import { UsersComponent } from './components/users/users.component';


export const routes: Routes = [
  { path: '', redirectTo: '/dashboard', pathMatch: 'full' },
  { path: 'login', component: LoginComponent },
  { path: 'dashboard', component: DashboardComponent, canActivate: [authGuard] },
  { path: 'goals/import', component: GoalsImportComponent, canActivate: [authGuard] },
  { path: 'users', component: UsersComponent, canActivate: [authGuard] },
  { path: 'schools', component: SchoolsComponent, canActivate: [authGuard] },
  { path: 'audit', component: AuditComponent, canActivate: [authGuard] },
  { path: 'children', component: ChildrenListComponent, canActivate: [authGuard] }, 
  { path: 'children/new', component: ChildFormComponent, canActivate: [authGuard] }, 
  { path: 'goals', component: GoalsCatalogComponent, canActivate: [authGuard] },  { path: 'batch-update', component: BatchUpdateComponent, canActivate: [authGuard] },
  { path: 'contact', component: ContactComponent, canActivate: [authGuard] },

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

  { path: '**', redirectTo: '/dashboard' }
];
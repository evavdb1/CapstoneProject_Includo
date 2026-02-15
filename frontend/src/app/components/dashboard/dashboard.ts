import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../services/auth';
import { ApiService } from '../../services/api';
import { Child, ChildRequest } from '../../models/child.model';
import { Goal, ChildGoal, Evaluation, GoalStatus } from '../../models/goal.model';
import { School } from '../../models/user.model';

@Component({
  selector: 'app-dashboard',
  templateUrl: './dashboard.html',
  styleUrls: ['./dashboard.css'],
  standalone: true,
  imports: [CommonModule, FormsModule]
})
export class DashboardComponent implements OnInit {
  currentUser: any;
  activeView: 'children' | 'goals' | 'import' = 'children';
  
  // Children
  children: Child[] = [];
  selectedChild: Child | null = null;
  childGoals: ChildGoal[] = [];
  showChildForm = false;
  childForm: ChildRequest = this.getEmptyChildForm();
  editingChild: Child | null = null;
  
  // Goals
  goals: Goal[] = [];
  selectedGoal: Goal | null = null;
  goalSearchTerm = '';
  selectedDomain = '';
  domains: string[] = [];
  showGoalAssign = false;
  
  // Evaluations
  evaluations: Evaluation[] = [];
  showEvaluationForm = false;
  evaluationForm = {
    progressLevel: 3,
    evaluationType: 'Informeel',
    comments: ''
  };
  selectedChildGoal: ChildGoal | null = null;
  
  // Schools (for dropdowns)
  schools: School[] = [];
  
  // Import
  importFile: File | null = null;
  importResult: any = null;
  
  // Loading states
  loading = false;
  error = '';

  constructor(
    public authService: AuthService,
    private apiService: ApiService
  ) {
    this.currentUser = this.authService.currentUserValue;
  }

  ngOnInit(): void {
    this.loadChildren();
    this.loadSchools();
    this.loadGoals();
    this.loadDomains();
  }

  // Navigation
  switchView(view: 'children' | 'goals' | 'import'): void {
    this.activeView = view;
    this.error = '';
  }

  logout(): void {
    this.authService.logout();
  }

  // ========== CHILDREN ==========

  loadChildren(): void {
    this.loading = true;
    this.apiService.get<Child[]>('/children').subscribe({
      next: (data) => {
        this.children = data;
        this.loading = false;
      },
      error: (err) => {
        this.error = 'Fout bij laden kinderen';
        this.loading = false;
      }
    });
  }

  selectChild(child: Child): void {
    this.selectedChild = child;
    this.loadChildGoals(child.id);
  }

  loadChildGoals(childId: number): void {
    this.apiService.get<ChildGoal[]>(`/children/${childId}/goals/with-evaluations`).subscribe({
      next: (data) => {
        this.childGoals = data;
      },
      error: (err) => {
        this.error = 'Fout bij laden doelen';
      }
    });
  }

  showAddChildForm(): void {
    this.showChildForm = true;
    this.editingChild = null;
    this.childForm = this.getEmptyChildForm();
  }

  showEditChildForm(child: Child): void {
    this.showChildForm = true;
    this.editingChild = child;
    this.childForm = {
      firstName: child.firstName,
      lastName: child.lastName,
      dateOfBirth: child.dateOfBirth,
      schoolId: child.school.id,
      currentGrade: child.currentGrade,
      schoolYear: child.schoolYear,
      notes: child.notes,
      emergencyContact: child.emergencyContact,
      emergencyPhone: child.emergencyPhone
    };
  }

  cancelChildForm(): void {
    this.showChildForm = false;
    this.editingChild = null;
    this.childForm = this.getEmptyChildForm();
  }

  saveChild(): void {
    if (this.editingChild) {
      this.apiService.put<Child>(`/children/${this.editingChild.id}`, this.childForm).subscribe({
        next: () => {
          this.loadChildren();
          this.cancelChildForm();
        },
        error: (err) => {
          this.error = 'Fout bij bijwerken kind';
        }
      });
    } else {
      this.apiService.post<Child>('/children', this.childForm).subscribe({
        next: () => {
          this.loadChildren();
          this.cancelChildForm();
        },
        error: (err) => {
          this.error = 'Fout bij toevoegen kind';
        }
      });
    }
  }

  deleteChild(child: Child): void {
    if (confirm(`${child.firstName} ${child.lastName} deactiveren?`)) {
      this.apiService.delete(`/children/${child.id}`).subscribe({
        next: () => {
          this.loadChildren();
          this.selectedChild = null;
        },
        error: (err) => {
          this.error = 'Fout bij verwijderen kind';
        }
      });
    }
  }

  getEmptyChildForm(): ChildRequest {
    return {
      firstName: '',
      lastName: '',
      dateOfBirth: '',
      schoolId: this.currentUser?.schoolId || 0,
      currentGrade: '',
      schoolYear: '',
      notes: '',
      emergencyContact: '',
      emergencyPhone: ''
    };
  }

  // ========== GOALS ==========

  loadGoals(): void {
    this.apiService.get<Goal[]>('/goals').subscribe({
      next: (data) => {
        this.goals = data;
      },
      error: (err) => {
        this.error = 'Fout bij laden doelen';
      }
    });
  }

  loadDomains(): void {
    this.apiService.get<string[]>('/goals/domains').subscribe({
      next: (data) => {
        this.domains = data;
      }
    });
  }

  get filteredGoals(): Goal[] {
    return this.goals.filter(g => {
      const matchesSearch = !this.goalSearchTerm || 
        g.doel.toLowerCase().includes(this.goalSearchTerm.toLowerCase());
      const matchesDomain = !this.selectedDomain || g.domein === this.selectedDomain;
      return matchesSearch && matchesDomain;
    });
  }

  selectGoal(goal: Goal): void {
    this.selectedGoal = goal;
  }

  assignGoalToChild(goal: Goal): void {
    if (!this.selectedChild) {
      alert('Selecteer eerst een kind');
      return;
    }

    const request = {
      goalId: goal.doelId,
      priorityLevel: 2,
      notes: ''
    };

    this.apiService.post(`/children/${this.selectedChild.id}/goals`, request).subscribe({
      next: () => {
        alert('Doel toegewezen');
        this.loadChildGoals(this.selectedChild!.id);
      },
      error: (err) => {
        this.error = 'Fout bij toewijzen doel';
      }
    });
  }

  // ========== EVALUATIONS ==========

  showAddEvaluation(childGoal: ChildGoal): void {
    this.selectedChildGoal = childGoal;
    this.showEvaluationForm = true;
    this.evaluationForm = {
      progressLevel: 3,
      evaluationType: 'Informeel',
      comments: ''
    };
  }

  cancelEvaluationForm(): void {
    this.showEvaluationForm = false;
    this.selectedChildGoal = null;
  }

  saveEvaluation(): void {
    if (!this.selectedChildGoal) return;

    this.apiService.post(`/child-goals/${this.selectedChildGoal.id}/evaluations`, this.evaluationForm).subscribe({
      next: () => {
        this.loadChildGoals(this.selectedChild!.id);
        this.cancelEvaluationForm();
      },
      error: (err) => {
        this.error = 'Fout bij toevoegen evaluatie';
      }
    });
  }

  updateGoalStatus(childGoal: ChildGoal, status: GoalStatus): void {
    this.apiService.patch(`/child-goals/${childGoal.id}/status`, { status }).subscribe({
      next: () => {
        this.loadChildGoals(this.selectedChild!.id);
      },
      error: (err) => {
        this.error = 'Fout bij bijwerken status';
      }
    });
  }

  // ========== SCHOOLS ==========

  loadSchools(): void {
    this.apiService.get<School[]>('/schools').subscribe({
      next: (data) => {
        this.schools = data;
      }
    });
  }

  // ========== IMPORT ==========

  onFileSelected(event: any): void {
    this.importFile = event.target.files[0];
  }

  importGoals(): void {
    if (!this.importFile) {
      alert('Selecteer een bestand');
      return;
    }

    this.loading = true;
    this.apiService.uploadFile('/goals/import', this.importFile).subscribe({
      next: (result) => {
        this.importResult = result;
        this.loading = false;
        this.loadGoals();
      },
      error: (err) => {
        this.error = 'Fout bij importeren';
        this.loading = false;
      }
    });
  }

  // ========== HELPERS ==========

  getStatusLabel(status: string): string {
    const labels: any = {
      'NOT_STARTED': 'Niet gestart',
      'IN_PROGRESS': 'Bezig',
      'ACHIEVED': 'Behaald',
      'DISCONTINUED': 'Stopgezet'
    };
    return labels[status] || status;
  }

  getStatusClass(status: string): string {
    return `status-${status.toLowerCase().replace('_', '-')}`;
  }

  canModify(): boolean {
    return this.authService.canModify();
  }

  isAdmin(): boolean {
    return this.authService.isAdmin();
  }
}
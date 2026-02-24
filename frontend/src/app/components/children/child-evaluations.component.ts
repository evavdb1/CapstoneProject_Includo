import { Component, Input, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { ApiService } from '../../services/api.service';
import { AuthService } from '../../services/auth.service';
import { Child } from '../../models/child.model';

interface Evaluation {
  id: number;
  comment: string;
  evaluationDate: string;
  progressLevel?: number;
  evaluationType?: string;
  evaluatedBy: {
    id: number;
    username: string;
    fullName: string;
  };
}

interface GoalWithEvaluations {
  childGoalId: number;
  goal: {
    doelId: string;
    doel: string;
    domein: string;
  };
  status: string;
  statusDisplayName: string;
  evaluations: Evaluation[];
}

@Component({
  selector: 'app-child-evaluations',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './child-evaluations.component.html',
  styleUrls: ['./child-evaluations.component.css']
})
export class ChildEvaluationsComponent implements OnInit {

  @Input() child!: Child;

  goalsWithEvaluations: GoalWithEvaluations[] = [];
  loading = true;
  error = '';

  // Add evaluation form
  showAddForm = false;
  selectedGoalId: number | null = null;

  newEvaluation = {
    comment: '',
    evaluationDate: new Date().toISOString().split('T')[0],
    progressLevel: undefined as number | undefined,
    evaluationType: ''
  };

  evaluationTypes = [
    'Formele evaluatie',
    'Informele evaluatie',
    'Test',
    'Observatie'
  ];

  constructor(
    private api: ApiService,
    private auth: AuthService,
    private router: Router
  ) {}

  ngOnInit(): void {
    if (this.child) {
      this.loadEvaluations();
    }
  }

  loadEvaluations(): void {
    this.loading = true;

    this.api.get<any[]>(`/children/${this.child.id}/goals/with-evaluations`).subscribe({
      next: (goals) => {
        this.goalsWithEvaluations = goals.map(g => ({
          childGoalId: g.id,
          goal: g.goal,
          status: g.status,
          statusDisplayName: g.statusDisplayName,
          evaluations: []
        }));

        this.loadEvaluationsForGoals();
        this.loading = false;
      },
      error: () => {
        this.error = 'Fout bij het laden van evaluaties';
        this.loading = false;
      }
    });
  }

  loadEvaluationsForGoals(): void {
    this.goalsWithEvaluations.forEach(goalData => {
      this.api.get<Evaluation[]>(`/child-goals/${goalData.childGoalId}/evaluations`).subscribe({
        next: (evaluations) => {
          goalData.evaluations = evaluations.sort(
            (a, b) => new Date(b.evaluationDate).getTime() - new Date(a.evaluationDate).getTime()
          );
        }
      });
    });
  }

  openAddForm(goalId: number): void {
    this.selectedGoalId = goalId;
    this.showAddForm = true;
    this.resetForm();
  }

  closeAddForm(): void {
    this.showAddForm = false;
    this.selectedGoalId = null;
    this.resetForm();
  }

  resetForm(): void {
    this.newEvaluation = {
      comment: '',
      evaluationDate: new Date().toISOString().split('T')[0],
      progressLevel: undefined,
      evaluationType: ''
    };
  }

  submitEvaluation(): void {
    if (!this.selectedGoalId || !this.newEvaluation.comment) {
      this.error = 'Opmerking is verplicht';
      return;
    }

    this.api.post(`/child-goals/${this.selectedGoalId}/evaluations`, this.newEvaluation).subscribe({
      next: () => {
        this.closeAddForm();
        this.loadEvaluations();
      },
      error: () => {
        this.error = 'Fout bij het toevoegen van evaluatie';
      }
    });
  }

  deleteEvaluation(evaluation: Evaluation): void {
    if (!confirm('Weet je zeker dat je deze evaluatie wilt verwijderen?')) return;

    this.api.delete(`/evaluations/${evaluation.id}`).subscribe({
      next: () => this.loadEvaluations(),
      error: () => this.error = 'Fout bij het verwijderen van evaluatie'
    });
  }

  canModify(): boolean {
    return this.auth.canModify();
  }

  canDeleteEvaluation(evaluation: Evaluation): boolean {
    const user = this.auth.currentUserValue;
    if (!user) return false;

    return user.userId === evaluation.evaluatedBy.id || this.auth.isAdmin();
  }

  getProgressLabel(level?: number): string {
    if (!level) return '-';
    const labels = ['Zeer zwak', 'Zwak', 'Voldoende', 'Goed', 'Uitstekend'];
    return labels[level - 1] || String(level);
  }

  getStatusClass(status: string): string {
    const map: any = {
      NOT_STARTED: 'not-started',
      IN_PROGRESS: 'in-progress',
      ACHIEVED: 'achieved',
      DISCONTINUED: 'discontinued'
    };
    return map[status] || '';
  }
}

import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, ActivatedRoute } from '@angular/router';
import { ApiService } from '../../services/api.service';
import { AuthService } from '../../services/auth.service';
import { Child } from '../../models/child.model';
import { ChildStateService } from '../../services/child-state.service';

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

  child!: Child;
  goalsWithEvaluations: GoalWithEvaluations[] = [];
  loading = true;
  error = '';
  showAddForm = false;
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
  expandedGoals = new Set<number>();
  activeFormGoalId: number | null = null;

  constructor(
    private api: ApiService,
    private auth: AuthService,
    private router: Router,
    private childState: ChildStateService,
    private cdr: ChangeDetectorRef,
    private activatedRoute: ActivatedRoute
  ) { }

  ngOnInit(): void {
    this.childState.child$.subscribe(child => {
      if (child) {
        this.child = child;
        this.loadEvaluations();
      }
    });
  }

  loadEvaluations(): void {
    this.loading = true;

    this.api.get<any[]>(`/children/${this.child.id}/goals`).subscribe({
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
        this.cdr.detectChanges();

        const goalId = this.activatedRoute.snapshot.queryParamMap.get('goalId');
        if (goalId) this.expandedGoals.add(Number(goalId));
      },

      error: () => {
        this.error = 'Fout bij het laden van evaluaties';
        this.loading = false;
        this.cdr.detectChanges();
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
          this.cdr.detectChanges();
        }
      });
    });
  }

  openAddForm(childGoalId: number): void {
    this.activeFormGoalId = childGoalId;
    this.newEvaluation = {
      comment: '',
      evaluationDate: new Date().toISOString().split('T')[0],
      progressLevel: undefined,
      evaluationType: ''
    };
  }

  closeAddForm(): void {
    this.activeFormGoalId = null;
  }

  resetForm(): void {
    this.newEvaluation = {
      comment: '',
      evaluationDate: new Date().toISOString().split('T')[0],
      progressLevel: undefined as number | undefined,
      evaluationType: ''
    };
  }

  submitEvaluation(): void {
    if (!this.activeFormGoalId || !this.newEvaluation.comment) {
      this.error = 'Opmerking is verplicht';
      return;
    }

    this.error = '';

    const levelMap: { [key: string]: number } = {
      'Inoefenen': 1,
      'Beheerst': 2,
      'Nagestreefd': 3
    };

    this.api.post(`/child-goals/${this.activeFormGoalId}/evaluations`, {
      ...this.newEvaluation,
      progressLevel: this.newEvaluation.progressLevel
        ? levelMap[this.newEvaluation.progressLevel]
        : null
    }).subscribe({
      next: () => {
        this.closeAddForm();
        this.loadEvaluations();
      },
      error: () => {
        this.error = 'Fout bij het toevoegen van evaluatie';
        this.cdr.detectChanges();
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
    const labels: { [key: number]: string } = {
      1: 'Inoefenen',
      2: 'Beheerst',
      3: 'Nagestreefd'
    };
    return level ? (labels[level] || String(level)) : '-';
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

  toggleGoal(id: number): void {
    this.expandedGoals.has(id) ? this.expandedGoals.delete(id) : this.expandedGoals.add(id);
  }

  isExpanded(id: number): boolean {
    return this.expandedGoals.has(id);
  }
}

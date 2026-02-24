import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { HeaderComponent } from '../header/header.component';
import { FooterComponent } from '../footer/footer.component';
import { ApiService } from '../../services/api.service';
import { AuthService } from '../../services/auth.service';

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
  templateUrl: './child-evaluations.component.html',
  styleUrls: ['./child-evaluations.component.css'],
  standalone: true,
  imports: [CommonModule, FormsModule, HeaderComponent, FooterComponent]
})
export class ChildEvaluationsComponent implements OnInit {
  childId: number | null = null;
  childName = '';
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
    private apiService: ApiService,
    private authService: AuthService,
    private route: ActivatedRoute,
    private router: Router
  ) {}

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.childId = parseInt(id, 10);
      this.loadChildInfo();
      this.loadEvaluations();
    }
  }

  loadChildInfo(): void {
    if (!this.childId) return;
    
    this.apiService.get<any>(`/children/${this.childId}`).subscribe({
      next: (child) => {
        this.childName = `${child.firstName} ${child.lastName}`;
      },
      error: (err) => console.error('Load child info error:', err)
    });
  }

  loadEvaluations(): void {
    if (!this.childId) return;
    
    this.loading = true;
    this.apiService.get<any[]>(`/children/${this.childId}/goals/with-evaluations`).subscribe({
      next: (goals) => {
        // Transform data to group evaluations by goal
        this.goalsWithEvaluations = goals.map(g => ({
          childGoalId: g.id,
          goal: g.goal,
          status: g.status,
          statusDisplayName: g.statusDisplayName,
          evaluations: [] // Will be loaded per goal
        }));
        
        // Load evaluations for each goal
        this.loadEvaluationsForGoals();
        this.loading = false;
      },
      error: (err) => {
        this.error = 'Fout bij het laden van evaluaties';
        this.loading = false;
        console.error('Load evaluations error:', err);
      }
    });
  }

  loadEvaluationsForGoals(): void {
    this.goalsWithEvaluations.forEach(goalData => {
      this.apiService.get<Evaluation[]>(`/child-goals/${goalData.childGoalId}/evaluations`).subscribe({
        next: (evaluations) => {
          goalData.evaluations = evaluations.sort((a, b) => 
            new Date(b.evaluationDate).getTime() - new Date(a.evaluationDate).getTime()
          );
        },
        error: (err) => console.error(`Load evaluations for goal ${goalData.childGoalId} error:`, err)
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
    
    this.apiService.post(`/child-goals/${this.selectedGoalId}/evaluations`, this.newEvaluation).subscribe({
      next: () => {
        this.closeAddForm();
        this.loadEvaluations();
      },
      error: (err) => {
        this.error = 'Fout bij het toevoegen van evaluatie';
        console.error('Add evaluation error:', err);
      }
    });
  }

  deleteEvaluation(evaluation: Evaluation): void {
    if (!confirm('Weet je zeker dat je deze evaluatie wilt verwijderen?')) {
      return;
    }
    
    this.apiService.delete(`/evaluations/${evaluation.id}`).subscribe({
      next: () => {
        this.loadEvaluations();
      },
      error: (err) => {
        this.error = 'Fout bij het verwijderen van evaluatie';
        console.error('Delete evaluation error:', err);
      }
    });
  }

  backToChild(): void {
    this.router.navigate(['/children', this.childId]);
  }

  canModify(): boolean {
    return this.authService.canModify();
  }

  canDeleteEvaluation(evaluation: Evaluation): boolean {
    const currentUser = this.authService.currentUserValue;
    if (!currentUser) return false;
    
    // Creator or ADMIN can delete
    return currentUser.userId === evaluation.evaluatedBy.id || this.authService.isAdmin();
  }

  getProgressLabel(level?: number): string {
    if (!level) return '-';
    const labels = ['Zeer zwak', 'Zwak', 'Voldoende', 'Goed', 'Uitstekend'];
    return labels[level - 1] || String(level);
  }

  getStatusClass(status: string): string {
    const statusMap: { [key: string]: string } = {
      'NOT_STARTED': 'not-started',
      'IN_PROGRESS': 'in-progress',
      'ACHIEVED': 'achieved',
      'DISCONTINUED': 'discontinued'
    };
    return statusMap[status] || '';
  }
}
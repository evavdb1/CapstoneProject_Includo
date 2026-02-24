import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { HeaderComponent } from '../header/header.component';
import { FooterComponent } from '../footer/footer.component';
import { ApiService } from '../../services/api.service';
import { AuthService } from '../../services/auth.service';
import { FormsModule } from '@angular/forms';

interface ChildGoal {
  id: number;
  goal: {
    doelId: string;
    doel: string;
    domein: string;
    subdomein: string;
  };
  status: string;
  statusDisplayName: string;
  assignedDate: string;
  targetDate?: string;
  achievedDate?: string;
  priority?: number;
  notes?: string;
  evaluationCount: number;
}

@Component({
  selector: 'app-child-goals',
  templateUrl: './child-goal.component.html',
  styleUrls: ['./child-goal.component.css'],
  standalone: true,
  imports: [CommonModule, HeaderComponent, FooterComponent, FormsModule]
})
export class ChildGoalsComponent implements OnInit {
  childId: number | null = null;
  childName = '';
  goals: ChildGoal[] = [];
  filteredGoals: ChildGoal[] = [];
  loading = true;
  error = '';
  
  selectedStatus = 'ALL';
  statusOptions = [
    { value: 'ALL', label: 'Alle Statussen' },
    { value: 'NOT_STARTED', label: 'Nog niet gestart' },
    { value: 'IN_PROGRESS', label: 'Bezig' },
    { value: 'ACHIEVED', label: 'Bereikt' },
    { value: 'DISCONTINUED', label: 'Stopgezet' }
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
      this.loadGoals();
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

  loadGoals(): void {
    if (!this.childId) return;
    
    this.loading = true;
    this.apiService.get<ChildGoal[]>(`/children/${this.childId}/goals/with-evaluations`).subscribe({
      next: (goals) => {
        this.goals = goals;
        this.applyFilter();
        this.loading = false;
      },
      error: (err) => {
        this.error = 'Fout bij het laden van doelen';
        this.loading = false;
        console.error('Load goals error:', err);
      }
    });
  }

  applyFilter(): void {
    if (this.selectedStatus === 'ALL') {
      this.filteredGoals = this.goals;
    } else {
      this.filteredGoals = this.goals.filter(g => g.status === this.selectedStatus);
    }
  }

  onFilterChange(): void {
    this.applyFilter();
  }

  viewEvaluations(goalId: number): void {
    this.router.navigate(['/children', this.childId, 'goals', goalId, 'evaluations']);
  }

  updateStatus(goal: ChildGoal, newStatus: string): void {
    this.apiService.patch(`/child-goals/${goal.id}/status`, { status: newStatus }).subscribe({
      next: () => {
        this.loadGoals();
      },
      error: (err) => {
        this.error = 'Fout bij het wijzigen van status';
        console.error('Update status error:', err);
      }
    });
  }

  discontinueGoal(goal: ChildGoal): void {
    if (!confirm(`Weet je zeker dat je dit doel wilt stopzetten?`)) {
      return;
    }
    
    this.apiService.delete(`/child-goals/${goal.id}`).subscribe({
      next: () => {
        this.loadGoals();
      },
      error: (err) => {
        this.error = 'Fout bij het stopzetten van doel';
        console.error('Discontinue goal error:', err);
      }
    });
  }

  assignNewGoal(): void {
    // TODO: Navigate to goal browser/assignment
    this.router.navigate(['/goals/assign', this.childId]);
  }

  backToChild(): void {
    this.router.navigate(['/children', this.childId]);
  }

  canModify(): boolean {
    return this.authService.canModify();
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

  getPriorityLabel(priority?: number): string {
    if (!priority) return '-';
    const labels = ['Laag', 'Normaal', 'Hoog', 'Urgent'];
    return labels[priority - 1] || String(priority);
  }
}
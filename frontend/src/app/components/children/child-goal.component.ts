import { Component, Input, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { ApiService } from '../../services/api.service';
import { AuthService } from '../../services/auth.service';
import { Child } from '../../models/child.model';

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
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './child-goal.component.html',
  styleUrls: ['./child-goal.component.css']
})
export class ChildGoalsComponent implements OnInit {

  // ChildDetail passes the loaded child here
  @Input() child!: Child;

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
    private api: ApiService,
    private auth: AuthService,
    private router: Router
  ) {}

  ngOnInit(): void {
    if (this.child) {
      this.loadGoals();
    }
  }

  loadGoals(): void {
    this.loading = true;

    this.api.get<ChildGoal[]>(`/children/${this.child.id}/goals/with-evaluations`).subscribe({
      next: (goals) => {
        this.goals = goals;
        this.applyFilter();
        this.loading = false;
      },
      error: () => {
        this.error = 'Fout bij het laden van doelen';
        this.loading = false;
      }
    });
  }

  applyFilter(): void {
    this.filteredGoals =
      this.selectedStatus === 'ALL'
        ? this.goals
        : this.goals.filter(g => g.status === this.selectedStatus);
  }

  onFilterChange(): void {
    this.applyFilter();
  }

  viewEvaluations(goalId: number): void {
    this.router.navigate(['goals', goalId, 'evaluations'], {
      relativeTo: this.router.routerState.root.firstChild
    });
  }

  updateStatus(goal: ChildGoal, newStatus: string): void {
    this.api.patch(`/child-goals/${goal.id}/status`, { status: newStatus }).subscribe({
      next: () => this.loadGoals(),
      error: () => this.error = 'Fout bij het wijzigen van status'
    });
  }

  discontinueGoal(goal: ChildGoal): void {
    if (!confirm('Weet je zeker dat je dit doel wilt stopzetten?')) return;

    this.api.delete(`/child-goals/${goal.id}`).subscribe({
      next: () => this.loadGoals(),
      error: () => this.error = 'Fout bij het stopzetten van doel'
    });
  }

  assignNewGoal(): void {
    this.router.navigate(['/goals/assign', this.child.id]);
  }

  canModify(): boolean {
    return this.auth.canModify();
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

  getPriorityLabel(priority?: number): string {
    if (!priority) return '-';
    const labels = ['Laag', 'Normaal', 'Hoog', 'Urgent'];
    return labels[priority - 1] || String(priority);
  }
}

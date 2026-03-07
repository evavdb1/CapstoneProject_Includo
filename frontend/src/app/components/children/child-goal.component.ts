import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, ActivatedRoute } from '@angular/router';
import { ApiService } from '../../services/api.service';
import { AuthService } from '../../services/auth.service';
import { Child } from '../../models/child.model';
import { ChildStateService } from '../../services/child-state.service';
import { Goal } from '../../models/goal.model';

interface ChildGoal {
  id: number;
  goal: {
    doelId: string;
    doel: string;
    domein: string;
    subdomein: string;
    typeDoel?: string;
    isCustom?: boolean;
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
  styleUrls: ['./child-goal.component.css'],
})
export class ChildGoalsComponent implements OnInit {

  child!: Child;
  goals: ChildGoal[] = [];
  filteredGoals: ChildGoal[] = [];
  loading = true;
  error = '';
  assignTargetDate = '';
  goalTargetDates: { [doelId: string]: string } = {};
  selectedStatus = 'ALL';
  statusOptions = [
    { value: 'ALL', label: 'Alle Statussen' },
    { value: 'NOT_STARTED', label: 'Nog niet gestart' },
    { value: 'IN_PROGRESS', label: 'Bezig' },
    { value: 'ACHIEVED', label: 'Bereikt' },
    { value: 'DISCONTINUED', label: 'Stopgezet' }
  ];
  showAssignPanel = false;
  searchDomains: string[] = [];
  searchSubdomains: string[] = [];
  searchResults: Goal[] = [];
  searchDomain = '';
  searchSubdomain = '';
  searchKeyword = '';
  assigning = false;
  selectedType = 'ALL';
  pageSize = 20;
  currentPage = 0;
  pagedResults: Goal[] = [];

  showCustomGoalForm = false;
  customGoal = { doel: '', domein: '', subdomein: '' };
  creatingCustomGoal = false;
  searchId = '';
  searchType = '';

  constructor(
    private api: ApiService,
    private auth: AuthService,
    private router: Router,
    private childState: ChildStateService,
    private cdr: ChangeDetectorRef,
    private route: ActivatedRoute
  ) { }

  ngOnInit(): void {
    this.childState.child$.subscribe(child => {
      if (child) {
        this.child = child;
        this.loadGoals();
      }
    });
  }

  loadGoals(): void {
    this.loading = true;

    this.api.get<ChildGoal[]>(`/children/${this.child.id}/goals`).subscribe({
      next: (goals) => {
        this.goals = goals;
        this.applyFilter();
        this.loading = false;
        this.cdr.detectChanges();
      },
      error: () => {
        this.error = 'Fout bij het laden van doelen';
        this.loading = false;
      }
    });
  }

  applyFilter(): void {
    this.filteredGoals = this.goals.filter(g => {
      const statusMatch = this.selectedStatus === 'ALL' || g.status === this.selectedStatus;
      const typeMatch = this.selectedType === 'ALL' || this.getGoalType(g.goal) === this.selectedType;
      return statusMatch && typeMatch;
    });
  }

  onFilterChange(): void {
    this.applyFilter();
  }

  viewEvaluations(goalId: number): void {
    this.router.navigate(['../evaluations'], {
      relativeTo: this.route,
      queryParams: { goalId: goalId }
    });
  }

  updateStatus(goal: ChildGoal, newStatus: string): void {
    this.api.patch(`/child-goals/${goal.id}/status`, { status: newStatus }).subscribe({
      next: () => { this.loadGoals(); this.cdr.detectChanges(); },
      error: () => this.error = 'Fout bij het wijzigen van status'
    });
  }

  discontinueGoal(goal: ChildGoal): void {
    if (!confirm('Weet je zeker dat je dit doel wilt stopzetten?')) return;

    this.api.delete(`/child-goals/${goal.id}`).subscribe({
      next: () => { this.loadGoals(); this.cdr.detectChanges(); },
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

  toggleAssignPanel(): void {
    this.showAssignPanel = !this.showAssignPanel;
    if (this.showAssignPanel) {
      this.searchDomain = '';
      this.searchSubdomain = '';
      this.searchKeyword = '';
      this.searchResults = [];
      this.searchSubdomains = [];
      this.searchId = '';
      if (this.searchDomains.length === 0) this.loadDomains();
    }
    this.assignTargetDate = '';
  }

  loadDomains(): void {
    this.api.get<string[]>('/goals/domains').subscribe({
      next: (domains) => {
        this.searchDomains = domains;
        this.cdr.detectChanges();
      },
      error: () => this.error = 'Fout bij laden domeinen'
    });
  }

  onDomainChange(): void {
    this.searchSubdomain = '';
    this.searchSubdomains = [];
    this.searchResults = [];
    if (this.searchDomain) {
      this.api.get<string[]>(`/goals/domains/${this.searchDomain}/subdomains`).subscribe({
        next: (subs) => {
          this.searchSubdomains = subs;
          this.cdr.detectChanges();
        }
      });
    }
  }

  searchGoals(): void {
    const params = new URLSearchParams();

    if (this.searchId) {
      params.set('keyword', this.searchId);
    } else {
      if (this.searchDomain) params.set('domein', this.searchDomain);
      if (this.searchSubdomain) params.set('subdomein', this.searchSubdomain);
      if (this.searchKeyword) params.set('keyword', this.searchKeyword);
    }

    this.api.get<Goal[]>(`/goals/search?${params.toString()}`).subscribe({
      next: (goals) => {
        this.searchResults = goals;
        this.currentPage = 0;
        this.updatePage();
        this.applySearchTypeFilter();
        this.cdr.detectChanges();
      },
      error: () => this.error = 'Fout bij zoeken'
    });
  }

  assignGoal(goal: Goal, targetDate?: string): void {
    this.assigning = true;
    const payload: any = { goalId: goal.doelId };
    if (targetDate) payload.targetDate = targetDate;

    this.api.post(`/children/${this.child.id}/goals`, payload).subscribe({
      next: () => {
        this.assigning = false;
        this.showAssignPanel = false;
        this.searchResults = [];
        this.assignTargetDate = '';
        this.loadGoals();
      },
      error: () => {
        this.error = 'Fout bij toewijzen van doel';
        this.assigning = false;
      }
    });
  }

  isAlreadyAssigned(doelId: string): boolean {
    return this.goals.some(g => g.goal.doelId === doelId);
  }

  getGoalType(goal: { doelId: string; isCustom?: boolean; typeDoel?: string }): string {
    if (goal.isCustom) return 'Bijkomend doel';
    if (goal.doelId.startsWith('GC')) return 'Leerdoel';
    if (goal.doelId.startsWith('T')) return 'Ontwikkelingsdoel';
    return 'Doel';
  }

  getGoalTypeClass(goal: { doelId: string; isCustom?: boolean }): string {
    if (goal.isCustom) return 'type-custom';
    if (goal.doelId.startsWith('GC')) return 'type-leerdoel';
    if (goal.doelId.startsWith('T')) return 'type-ontwikkeling';
    return '';
  }

  get totalPages(): number {
    return Math.ceil(this.searchResults.length / this.pageSize);
  }

  applySearchTypeFilter(): void {
    const filtered = this.searchType
      ? this.searchResults.filter(g => this.getGoalType(g) === this.searchType)
      : this.searchResults;
    this.currentPage = 0;
    this.pagedResults = filtered.slice(0, this.pageSize);
    this.cdr.detectChanges();
  }

  updatePage(): void {
    const start = this.currentPage * this.pageSize;
    this.pagedResults = this.searchResults.slice(start, start + this.pageSize);
    document.querySelector('.search-results')?.scrollIntoView({ behavior: 'smooth', block: 'start' });
  }

  toggleCustomGoalForm(): void {
    this.showCustomGoalForm = !this.showCustomGoalForm;
    this.customGoal = { doel: '', domein: '', subdomein: '' };
  }

  createAndAssignCustomGoal(): void {
    if (!this.customGoal.doel || !this.customGoal.domein) {
      this.error = 'Doel en domein zijn verplicht';
      return;
    }
    this.creatingCustomGoal = true;

    this.api.post<Goal>('/goals/custom', this.customGoal).subscribe({
      next: (goal) => {
        // immediately assign to child
        this.api.post(`/children/${this.child.id}/goals`, { goalId: goal.doelId }).subscribe({
          next: () => {
            this.creatingCustomGoal = false;
            this.showCustomGoalForm = false;
            this.showAssignPanel = false;
            this.loadGoals();
            this.cdr.detectChanges();
          },
          error: () => {
            this.error = 'Doel aangemaakt maar toewijzing mislukt';
            this.creatingCustomGoal = false;
            this.cdr.detectChanges();
          }
        });
      },
      error: () => {
        this.error = 'Fout bij aanmaken eigen doel';
        this.creatingCustomGoal = false;
        this.cdr.detectChanges();
      }
    });
  }
}

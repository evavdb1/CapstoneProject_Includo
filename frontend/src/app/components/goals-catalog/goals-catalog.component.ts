import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../services/api.service';
import { AuthService } from '../../services/auth.service';
import { Goal } from '../../models/goal.model';

@Component({
  selector: 'app-goals-catalog',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './goals-catalog.component.html',
  styleUrls: ['./goals-catalog.component.css']
})
export class GoalsCatalogComponent implements OnInit {

  activeTab: 'leerdoelen' | 'overige' = 'leerdoelen';
  error = '';

  // ── Tab 1: Leerdoelen ──
  leerdoelen: Goal[] = [];
  filteredLeerdoelen: Goal[] = [];
  pagedLeerdoelen: Goal[] = [];
  loadingLeerdoelen = true;

  ldDomains: string[] = [];
  ldSubdomains: string[] = [];
  ldDomain = '';
  ldSubdomain = '';
  ldKeyword = '';
  ldPage = 0;
  ldPageSize = 20;

  // ── Tab 2: Ontwikkelingsdoelen ──
  ontwikkelingsdoelen: Goal[] = [];
  filteredOntwikkeling: Goal[] = [];
  pagedOntwikkeling: Goal[] = [];
  loadingOntwikkeling = true;

  odDomains: string[] = [];
  odSubdomains: string[] = [];
  odDomain = '';
  odSubdomain = '';
  odKeyword = '';
  odPage = 0;
  odPageSize = 20;

  // ── Tab 2: Custom goals ──
  customGoals: Goal[] = [];
  loadingCustom = true;

  showCustomForm = false;
  editingGoal: Goal | null = null;
  customForm = { doel: '', domein: '', subdomein: '' };
  savingCustom = false;

  customDomains: string[] = [];
  ldType = '';

  constructor(
    private api: ApiService,
    public auth: AuthService,
    private cdr: ChangeDetectorRef
  ) { }

  ngOnInit(): void {
    this.loadLeerdoelen();
    this.loadOntwikkelingsdoelen();
    this.loadCustomGoals();
    this.loadAllDomains();
  }

  // ── Loaders ──

  loadLeerdoelen(): void {
    this.loadingLeerdoelen = true;
    this.api.get<Goal[]>('/goals/government').subscribe({
      next: (goals) => {
        this.leerdoelen = goals.filter(g => g.doelId.startsWith('GC'));
        this.filteredLeerdoelen = this.leerdoelen;
        this.ldDomains = [...new Set(this.leerdoelen.map(g => g.domein))].sort();
        this.updatePagedLeerdoelen();
        this.loadingLeerdoelen = false;
        this.cdr.detectChanges();
      },
      error: () => {
        this.error = 'Fout bij laden leerdoelen';
        this.loadingLeerdoelen = false;
        this.cdr.detectChanges();
      }
    });
  }

  loadOntwikkelingsdoelen(): void {
    this.loadingOntwikkeling = true;
    this.api.get<Goal[]>('/goals/by-type/Ontwikkelingsdoel').subscribe({
        next: (goals) => {
        this.ontwikkelingsdoelen = goals;
        this.filteredOntwikkeling = [...goals];
        this.odDomains = [...new Set(goals.map(g => g.domein))].sort();
        this.updatePagedOntwikkeling();
        this.loadingOntwikkeling = false;
        this.cdr.detectChanges();
      },
      error: () => {
        this.error = 'Fout bij laden ontwikkelingsdoelen';
        this.loadingOntwikkeling = false;
        this.cdr.detectChanges();
      }
    });
  }

  loadCustomGoals(): void {
    this.loadingCustom = true;
    this.api.get<Goal[]>('/goals/custom').subscribe({
      next: (goals) => {
        this.customGoals = goals;
        this.loadingCustom = false;
        this.cdr.detectChanges();
      },
      error: () => {
        this.error = 'Fout bij laden eigen doelen';
        this.loadingCustom = false;
        this.cdr.detectChanges();
      }
    });
  }

  loadAllDomains(): void {
    this.api.get<string[]>('/goals/domains').subscribe({
      next: (domains) => {
        this.customDomains = domains;
        this.cdr.detectChanges();
      }
    });
  }

  // ── Tab 1 filters ──

  onLdDomainChange(): void {
    this.ldSubdomain = '';
    this.ldSubdomains = [...new Set(
      this.leerdoelen
        .filter(g => !this.ldDomain || g.domein === this.ldDomain)
        .map(g => g.subdomein || '')
        .filter(s => s)
    )].sort();
    this.applyLdFilter();
  }

  applyLdFilter(): void {
    this.filteredLeerdoelen = this.leerdoelen.filter(g => {
      const domainMatch = !this.ldDomain || g.domein === this.ldDomain;
      const subMatch = !this.ldSubdomain || g.subdomein === this.ldSubdomain;
      const typeMatch = !this.ldType || g.doelId.startsWith(this.ldType);
      const keyMatch = !this.ldKeyword ||
        g.doel.toLowerCase().includes(this.ldKeyword.toLowerCase()) ||
        g.doelId.toLowerCase().includes(this.ldKeyword.toLowerCase());
      return domainMatch && subMatch && typeMatch && keyMatch;
    });
    this.ldPage = 0;
    this.updatePagedLeerdoelen();
  }

  updatePagedLeerdoelen(): void {
    const start = this.ldPage * this.ldPageSize;
    this.pagedLeerdoelen = this.filteredLeerdoelen.slice(start, start + this.ldPageSize);
  }

  get ldTotalPages(): number {
    return Math.ceil(this.filteredLeerdoelen.length / this.ldPageSize);
  }

  ldChangePage(dir: number): void {
    this.ldPage += dir;
    this.updatePagedLeerdoelen();
    document.querySelector('.goals-table')?.scrollIntoView({ behavior: 'smooth', block: 'start' });
  }

  // ── Tab 2 ontwikkeling filters ──

  onOdDomainChange(): void {
    this.odSubdomain = '';
    this.odSubdomains = [...new Set(
      this.ontwikkelingsdoelen
        .filter(g => !this.odDomain || g.domein === this.odDomain)
        .map(g => g.subdomein || '')
        .filter(s => s)
    )].sort();
    this.applyOdFilter();
  }

  applyOdFilter(): void {
    this.filteredOntwikkeling = this.ontwikkelingsdoelen.filter(g => {
      const domainMatch = !this.odDomain || g.domein === this.odDomain;
      const subMatch = !this.odSubdomain || g.subdomein === this.odSubdomain;
      const keyMatch = !this.odKeyword ||
        g.doel.toLowerCase().includes(this.odKeyword.toLowerCase()) ||
        g.doelId.toLowerCase().includes(this.odKeyword.toLowerCase());
      return domainMatch && subMatch && keyMatch;
    });
    this.odPage = 0;
    this.updatePagedOntwikkeling();
  }

  updatePagedOntwikkeling(): void {
    const start = this.odPage * this.odPageSize;
    this.pagedOntwikkeling = this.filteredOntwikkeling.slice(start, start + this.odPageSize); // was ontwikkelingsdoelen
  }

  get odTotalPages(): number {
    return Math.ceil(this.filteredOntwikkeling.length / this.odPageSize);
  }

  odChangePage(dir: number): void {
    this.odPage += dir;
    this.updatePagedOntwikkeling();
    document.querySelector('.od-table')?.scrollIntoView({ behavior: 'smooth', block: 'start' });
  }

  // ── Custom goal CRUD ──

  openCreateForm(): void {
    this.editingGoal = null;
    this.customForm = { doel: '', domein: '', subdomein: '' };
    this.showCustomForm = true;
  }

  openEditForm(goal: Goal): void {
    this.editingGoal = goal;
    this.customForm = {
      doel: goal.doel,
      domein: goal.domein,
      subdomein: goal.subdomein || ''
    };
    this.showCustomForm = true;
  }

  cancelCustomForm(): void {
    this.showCustomForm = false;
    this.editingGoal = null;
    this.customForm = { doel: '', domein: '', subdomein: '' };
  }

  saveCustomGoal(): void {
    if (!this.customForm.doel || !this.customForm.domein) {
      this.error = 'Doel en domein zijn verplicht';
      return;
    }
    this.error = '';
    this.savingCustom = true;

    const request = this.editingGoal
      ? this.api.put(`/goals/${this.editingGoal.doelId}`, this.customForm)
      : this.api.post('/goals/custom', this.customForm);

    request.subscribe({
      next: () => {
        this.savingCustom = false;
        this.showCustomForm = false;
        this.editingGoal = null;
        this.loadCustomGoals();
        this.cdr.detectChanges();
      },
      error: () => {
        this.error = 'Fout bij opslaan eigen doel';
        this.savingCustom = false;
        this.cdr.detectChanges();
      }
    });
  }

  deactivateGoal(goal: Goal): void {
    if (!confirm(`Weet je zeker dat je "${goal.doel}" wilt deactiveren?`)) return;

    this.api.delete(`/goals/${goal.doelId}`).subscribe({
      next: () => this.loadCustomGoals(),
      error: () => this.error = 'Fout bij deactiveren doel'
    });
  }

  canEdit(goal: Goal): boolean {
    const user = this.auth.currentUserValue;
    if (!user) return false;
    return this.auth.isAdmin() || user.userId === goal.createdBy?.id;
  }

  canCreate(): boolean {
    return this.auth.canModify();
  }

  canDeactivate(): boolean {
    return this.auth.isAdmin();
  }
}
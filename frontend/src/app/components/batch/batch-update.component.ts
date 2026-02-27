import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { ApiService } from '../../services/api.service';
import { AuthService } from '../../services/auth.service';
import { ChildSummary } from '../../models/child-summary.model';

interface ReviewWarning {
  childName: string;
  goalCount: number;
}

@Component({
  selector: 'app-batch-update',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './batch-update.component.html',
  styleUrls: ['./batch-update.component.css']
})
export class BatchUpdateComponent implements OnInit {

  children: ChildSummary[] = [];
  loading = true;
  error = '';

  // Schooljaar
  newSchoolYear = '';
  schoolYearConfirmStep = false;
  schoolYearProcessing = false;
  schoolYearSuccess = '';

  // Leerjaar
  selectedChildIds: Set<number> = new Set();
  newLeerjaar: number = 0;
  leerjaarConfirmStep = false;
  leerjaarProcessing = false;
  leerjaarSuccess = '';

  // Review warnings (frontend only)
  reviewWarnings: ReviewWarning[] = [];

  constructor(
    private api: ApiService,
    private auth: AuthService,
    private router: Router,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.loadChildren();
    this.setDefaultSchoolYear();
  }

  setDefaultSchoolYear(): void {
    const now = new Date();
    const year = now.getMonth() >= 8 ? now.getFullYear() : now.getFullYear() - 1;
    this.newSchoolYear = `${year + 1}-${year + 2}`;
  }

  loadChildren(): void {
    this.loading = true;
    this.api.get<ChildSummary[]>('/children').subscribe({
      next: (children) => {
        this.children = children;
        this.loading = false;
        this.cdr.detectChanges();
      },
      error: () => {
        this.error = 'Fout bij het laden van kinderen';
        this.loading = false;
        this.cdr.detectChanges();
      }
    });
  }

  // ── Schooljaar ──
  initiateSchoolYearUpdate(): void {
    if (!this.newSchoolYear) {
      this.error = 'Vul een schooljaar in';
      return;
    }
    this.error = '';
    this.schoolYearConfirmStep = true;
    this.cdr.detectChanges();
  }

  cancelSchoolYear(): void {
    this.schoolYearConfirmStep = false;
  }

  confirmSchoolYearUpdate(): void {
    this.schoolYearProcessing = true;
    const allIds = this.children.map(c => c.id);

    this.api.patch('/children/batch/school-year', {
      childIds: allIds,
      schoolYear: this.newSchoolYear
    }).subscribe({
      next: () => {
        this.schoolYearSuccess = `Schooljaar bijgewerkt naar ${this.newSchoolYear} voor ${allIds.length} kinderen.`;
        this.schoolYearConfirmStep = false;
        this.schoolYearProcessing = false;
        this.loadChildren();
        this.cdr.detectChanges();
      },
      error: () => {
        this.error = 'Fout bij het bijwerken van schooljaar';
        this.schoolYearProcessing = false;
        this.schoolYearConfirmStep = false;
        this.cdr.detectChanges();
      }
    });
  }

  // ── Leerjaar ──
  toggleChild(id: number): void {
    this.selectedChildIds.has(id)
      ? this.selectedChildIds.delete(id)
      : this.selectedChildIds.add(id);
    this.leerjaarSuccess = '';
  }

  toggleAll(): void {
    if (this.selectedChildIds.size === this.children.length) {
      this.selectedChildIds.clear();
    } else {
      this.children.forEach(c => this.selectedChildIds.add(c.id));
    }
  }

  isAllSelected(): boolean {
    return this.children.length > 0 && this.selectedChildIds.size === this.children.length;
  }

  initiateLeerjaarUpdate(): void {
    if (this.selectedChildIds.size === 0) {
      this.error = 'Selecteer minstens één kind';
      return;
    }
    if (!this.newLeerjaar || this.newLeerjaar < 1 || this.newLeerjaar > 6) {
      this.error = 'Kies een geldig leerjaar (1-6)';
      return;
    }
    this.error = '';

    // Build review warnings - frontend only visual
    this.reviewWarnings = this.children
      .filter(c => this.selectedChildIds.has(c.id))
      .map(c => ({
        childName: c.fullName,
        goalCount: 0  // we don't have goal counts in summary, show generic warning
      }));

    this.leerjaarConfirmStep = true;
    this.cdr.detectChanges();
  }

  cancelLeerjaar(): void {
    this.leerjaarConfirmStep = false;
    this.reviewWarnings = [];
  }

  confirmLeerjaarUpdate(): void {
    this.leerjaarProcessing = true;

    this.api.patch('/children/batch/grade', {
      childIds: Array.from(this.selectedChildIds),
      leerjaar: this.newLeerjaar
    }).subscribe({
      next: () => {
        this.leerjaarSuccess = `Leerjaar bijgewerkt naar ${this.newLeerjaar} voor ${this.selectedChildIds.size} kinderen.`;
        this.leerjaarConfirmStep = false;
        this.leerjaarProcessing = false;
        this.reviewWarnings = [];
        this.selectedChildIds.clear();
        this.loadChildren();
        this.cdr.detectChanges();
      },
      error: () => {
        this.error = 'Fout bij het bijwerken van leerjaar';
        this.leerjaarProcessing = false;
        this.leerjaarConfirmStep = false;
        this.cdr.detectChanges();
      }
    });
  }

  getLeerjaarLabel(leerjaar: number): string {
    return leerjaar ? `${leerjaar}e leerjaar` : '-';
  }

  goBack(): void {
    this.router.navigate(['/dashboard']);
  }
}
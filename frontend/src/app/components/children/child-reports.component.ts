import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Child } from '../../models/child.model';
import { ApiService } from '../../services/api.service';
import { ChildStateService } from '../../services/child-state.service';

interface EvaluationForReport {
  id: number;
  evaluationDate: string;
  evaluationType: string;
  progressLevel?: number;
  goalId: string;
  goalDescription: string;
  recommended: boolean;
}

@Component({
  selector: 'app-child-reports',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './child-reports.component.html',
  styleUrls: ['./child-reports.component.css']
})
export class ChildReportsComponent implements OnInit {

  child!: Child;

  availableEvaluations: EvaluationForReport[] = [];
  selectedEvaluationIds: Set<number> = new Set();
  loadingEvaluations = false;

  includeFullGoalText = true;
  startDate = '';
  endDate = new Date().toISOString().split('T')[0];
  private dateChangeTimer: any;

  generating = false;
  error = '';
  success = '';

  constructor(
    private api: ApiService,
    private childState: ChildStateService,
    private cdr: ChangeDetectorRef
  ) { }

  ngOnInit(): void {
    this.childState.child$.subscribe(child => {
      if (child) {
        this.child = child;
        this.setDefaultDates();
        this.loadEvaluations();
        this.cdr.detectChanges();
      }
    });
  }

  setDefaultDates(): void {
    const now = new Date();
    const year = now.getMonth() >= 8 ? now.getFullYear() : now.getFullYear() - 1;
    this.startDate = `${year}-09-01`;
    this.endDate = now.toISOString().split('T')[0];
  }

  loadEvaluations(): void {
    this.loadingEvaluations = true;

    this.api.get<EvaluationForReport[]>(`/reports/${this.child.id}/evaluations`).subscribe({
      next: (evals) => {
        this.availableEvaluations = evals.filter(e => {
          const date = new Date(e.evaluationDate);
          const from = this.startDate ? new Date(this.startDate) : null;
          const to = this.endDate ? new Date(this.endDate) : null;
          if (from && date < from) return false;
          if (to && date > to) return false;
          return true;
        });
        this.availableEvaluations.filter(e => e.recommended)
          .forEach(e => this.selectedEvaluationIds.add(e.id));
        this.loadingEvaluations = false;
        this.cdr.detectChanges();
      },

      error: () => {
        this.error = 'Fout bij het laden van evaluaties';
        this.loadingEvaluations = false;
        this.cdr.detectChanges();
      }
    });
  }

  onDateChange(): void {
    clearTimeout(this.dateChangeTimer);
    this.dateChangeTimer = setTimeout(() => {
      this.selectedEvaluationIds.clear();
      this.loadEvaluations();
    }, 500);
  }

  toggleEvaluation(id: number): void {
    this.selectedEvaluationIds.has(id)
      ? this.selectedEvaluationIds.delete(id)
      : this.selectedEvaluationIds.add(id);
  }

  isSelected(id: number): boolean {
    return this.selectedEvaluationIds.has(id);
  }

  selectAll(): void {
    this.availableEvaluations.forEach(e => this.selectedEvaluationIds.add(e.id));
  }

  selectNone(): void {
    this.selectedEvaluationIds.clear();
  }

  selectRecommended(): void {
    this.selectedEvaluationIds.clear();
    this.availableEvaluations.filter(e => e.recommended).forEach(e => this.selectedEvaluationIds.add(e.id));
  }

  generateProgressReport(): void {
    this.error = '';
    this.success = '';
    this.generating = true;

    const payload = {
      includeFullGoalText: this.includeFullGoalText,
      evaluationIds: Array.from(this.selectedEvaluationIds),
      startDate: this.startDate || null,
      endDate: this.endDate || null
    };

    this.api.postReport(`/reports/${this.child.id}/progress`, payload).subscribe({
      next: (blob) => {
        this.downloadBlob(blob, `GroeiVerslag_${this.child.childId}.pdf`);
        this.success = 'Rapport gegenereerd';
        this.generating = false;
        this.cdr.detectChanges();
      },
      error: () => {
        this.error = 'Fout bij het genereren van rapport';
        this.generating = false;
        this.cdr.detectChanges();
      }
    });
  }

  generateYearReport(): void {
    this.error = '';
    this.success = '';
    this.generating = true;

    const payload = {
      includeFullGoalText: true,
      evaluationIds: this.availableEvaluations.map(e => e.id),
      startDate: this.startDate,
      endDate: this.endDate
    };

    this.api.postReport(`/reports/${this.child.id}/progress`, payload).subscribe({
      next: (blob) => {
        this.downloadBlob(blob, `Jaarrapport_${this.child.childId}.pdf`);
        this.success = 'Jaarrapport gegenereerd';
        this.generating = false;
        this.cdr.detectChanges();
      },
      error: () => {
        this.error = 'Fout bij het genereren van jaarrapport';
        this.generating = false;
        this.cdr.detectChanges();
      }
    });
  }

  private downloadBlob(blob: Blob, filename: string): void {
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = filename;
    a.click();
    URL.revokeObjectURL(url);
  }

  getProgressLabel(level?: number): string {
    const labels: { [key: number]: string } = {
      1: 'Inoefenen',
      2: 'Beheerst',
      3: 'Nagestreefd'
    };
    return level ? (labels[level] || String(level)) : '';
  }
}

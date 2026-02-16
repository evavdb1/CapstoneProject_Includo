import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../services/auth';
import { ApiService } from '../../services/api';
import { Child, ChildRequest } from '../../models/child.model';
import { Goal, ChildGoal, Evaluation, GoalStatus } from '../../models/goal.model';
import { School } from '../../models/user.model';
import { EvaluationForReport, ProgressReportRequest, ReportOptions } from '../../models/report.model';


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
  selectedFile: File | null = null;
  uploadingFile = false;
  showReportModal = false;
  reportOptions: ReportOptions = {
    includeFullGoalText: false,
    selectedEvaluations: [],
    startDate: '',
    endDate: ''
  };
  availableEvaluations: EvaluationForReport[] = [];
  generatingReport = false;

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
      parentGuardianName: child.parentGuardianName,
      parentGuardianEmail: child.parentGuardianEmail,
      iacReceivedDate: child.iacReceivedDate,
      notes: child.notes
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
      notes: ''
    };
  }

  onFileSelected(event: any, child: Child): void {
    const file = event.target.files[0];
    if (file) {
      if (file.type !== 'application/pdf') {
        alert('Alleen PDF bestanden zijn toegestaan');
        return;
      }
      if (file.size > 10 * 1024 * 1024) {
        alert('Bestand mag niet groter zijn dan 10MB');
        return;
      }
      this.selectedFile = file;
      this.uploadFile(child);
    }
  }

  uploadFile(child: Child): void {
    if (!this.selectedFile) return;

    this.uploadingFile = true;
    const formData = new FormData();
    formData.append('file', this.selectedFile);

    this.apiService.post(`/children/${child.id}/upload-iac`, formData).subscribe({
      next: (response) => {
        this.uploadingFile = false;
        this.selectedFile = null;
        alert('Document succesvol geüpload');
        this.loadChildren(); // Reload to get updated data
        if (this.selectedChild?.id === child.id) {
          this.selectChild(child);
        }
      },
      error: (err) => {
        this.uploadingFile = false;
        this.selectedFile = null;
        this.error = 'Fout bij uploaden document';
        console.error(err);
      }
    });
  }

  downloadIacDocument(child: Child): void {
    if (!child.hasIacDocument) return;

    this.apiService.getFile(`/children/${child.id}/download-iac`).subscribe({
      next: (blob: any) => {
        const url = window.URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = url;
        link.download = `IAC_${child.childId}_${child.firstName}_${child.lastName}.pdf`;
        link.click();
        window.URL.revokeObjectURL(url);
      },
      error: (err) => {
        this.error = 'Fout bij downloaden document';
        console.error(err);
      }
    });
  }

  deleteIacDocument(child: Child): void {
    if (!child.hasIacDocument) return;

    if (!confirm('IAC document verwijderen?')) return;

    this.apiService.delete(`/children/${child.id}/iac-document`).subscribe({
      next: () => {
        alert('Document verwijderd');
        this.loadChildren();
        if (this.selectedChild?.id === child.id) {
          this.selectChild(child);
        }
      },
      error: (err) => {
        this.error = 'Fout bij verwijderen document';
        console.error(err);
      }
    });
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

// ========== REPORTS ==========
/**
 * Show report generation modal
 */
showReportOptions(child: Child): void {
  this.selectedChild = child;
  this.loadEvaluationsForReport(child.id);
  this.showReportModal = true;
  
  // Set default dates (current school year)
  const today = new Date();
  const currentYear = today.getFullYear();
  const currentMonth = today.getMonth();
  
  // School year: September to August
  if (currentMonth >= 8) { // September or later
    this.reportOptions.startDate = `${currentYear}-09-01`;
    this.reportOptions.endDate = `${currentYear + 1}-08-31`;
  } else {
    this.reportOptions.startDate = `${currentYear - 1}-09-01`;
    this.reportOptions.endDate = `${currentYear}-08-31`;
  }
}

/**
 * Load available evaluations for report
 */
loadEvaluationsForReport(childId: number): void {
  this.apiService.get<EvaluationForReport[]>(`/children/${childId}/evaluations/for-report`).subscribe({
    next: (data) => {
      this.availableEvaluations = data;
      // Pre-select recommended evaluations (Formeel & Test)
      this.reportOptions.selectedEvaluations = data
        .filter(e => e.recommended)
        .map(e => e.id);
    },
    error: (err) => {
      this.error = 'Fout bij laden evaluaties';
      console.error(err);
    }
  });
}

/**
 * Toggle evaluation selection
 */
toggleEvaluationSelection(evaluationId: number): void {
  const index = this.reportOptions.selectedEvaluations.indexOf(evaluationId);
  if (index > -1) {
    this.reportOptions.selectedEvaluations.splice(index, 1);
  } else {
    this.reportOptions.selectedEvaluations.push(evaluationId);
  }
}

/**
 * Check if evaluation is selected
 */
isEvaluationSelected(evaluationId: number): boolean {
  return this.reportOptions.selectedEvaluations.includes(evaluationId);
}

/**
 * Select all recommended evaluations
 */
selectRecommendedEvaluations(): void {
  this.reportOptions.selectedEvaluations = this.availableEvaluations
    .filter(e => e.recommended)
    .map(e => e.id);
}

/**
 * Select all evaluations
 */
selectAllEvaluations(): void {
  this.reportOptions.selectedEvaluations = this.availableEvaluations.map(e => e.id);
}

/**
 * Deselect all evaluations
 */
deselectAllEvaluations(): void {
  this.reportOptions.selectedEvaluations = [];
}

/**
 * Generate progress report
 */
generateProgressReport(): void {
  if (!this.selectedChild) return;
  
  if (this.reportOptions.selectedEvaluations.length === 0) {
    alert('Selecteer minstens één evaluatie');
    return;
  }

  this.generatingReport = true;

  const request: ProgressReportRequest = {
    includeFullGoalText: this.reportOptions.includeFullGoalText,
    evaluationIds: this.reportOptions.selectedEvaluations,
    startDate: this.reportOptions.startDate || undefined,
    endDate: this.reportOptions.endDate || undefined
  };

  this.apiService.postReport(`/children/${this.selectedChild.id}/report/progress`, request)    .subscribe({
      next: (blob: any) => {
        const url = window.URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = url;
        link.download = `Voortgangsrapport_${this.selectedChild!.childId}_${this.selectedChild!.firstName}_${this.selectedChild!.lastName}.pdf`;
        link.click();
        window.URL.revokeObjectURL(url);
        
        this.generatingReport = false;
        this.closeReportModal();
      },
      error: (err) => {
        this.generatingReport = false;
        this.error = 'Fout bij genereren rapport';
        console.error(err);
      }
    });
}

/**
 * Close report modal
 */
closeReportModal(): void {
  this.showReportModal = false;
  this.reportOptions = {
    includeFullGoalText: false,
    selectedEvaluations: [],
    startDate: '',
    endDate: ''
  };
  this.availableEvaluations = [];
}

/**
 * Generate year-end batch report for school
 */
generateYearEndBatch(schoolId: number): void {
  if (!confirm('Jaarrapporten genereren voor alle kinderen van deze school? Dit kan enkele minuten duren.')) {
    return;
  }

  this.generatingReport = true;

  this.apiService.getFile(`/children/report/year-end-batch/${schoolId}`).subscribe({
    next: (blob: Blob) => {
      const url = window.URL.createObjectURL(blob);
      const link = document.createElement('a');
      link.href = url;
      link.download = `Jaarrapporten_School_${schoolId}_${new Date().toISOString().split('T')[0]}.zip`;
      link.click();
      window.URL.revokeObjectURL(url);
      
      this.generatingReport = false;
      alert('Jaarrapporten gegenereerd en gedownload');
    },
    error: (err) => {
      this.generatingReport = false;
      this.error = 'Fout bij genereren jaarrapporten';
      console.error(err);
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
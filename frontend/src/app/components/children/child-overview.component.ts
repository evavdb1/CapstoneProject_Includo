import { Component, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AuthService } from '../../services/auth.service'
import { Router } from '@angular/router';
import { Child } from '../../models/child.model';
import { ChildStateService } from '../../services/child-state.service';
import { ApiService } from '../../services/api.service';

@Component({
  selector: 'app-child-overview',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './child-overview.component.html',
  styleUrls: ['./child-overview.component.css']
})
export class ChildOverviewComponent {

  child!: Child;
  today = new Date().toISOString().split('T')[0];
  upcomingGoals: any[] = [];

  constructor(
    private childState: ChildStateService,
    private api: ApiService,
    private cdr: ChangeDetectorRef,
    private router: Router,
    private auth: AuthService
  ) { }

  ngOnInit() {
    this.childState.child$.subscribe(child => {
      if (child) {
        this.child = child;
        this.loadWidgets();
        this.cdr.detectChanges();
      }
    });
  }

  calculateAge(dateOfBirth: string): number {
    const today = new Date();
    const birth = new Date(dateOfBirth);
    let age = today.getFullYear() - birth.getFullYear();
    const m = today.getMonth() - birth.getMonth();
    if (m < 0 || (m === 0 && today.getDate() < birth.getDate())) age--;
    return age;
  }

  downloadIac(): void {
    this.api.getFile(`/children/${this.child.id}/download-iac`).subscribe({
      next: (blob) => {
        const url = URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.target = '_blank';
        a.download = `IAC_${this.child.childId}.pdf`;
        a.click();
        URL.revokeObjectURL(url);
      },
      error: (err) => console.error('Kon IAC document niet laden', err)
    });
  }

  loadWidgets(): void {
    this.api.get<any[]>(`/children/${this.child.id}/goals/upcoming`).subscribe({
      next: (goals) => {
        this.upcomingGoals = goals.slice(0, 3);
        this.cdr.detectChanges();
      }
    });
  }

  reactivateChild(): void {
    this.api.patch(`/children/${this.child.id}/reactivate`, {}).subscribe({
      next: (child: any) => {
        this.childState.child = child;
        this.cdr.detectChanges();
      },
      error: () => console.error('Fout bij reactiveren kind')
    });
  }

  deactivateChild(): void {
    if (!this.child) return;

    const confirmed = confirm(
      `Weet je zeker dat je ${this.child.firstName} ${this.child.lastName} wilt deactiveren?`
    );

    if (!confirmed) return;

    this.api.delete(`/children/${this.child.id}`).subscribe({
      next: () => this.router.navigate(['/children']),
      error: (err: any) => console.error('Deactiveren mislukt', err)
    });
  }

  canModify(): boolean {
    return this.auth.canModify();
  }

  formatDate(dateStr: string | null | undefined): string {
    if (!dateStr) return '-';
    const [year, month, day] = dateStr.split('-');
    return `${day}-${month}-${year}`;
  }

}
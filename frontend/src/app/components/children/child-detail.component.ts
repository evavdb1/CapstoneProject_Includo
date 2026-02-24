import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { HeaderComponent } from '../header/header.component';
import { FooterComponent } from '../footer/footer.component';
import { ApiService } from '../../services/api.service';
import { AuthService } from '../../services/auth.service';
import { Child } from '../../models/child.model';

@Component({
  selector: 'app-child-detail',
  templateUrl: './child-detail.component.html',
  styleUrls: ['./child-detail.component.css'],
  standalone: true,
  imports: [CommonModule, HeaderComponent, FooterComponent]
})
export class ChildDetailComponent implements OnInit {
  child: Child | null = null;
  loading = true;
  error = '';
  childId: number | null = null;
  
  // Statistics
  goalStats = {
    total: 0,
    notStarted: 0,
    inProgress: 0,
    achieved: 0
  };
  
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
      this.loadChild();
      this.loadGoalStats();
    }
  }

  loadChild(): void {
    if (!this.childId) return;
    
    this.loading = true;
    this.apiService.get<Child>(`/children/${this.childId}`).subscribe({
      next: (child) => {
        this.child = child;
        this.loading = false;
      },
      error: (err) => {
        this.error = 'Fout bij het laden van kind gegevens';
        this.loading = false;
        console.error('Load child error:', err);
      }
    });
  }

  loadGoalStats(): void {
    if (!this.childId) return;
    
    // Load counts for each status
    const statuses = ['NOT_STARTED', 'IN_PROGRESS', 'ACHIEVED'];
    
    statuses.forEach(status => {
      this.apiService.get<number>(`/children/${this.childId}/goals/count-by-status/${status}`).subscribe({
        next: (count) => {
          if (status === 'NOT_STARTED') this.goalStats.notStarted = count;
          if (status === 'IN_PROGRESS') this.goalStats.inProgress = count;
          if (status === 'ACHIEVED') this.goalStats.achieved = count;
          this.goalStats.total = this.goalStats.notStarted + this.goalStats.inProgress + this.goalStats.achieved;
        },
        error: (err) => console.error(`Load ${status} count error:`, err)
      });
    });
  }

  viewIacDocument(): void {
    if (!this.childId) return;
    window.open(`/api/children/${this.childId}/download-iac`, '_blank');
  }

  editChild(): void {
    this.router.navigate(['/children', this.childId, 'edit']);
  }

  viewGoals(): void {
    this.router.navigate(['/children', this.childId, 'goals']);
  }

  viewEvaluations(): void {
    this.router.navigate(['/children', this.childId, 'evaluations']);
  }

  backToList(): void {
    this.router.navigate(['/children']);
  }

  canModify(): boolean {
    return this.authService.canModify();
  }

  calculateAge(dateOfBirth: string): number {
    const today = new Date();
    const birthDate = new Date(dateOfBirth);
    let age = today.getFullYear() - birthDate.getFullYear();
    const monthDiff = today.getMonth() - birthDate.getMonth();
    if (monthDiff < 0 || (monthDiff === 0 && today.getDate() < birthDate.getDate())) {
      age--;
    }
    return age;
  }
}
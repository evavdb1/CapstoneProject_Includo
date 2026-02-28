import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { RouterModule } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { Child, ChildResponse } from '../../models/child.model';
import { ChildService } from '../../services/child.service';
import { ChildStateService } from '../../services/child-state.service';
import { ApiService } from '../../services/api.service';

@Component({
  selector: 'app-child-detail',
  standalone: true,
  imports: [
    CommonModule,
    RouterModule
  ],
  templateUrl: './child-detail.component.html',
  styleUrls: ['./child-detail.component.css']
})
export class ChildDetailComponent implements OnInit {

  child: Child | null = null;
  loading = true;
  error = '';

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private childService: ChildService,
    private apiService: ApiService,
    private childState: ChildStateService,
    private cdr: ChangeDetectorRef,
    private authService: AuthService
  ) { }

  ngOnInit(): void {
    this.route.paramMap.subscribe(params => {
      const id = Number(params.get('id'));

      if (!id || isNaN(id)) {
        this.error = 'Ongeldig kind-ID';
        this.loading = false;
        return;
      }

      this.loadChild(id);
    });
  }

  private loadChild(id: number): void {
    this.loading = true;
    this.error = '';

    this.childService.getChild(id).subscribe({

      next: (child: ChildResponse) => {
        console.log('child received:', child);
        this.child = child;
        this.childState.child = child;
        this.loading = false;
        this.cdr.detectChanges();
        console.log('loading set to false, child:', this.child);
      },
      error: (err: any) => {
        console.error('Error loading child', err);
        this.error = 'Kon kind niet laden';
        this.loading = false;
        this.cdr.detectChanges();
      }
    });
  }

  editChild(): void {
    if (!this.child) return;
    this.router.navigate(['edit'], { relativeTo: this.route });
  }

  deleteChild(): void {
    if (!this.child) return;

    const confirmed = confirm(
      `Weet je zeker dat je ${this.child.firstName} ${this.child.lastName} wilt verwijderen?`
    );

    if (!confirmed) return;

    // ⭐ Use ApiService for deletion
    this.apiService.delete(`/children/${this.child.id}`).subscribe({
      next: () => {
        this.router.navigate(['/children']);
      },
      error: (err: any) => {
        console.error('Delete failed', err);
        this.error = 'Kon kind niet verwijderen';
      }
    });
  }

  goToList(): void {
    this.router.navigate(['/children']);
  }

  canModify(): boolean {
  return this.authService.canModify();
}
}

import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { ApiService } from '../../services/api.service';
import { AuthService } from '../../services/auth.service';
import { ChildSummary } from '../../models/child-summary.model';

@Component({
  selector: 'app-children-list',
  templateUrl: './children-list.component.html',
  styleUrls: ['./children-list.component.css'],
  standalone: true,
  imports: [CommonModule, FormsModule]
})
export class ChildrenListComponent implements OnInit {
  children: ChildSummary[] = [];
  filteredChildren: ChildSummary[] = [];
  loading = true;
  error = '';

  searchTerm = '';
  showActiveOnly = true;

  userSchoolId: number | null = null;
  isAdmin = false;

  constructor(
    private apiService: ApiService,
    private authService: AuthService,
    private router: Router,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    const currentUser = this.authService.currentUserValue;
    if (currentUser) {
      this.userSchoolId = currentUser.schoolId || null;
      this.isAdmin = this.authService.isAdmin();
    }
    this.loadChildren();
  }

  loadChildren(): void {
    this.loading = true;
    this.error = '';

    this.apiService.get<any[]>('/children').subscribe({
      next: (summaries) => {
        this.children = summaries;

        this.applyFilters();
        this.loading = false;
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.error = 'Fout bij het laden van kinderen';
        this.loading = false;
        this.cdr.detectChanges();
        console.error('Load children error:', err);
      }
    });
  }

  applyFilters(): void {
    this.filteredChildren = this.children.filter(child => {
      const searchMatch =
        !this.searchTerm ||
        child.fullName.toLowerCase().includes(this.searchTerm.toLowerCase()) ||
        (child.childId || '').toLowerCase().includes(this.searchTerm.toLowerCase());

      const schoolMatch =
        !this.userSchoolId || child.schoolId === this.userSchoolId;

      const activeMatch =
        !this.showActiveOnly || true;

      return searchMatch && schoolMatch && activeMatch;
    });
  }

  onSearchChange(): void {
    this.applyFilters();
  }

  onFilterChange(): void {
    this.applyFilters();
  }

  // ⭐ Clean navigation to detail page
  viewChild(id: number): void {
    this.router.navigate(['/children', id]);
  }
}

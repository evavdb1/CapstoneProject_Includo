import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { HeaderComponent } from '../header/header.component';
import { FooterComponent } from '../footer/footer.component';
import { ApiService } from '../../services/api.service';
import { AuthService } from '../../services/auth.service';
import { Child } from '../../models/child.model';

@Component({
  selector: 'app-children-list',
  templateUrl: './children-list.component.html',
  styleUrls: ['./children-list.component.css'],
  standalone: true,
  imports: [CommonModule, FormsModule, HeaderComponent, FooterComponent]
})
export class ChildrenListComponent implements OnInit {
  children: Child[] = [];
  filteredChildren: Child[] = [];
  loading = true;
  error = '';
  
  // Filters
  searchTerm = '';
  selectedSchoolId: number | null = null;
  showActiveOnly = true;
  
  // Current user school (for filtering)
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
        // Backend returns ChildSummaryDTO with fullName and schoolName
        // Transform to match Child interface expected by template
        this.children = summaries.map(summary => ({
          ...summary,
          firstName: summary.fullName?.split(' ')[0] || '',
          lastName: summary.fullName?.split(' ').slice(1).join(' ') || '',
          school: { id: summary.schoolId || 0, name: summary.schoolName || '' },
          active: true // ChildSummaryDTO doesn't include active status
        }));
        this.applyFilters();
        this.loading = false;
        this.cdr.detectChanges(); // Force Angular to update view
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
      // Search filter
      const searchMatch = !this.searchTerm || 
        child.firstName.toLowerCase().includes(this.searchTerm.toLowerCase()) ||
        child.lastName.toLowerCase().includes(this.searchTerm.toLowerCase()) ||
        (child.childId || '').toLowerCase().includes(this.searchTerm.toLowerCase());
      
      // School filter (only if user has school restriction)
      const schoolMatch = !this.userSchoolId || child.school.id === this.userSchoolId;
      
      // Active filter
      const activeMatch = !this.showActiveOnly || child.active;
      
      return searchMatch && schoolMatch && activeMatch;
    });
  }

  onSearchChange(): void {
    this.applyFilters();
  }

  onFilterChange(): void {
    this.applyFilters();
  }

  viewChild(id: number): void {
    this.router.navigate(['/children', id]);
  }

  viewGoals(id: number): void {
    this.router.navigate(['/children', id, 'goals']);
  }

  viewEvaluations(id: number): void {
    this.router.navigate(['/children', id, 'evaluations']);
  }

  editChild(id: number): void {
    this.router.navigate(['/children', id, 'edit']);
  }

  createChild(): void {
    this.router.navigate(['/children/new']);
  }

  deleteChild(child: Child): void {
    if (!confirm(`Weet je zeker dat je ${child.firstName} ${child.lastName} wilt verwijderen?`)) {
      return;
    }
    
    this.apiService.delete(`/children/${child.id}`).subscribe({
      next: () => {
        this.loadChildren();
      },
      error: (err) => {
        this.error = 'Fout bij het verwijderen';
        console.error('Delete child error:', err);
      }
    });
  }

  canModify(): boolean {
    return this.authService.canModify();
  }
}
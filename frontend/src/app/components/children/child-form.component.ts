import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { ApiService } from '../../services/api.service';
import { AuthService } from '../../services/auth.service';
import { Child, ChildRequest } from '../../models/child.model';
import { ChildStateService } from '../../services/child-state.service';

interface School {
  id: number;
  name: string;
}

@Component({
  selector: 'app-child-form',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './child-form.component.html',
  styleUrls: ['./child-form.component.css']
})
export class ChildFormComponent implements OnInit {

  isEditMode = false;
  childId: number | null = null;
  loading = false;
  error = '';

  // Form model (always fully initialized)
  formData: ChildRequest = {
    firstName: '',
    lastName: '',
    dateOfBirth: '',
    schoolId: 0,
    leerjaar: 0,
    schoolYear: '',
    parentGuardianName: '',
    parentGuardianEmail: '',
    iacReceivedDate: '',
    notes: ''
  };

  // IAC document state
  hasIacDocument = false;
  iacFile: File | null = null;
  removeIac = false;

  // School selection
  schools: School[] = [];
  userSchoolId: number | null = null;
  canSelectSchool = false;

  constructor(
    private api: ApiService,
    private auth: AuthService,
    private route: ActivatedRoute,
    private router: Router,
    private cdr: ChangeDetectorRef,
    private childState: ChildStateService
  ) { }

  ngOnInit(): void {

    // Determine user permissions
    const currentUser = this.auth.currentUserValue;
    if (currentUser) {
      this.userSchoolId = currentUser.schoolId || null;
      this.canSelectSchool = this.auth.hasRole(['ADMIN', 'LEERONDERSTEUNER', 'CLB'] as any);
    }

    // Determine edit mode
    const id = this.route.snapshot.paramMap.get('id')
      || this.route.snapshot.parent?.paramMap.get('id');

    if (id && id !== 'new') {
      this.isEditMode = true;
      this.childId = Number(id);
      this.loadChild();
    } else {
      // Default school for non-admins
      if (this.userSchoolId && !this.canSelectSchool) {
        this.formData.schoolId = this.userSchoolId;
      }
    }

    // Load schools if needed
    if (this.canSelectSchool) {
      this.loadSchools();
    }
  }

  loadSchools(): void {
    this.api.get<School[]>('/schools').subscribe({
      next: (schools) => this.schools = schools,
      error: () => console.error('Load schools error')
    });
  }

  // -----------------------------
  // LOAD CHILD FOR EDIT MODE
  // -----------------------------
  loadChild(): void {
    if (!this.childId) return;

    this.loading = true;

    this.api.get<Child>(`/children/${this.childId}`).subscribe({
      next: (child) => {

        // Normalize values to avoid nulls in form
        this.formData = {
          firstName: child.firstName,
          lastName: child.lastName,
          dateOfBirth: child.dateOfBirth,
          schoolId: child.school.id,
          leerjaar: child.leerjaar ?? 0,
          schoolYear: child.schoolYear || '',
          parentGuardianName: child.parentGuardianName || '',
          parentGuardianEmail: child.parentGuardianEmail || '',
          iacReceivedDate: child.iacReceivedDate || '',
          notes: child.notes || ''
        };

        this.hasIacDocument = child.hasIacDocument ?? false;

        this.loading = false;
        this.cdr.detectChanges();
      },
      error: () => {
        this.error = 'Fout bij het laden van kind gegevens';
        this.loading = false;
      }
    });
  }

  // -----------------------------
  // IAC FILE HANDLING
  // -----------------------------
  onFileSelected(event: any): void {
    const file = event.target.files[0];
    if (!file) return;

    if (file.type !== 'application/pdf') {
      this.error = 'Alleen PDF bestanden zijn toegestaan';
      return;
    }

    this.iacFile = file;
    this.removeIac = false;
  }

  onRemoveIac(): void {
    if (!confirm('Weet je zeker dat je het IAC document wilt verwijderen?')) return;

    this.removeIac = true;
    this.iacFile = null;
    this.hasIacDocument = false;
  }

  viewIacDocument(): void {
    if (!this.childId) return;
    this.api.getFile(`/children/${this.childId}/download-iac`).subscribe({
      next: (blob) => {
        const url = URL.createObjectURL(blob);
        window.open(url, '_blank');
      },
      error: () => this.error = 'Kon IAC document niet laden'
    });
  }

  // -----------------------------
  // SUBMIT
  // -----------------------------
  onSubmit(): void {
    if (!this.validateForm()) return;

    this.loading = true;
    this.error = '';

    if (this.isEditMode && this.childId) {
      this.updateChild();
    } else {
      this.createChild();
    }
  }

  createChild(): void {
    this.api.post<Child>('/children', this.formData).subscribe({
      next: (child) => {
        if (this.iacFile) {
          this.uploadIacDocument(child.id);
        } else {
          this.router.navigate(['/children', child.id]);
        }
      },
      error: () => {
        this.error = 'Fout bij het aanmaken van kind';
        this.loading = false;
      }
    });
  }

  updateChild(): void {
    if (!this.childId) return;

    this.api.put<Child>(`/children/${this.childId}`, this.formData).subscribe({
      next: (updatedChild) => {
        this.childState.child = updatedChild;  // update state immediately

        if (this.removeIac) { this.deleteIacDocument(); return; }
        if (this.iacFile) { this.uploadIacDocument(this.childId!); return; }

        this.router.navigate(['/children', this.childId]);
      },
      error: () => {
        this.error = 'Fout bij het wijzigen van kind';
        this.loading = false;
      }
    });
  }

  uploadIacDocument(childId: number): void {
    if (!this.iacFile) {
      this.router.navigate(['/children', childId]);
      return;
    }

    const fd = new FormData();
    fd.append('file', this.iacFile);

    this.api.post(`/children/${childId}/upload-iac`, fd).subscribe({
      next: () => {
        this.hasIacDocument = true; // update local state
        this.router.navigate(['/children', childId]);
      },
      error: () => {
        this.error = 'Kind gewijzigd, maar fout bij uploaden IAC document';
        this.loading = false;
      }
    });
  }

  deleteIacDocument(): void {
    if (!this.childId) return;

    this.api.delete(`/children/${this.childId}/iac-document`).subscribe({
      next: () => {
        this.hasIacDocument = false;
        this.router.navigate(['/children', this.childId]);
      },
      error: () => {
        this.error = 'Kind gewijzigd, maar fout bij verwijderen IAC document';
        this.loading = false;
      }
    });
  }

  // -----------------------------
  // VALIDATION
  // -----------------------------
  validateForm(): boolean {
    if (!this.formData.firstName || !this.formData.lastName) {
      this.error = 'Voor- en achternaam zijn verplicht';
      return false;
    }

    if (!this.formData.dateOfBirth) {
      this.error = 'Geboortedatum is verplicht';
      return false;
    }

    if (!this.formData.schoolId) {
      this.error = 'School is verplicht';
      return false;
    }

    if (this.formData.leerjaar && (this.formData.leerjaar < 1 || this.formData.leerjaar > 6)) {
      this.error = 'Leerjaar moet tussen 1 en 6 zijn';
      return false;
    }

    return true;
  }

  cancel(): void {
    if (this.isEditMode && this.childId) {
      this.router.navigate(['/children', this.childId]);
    } else {
      this.router.navigate(['/children']);
    }
  }
}

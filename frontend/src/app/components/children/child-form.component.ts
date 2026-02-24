import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { HeaderComponent } from '../header/header.component';
import { FooterComponent } from '../footer/footer.component';
import { ApiService } from '../../services/api.service';
import { AuthService } from '../../services/auth.service';
import { Child, ChildRequest } from '../../models/child.model';

interface School {
  id: number;
  name: string;
}

@Component({
  selector: 'app-child-form',
  templateUrl: './child-form.component.html',
  styleUrls: ['./child-form.component.css'],
  standalone: true,
  imports: [CommonModule, FormsModule, HeaderComponent, FooterComponent]
})
export class ChildFormComponent implements OnInit {
  isEditMode = false;
  childId: number | null = null;
  loading = false;
  error = '';
  
  formData: ChildRequest = {
    firstName: '',
    lastName: '',
    dateOfBirth: '',
    schoolId: 0,
    leerjaar: undefined,
    schoolYear: '',
    parentGuardianName: '',
    parentGuardianEmail: '',
    iacReceivedDate: '',
    notes: ''
  };
  
  hasIacDocument = false;
  iacFile: File | null = null;
  removeIac = false;
  
  schools: School[] = [];
  userSchoolId: number | null = null;
  canSelectSchool = false;
  
  constructor(
    private apiService: ApiService,
    private authService: AuthService,
    private route: ActivatedRoute,
    private router: Router
  ) {}

  ngOnInit(): void {
    const currentUser = this.authService.currentUserValue;
    if (currentUser) {
      this.userSchoolId = currentUser.schoolId || null;
      this.canSelectSchool = this.authService.hasRole(['ADMIN', 'LEERONDERSTEUNER', 'CLB'] as any);
    }
    

    const id = this.route.snapshot.paramMap.get('id');
    if (id && id !== 'new') {
      this.isEditMode = true;
      this.childId = parseInt(id, 10);
      this.loadChild();
    } else {
      if (this.userSchoolId && !this.canSelectSchool) {
        this.formData.schoolId = this.userSchoolId;
      }
    }
    
    if (this.canSelectSchool) {
      this.loadSchools();
    }
  }

  loadSchools(): void {
    this.apiService.get<School[]>('/schools').subscribe({
      next: (schools) => {
        this.schools = schools;
      },
      error: (err) => {
        console.error('Load schools error:', err);
      }
    });
  }

  loadChild(): void {
    if (!this.childId) return;
    
    this.loading = true;
    this.apiService.get<Child>(`/children/${this.childId}`).subscribe({
      next: (child) => {
        this.formData = {
          firstName: child.firstName,
          lastName: child.lastName,
          dateOfBirth: child.dateOfBirth,
          schoolId: child.school.id,
          leerjaar: child.leerjaar,
          schoolYear: child.schoolYear,
          parentGuardianName: child.parentGuardianName,
          parentGuardianEmail: child.parentGuardianEmail,
          iacReceivedDate: child.iacReceivedDate,
          notes: child.notes
        };
        this.hasIacDocument = child.hasIacDocument || false;
        this.loading = false;
      },
      error: (err) => {
        this.error = 'Fout bij het laden van leerlinggegevens';
        this.loading = false;
        console.error('Load child error:', err);
      }
    });
  }

  onFileSelected(event: any): void {
    const file = event.target.files[0];
    if (file) {
      if (file.type !== 'application/pdf') {
        this.error = 'Alleen PDF bestanden zijn toegestaan';
        return;
      }
      this.iacFile = file;
      this.removeIac = false;
    }
  }

  onRemoveIac(): void {
    if (!confirm('Weet je zeker dat je het IAC document wil verwijderen?')) {
      return;
    }
    this.removeIac = true;
    this.iacFile = null;
    this.hasIacDocument = false;
  }

  viewIacDocument(): void {
    if (!this.childId) return;
    
    window.open(`/api/children/${this.childId}/download-iac`, '_blank');
  }

  onSubmit(): void {
    if (!this.validateForm()) {
      return;
    }
    
    this.loading = true;
    this.error = '';
    
    if (this.isEditMode && this.childId) {
      this.updateChild();
    } else {
      this.createChild();
    }
  }

  createChild(): void {
    this.apiService.post<Child>('/children', this.formData).subscribe({
      next: (child) => {
        if (this.iacFile) {
          this.uploadIacDocument(child.id);
        } else {
          this.router.navigate(['/children', child.id]);
        }
      },
      error: (err) => {
        this.error = 'Fout bij het aanmaken van leerling';
        this.loading = false;
        console.error('Create child error:', err);
      }
    });
  }

  updateChild(): void {
    if (!this.childId) return;
    
    this.apiService.put<Child>(`/children/${this.childId}`, this.formData).subscribe({
      next: () => {
        if (this.removeIac) {
          this.deleteIacDocument();
        } else if (this.iacFile) {
          this.uploadIacDocument(this.childId!);
        } else {
          this.router.navigate(['/children', this.childId]);
        }
      },
      error: (err) => {
        this.error = 'Fout bij het wijzigen van leerling';
        this.loading = false;
        console.error('Update child error:', err);
      }
    });
  }

  uploadIacDocument(childId: number): void {
    if (!this.iacFile) {
      this.router.navigate(['/children', childId]);
      return;
    }
    
    const formData = new FormData();
    formData.append('file', this.iacFile);
    
    this.apiService.post(`/children/${childId}/upload-iac`, formData).subscribe({
      next: () => {
        this.router.navigate(['/children', childId]);
      },
      error: (err) => {
        this.error = 'Leerling aangemaakt, maar fout bij uploaden IAC document';
        this.loading = false;
        console.error('Upload IAC error:', err);
      }
    });
  }

  deleteIacDocument(): void {
    if (!this.childId) return;
    
    this.apiService.delete(`/children/${this.childId}/iac-document`).subscribe({
      next: () => {
        this.router.navigate(['/children', this.childId]);
      },
      error: (err) => {
        this.error = 'Leerling gewijzigd, maar fout bij verwijderen IAC document';
        this.loading = false;
        console.error('Delete IAC error:', err);
      }
    });
  }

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
import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../services/api.service';

interface School {
  id: number;
  name: string;
  address: string | null;
  phone: string | null;
  email: string | null;
  active: boolean;
}

@Component({
  selector: 'app-schools',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './schools.component.html',
  styleUrls: ['./schools.component.css']
})
export class SchoolsComponent implements OnInit {

  schools: School[] = [];
  loading = true;
  error = '';
  showInactive = false;
  downloadingReportFor: number | null = null;

  // Form
  showForm = false;
  editingSchool: School | null = null;
  saving = false;
  formError = '';

  form = {
    name: '',
    address: '',
    phone: '',
    email: ''
  };

  constructor(
    private api: ApiService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.loadSchools();
  }

  loadSchools(): void {
    this.loading = true;
    this.api.get<School[]>('/schools').subscribe({
      next: (schools) => {
        this.schools = schools;
        this.loading = false;
        this.cdr.detectChanges();
      },
      error: () => {
        this.error = 'Fout bij laden scholen';
        this.loading = false;
        this.cdr.detectChanges();
      }
    });
  }

  get visibleSchools(): School[] {
    return this.showInactive
      ? this.schools
      : this.schools.filter(s => s.active);
  }

  openCreateForm(): void {
    this.editingSchool = null;
    this.form = { name: '', address: '', phone: '', email: '' };
    this.formError = '';
    this.showForm = true;
  }

  openEditForm(school: School): void {
    this.editingSchool = school;
    this.form = {
      name: school.name,
      address: school.address || '',
      phone: school.phone || '',
      email: school.email || ''
    };
    this.formError = '';
    this.showForm = true;
  }

  cancelForm(): void {
    this.showForm = false;
    this.editingSchool = null;
    this.formError = '';
  }

  saveSchool(): void {
    if (!this.form.name) {
      this.formError = 'Naam is verplicht';
      return;
    }
    this.formError = '';
    this.saving = true;

    const request = this.editingSchool
      ? this.api.put(`/schools/${this.editingSchool.id}`, this.form)
      : this.api.post('/schools', this.form);

    request.subscribe({
      next: () => {
        this.saving = false;
        this.showForm = false;
        this.editingSchool = null;
        this.loadSchools();
      },
      error: () => {
        this.formError = 'Fout bij opslaan school';
        this.saving = false;
        this.cdr.detectChanges();
      }
    });
  }

  deactivateSchool(school: School): void {
    if (!confirm(`Weet je zeker dat je "${school.name}" wilt deactiveren?`)) return;

    this.api.delete(`/schools/${school.id}`).subscribe({
      next: () => this.loadSchools(),
      error: () => {
        this.error = 'Fout bij deactiveren school';
        this.cdr.detectChanges();
      }
    });
  }

  reactivateSchool(school: School): void {
    this.api.patch(`/schools/${school.id}/reactivate`, {}).subscribe({
      next: () => this.loadSchools(),
      error: () => {
        this.error = 'Fout bij reactiveren school';
        this.cdr.detectChanges();
      }
    });
  }

 
downloadBatchReport(school: School): void {
  this.downloadingReportFor = school.id;

  this.api.getFile(`/children/report/year-end-batch/${school.id}`).subscribe({
    next: (blob) => {
      const url = URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = `GroeiRapporten_${school.name}_${new Date().toISOString().split('T')[0]}.zip`;
      a.click();
      URL.revokeObjectURL(url);
      this.downloadingReportFor = null;
      this.cdr.detectChanges();
    },
    error: () => {
      this.error = 'Fout bij genereren rapporten';
      this.downloadingReportFor = null;
      this.cdr.detectChanges();
    }
  });
}
}
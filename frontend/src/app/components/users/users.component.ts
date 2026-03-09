import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../services/api.service';

interface SchoolSummary {
  id: number;
  name: string;
}

interface UserResponse {
  id: number;
  username: string;
  email: string;
  firstName: string;
  lastName: string;
  fullName: string;
  role: string;
  roleDisplayName: string;
  school: SchoolSummary | null;
  active: boolean;
  lastLogin: string | null;
}

@Component({
  selector: 'app-users',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './users.component.html',
  styleUrls: ['./users.component.css']
})
export class UsersComponent implements OnInit {

  users: UserResponse[] = [];
  schools: SchoolSummary[] = [];
  loading = true;
  error = '';
  showInactive = false;
  filterRole = '';

  showForm = false;
  editingUser: UserResponse | null = null;
  saving = false;
  formError = '';

  form = {
    username: '',
    email: '',
    password: '',
    firstName: '',
    lastName: '',
    role: '',
    schoolId: null as number | null
  };

  resetPasswordResult: string | null = null;
  resettingFor: number | null = null;

  roles = [
    'ADMIN', 'LEERONDERSTEUNER', 'ZORGLEERKRACHT',
    'LEERKRACHT', 'DIRECTEUR', 'CLB', 'SCHOOL'
  ];

  schoolRequiredRoles = ['LEERKRACHT', 'ZORGLEERKRACHT', 'DIRECTEUR', 'SCHOOL'];

  constructor(
    private api: ApiService,
    private cdr: ChangeDetectorRef
  ) { }

  ngOnInit(): void {
    this.loadUsers();
    this.loadSchools();
  }

  loadUsers(): void {
    this.loading = true;
    this.api.get<UserResponse[]>('/users/all').subscribe({
      next: (users) => {
        this.users = users;
        this.loading = false;
        this.cdr.detectChanges();
      },
      error: () => {
        this.error = 'Fout bij laden gebruikers';
        this.loading = false;
        this.cdr.detectChanges();
      }
    });
  }

  loadSchools(): void {
    this.api.get<SchoolSummary[]>('/schools/summary').subscribe({
      next: (schools) => {
        this.schools = schools;
        this.cdr.detectChanges();
      }
    });
  }

  get schoolRequired(): boolean {
    return this.schoolRequiredRoles.includes(this.form.role);
  }

  get visibleUsers(): UserResponse[] {
    return (this.showInactive ? this.users : this.users.filter(u => u.active))
      .filter(u => !this.filterRole || u.role === this.filterRole);
  }

  onRoleChange(): void {
    if (!this.schoolRequired) {
      this.form.schoolId = null;
    }
  }

  openCreateForm(): void {
    this.editingUser = null;
    this.form = {
      username: '', email: '', password: '',
      firstName: '', lastName: '', role: '', schoolId: null
    };
    this.formError = '';
    this.resetPasswordResult = null;
    this.showForm = true;

    setTimeout(() => {
      this.form.lastName = '';
      this.form.firstName = '';
      this.form.username = '';
      this.cdr.detectChanges();
    }, 100);
  }

  openEditForm(user: UserResponse): void {
    this.editingUser = user;
    this.form = {
      username: user.username,
      email: user.email,
      password: '',
      firstName: user.firstName,
      lastName: user.lastName,
      role: user.role,
      schoolId: user.school?.id || null
    };
    this.formError = '';
    this.resetPasswordResult = null;
    this.showForm = true;
  }

  cancelForm(): void {
    this.showForm = false;
    this.editingUser = null;
    this.formError = '';
    this.resetPasswordResult = null;
  }

  saveUser(): void {
    if (!this.form.firstName || !this.form.lastName || !this.form.email || !this.form.role) {
      this.formError = 'Vul alle verplichte velden in';
      return;
    }
    if (!this.editingUser && !this.form.username) {
      this.formError = 'Gebruikersnaam is verplicht';
      return;
    }
    if (!this.editingUser && !this.form.password) {
      this.formError = 'Wachtwoord is verplicht';
      return;
    }
    if (this.schoolRequired && !this.form.schoolId) {
      this.formError = 'School is verplicht voor deze rol';
      return;
    }

    this.formError = '';
    this.saving = true;

    const request = this.editingUser
      ? this.api.put(`/users/${this.editingUser.id}`, {
        email: this.form.email,
        firstName: this.form.firstName,
        lastName: this.form.lastName,
        role: this.form.role,
        schoolId: this.form.schoolId
      })
      : this.api.post('/users', {
        username: this.form.username,
        email: this.form.email,
        password: this.form.password,
        firstName: this.form.firstName,
        lastName: this.form.lastName,
        role: this.form.role,
        schoolId: this.form.schoolId
      });

    request.subscribe({
      next: () => {
        this.saving = false;
        this.showForm = false;
        this.editingUser = null;
        this.loadUsers();
      },
      error: () => {
        this.formError = 'Fout bij opslaan gebruiker';
        this.saving = false;
        this.cdr.detectChanges();
      }
    });
  }

  deactivateUser(user: UserResponse): void {
    if (!confirm(`Weet je zeker dat je "${user.fullName}" wilt deactiveren?`)) return;

    this.api.delete(`/users/${user.id}`).subscribe({
      next: () => this.loadUsers(),
      error: () => {
        this.error = 'Fout bij deactiveren gebruiker';
        this.cdr.detectChanges();
      }
    });
  }

  reactivateUser(user: UserResponse): void {
    this.api.patch(`/users/${user.id}/reactivate`, {}).subscribe({
      next: () => this.loadUsers(),
      error: () => {
        this.error = 'Fout bij reactiveren gebruiker';
        this.cdr.detectChanges();
      }
    });
  }

  resetPassword(user: UserResponse): void {
    if (!confirm(`Wachtwoord resetten voor "${user.fullName}"?`)) return;
    this.resettingFor = user.id;
    this.resetPasswordResult = null;

    this.api.patch(`/users/${user.id}/reset-password`, {}).subscribe({
      next: (result: any) => {
        this.resetPasswordResult = `Tijdelijk wachtwoord: ${result.temporaryPassword}`;
        this.resettingFor = null;
        this.cdr.detectChanges();
      },
      error: () => {
        this.resetPasswordResult = 'Fout bij resetten wachtwoord';
        this.resettingFor = null;
        this.cdr.detectChanges();
      }
    });
  }

  formatLastLogin(dateStr: string | null): string {
    if (!dateStr) return 'Nooit';
    const d = new Date(dateStr);
    return d.toLocaleDateString('nl-BE') + ' ' +
      d.toLocaleTimeString('nl-BE', { hour: '2-digit', minute: '2-digit' });
  }
}

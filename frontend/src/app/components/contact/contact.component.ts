import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../services/api.service';
import { AuthService } from '../../services/auth.service';

interface AdminContact {
  name: string;
  email: string;
  phone: string;
}

@Component({
  selector: 'app-contact',
  templateUrl: './contact.component.html',
  styleUrls: ['./contact.component.css'],
  standalone: true,
  imports: [CommonModule, FormsModule]
})
export class ContactComponent implements OnInit {

  adminContact: AdminContact = {
    name: 'Admin&Beheer uit .ts',
    email: 'contact@includo.be',
    phone: '+32 123 45 67 89'
  };

  loading = true;
  error = '';

  // Password change
  passwordForm = {
    currentPassword: '',
    newPassword: '',
    confirmPassword: ''
  };
  passwordError = '';
  passwordSuccess = '';
  savingPassword = false;

  constructor(
    private api: ApiService,
    public auth: AuthService,
    private cdr: ChangeDetectorRef
  ) {}
  
  ngOnInit(): void {
    this.api.get<AdminContact>('/config/admin-contact').subscribe({
      next: (contact) => {
        this.adminContact = contact;
        this.loading = false;
        this.cdr.detectChanges();
      },
      error: () => {
        this.loading = false;
        this.cdr.detectChanges();
      }
    });
  }

  changePassword(): void {
    this.passwordError = '';
    this.passwordSuccess = '';


    if (!this.passwordForm.currentPassword) {
      this.passwordError = 'Huidig wachtwoord is verplicht';
      return;
    }
    if (this.passwordForm.newPassword.length < 8) {
      this.passwordError = 'Nieuw wachtwoord moet minstens 8 tekens bevatten';
      return;
    }
    if (this.passwordForm.newPassword !== this.passwordForm.confirmPassword) {
      this.passwordError = 'Wachtwoorden komen niet overeen';
      return;
    }

    const user = this.auth.currentUserValue;
  console.log('user:', user);
  console.log('userId:', user?.userId);
    if (!user) return;

    this.savingPassword = true;

    this.api.put(`/users/${user.userId}/password`, {
      currentPassword: this.passwordForm.currentPassword,
      newPassword: this.passwordForm.newPassword
    }).subscribe({
      next: () => {
        this.passwordSuccess = 'Wachtwoord succesvol gewijzigd';
        this.passwordForm = { currentPassword: '', newPassword: '', confirmPassword: '' };
        this.savingPassword = false;
        this.cdr.detectChanges();
      },
      error: () => {
        this.passwordError = 'Fout bij wijzigen wachtwoord. Controleer je huidig wachtwoord.';
        this.savingPassword = false;
        this.cdr.detectChanges();
      }
    });
  }
}
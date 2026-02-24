import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HeaderComponent } from '../header/header.component';
import { ApiService } from '../../services/api.service';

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
  imports: [CommonModule, HeaderComponent]
})
export class ContactComponent implements OnInit {
  adminContact: AdminContact = {
    name: 'Frontend Contact',
    email: 'contact@includo.be',
    phone: '+32 123 45 67 89'
  };
  
  loading = true;
  error = '';

  constructor(private apiService: ApiService) {}

  ngOnInit(): void {
    this.loadAdminContact();
  }

  private loadAdminContact(): void {
    this.apiService.get<AdminContact>('/admin/contact').subscribe({
      next: (contact) => {
        this.adminContact = contact;
        this.loading = false;
      },
      error: (err) => {
        console.error('Failed to load admin contact:', err);
        this.loading = false;
      }
    });
  }
}
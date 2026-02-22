import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HeaderComponent } from '../header/header.component';

@Component({
  selector: 'app-contact',
  templateUrl: './contact.component.html',
  styleUrls: ['./contact.component.css'],
  standalone: true,
  imports: [CommonModule, HeaderComponent]
})
export class ContactComponent {
  // These would typically come from backend/config
  adminContact = {
    name: 'Beheerder',
    email: 'admin@school.be',
    phone: '+32 123 45 67 89'
  };
}
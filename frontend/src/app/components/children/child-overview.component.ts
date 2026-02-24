import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Child } from '../../models/child.model';

@Component({
  selector: 'app-child-overview',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './child-overview.component.html',
  styleUrls: ['./child-overview.component.css']
})
export class ChildOverviewComponent {

  // Parent (ChildDetail) will pass the loaded child here
  @Input() child!: Child;

  // Simple helper
  calculateAge(dateOfBirth: string): number {
    const today = new Date();
    const birth = new Date(dateOfBirth);
    let age = today.getFullYear() - birth.getFullYear();
    const m = today.getMonth() - birth.getMonth();
    if (m < 0 || (m === 0 && today.getDate() < birth.getDate())) age--;
    return age;
  }
}

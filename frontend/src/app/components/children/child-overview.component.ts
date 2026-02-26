import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Child } from '../../models/child.model';
import { ChildStateService } from '../../services/child-state.service';
import { ApiService } from '../../services/api.service'

@Component({
  selector: 'app-child-overview',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './child-overview.component.html',
  styleUrls: ['./child-overview.component.css']
})
export class ChildOverviewComponent {

  child!: Child;

  constructor(
    private childState: ChildStateService,
    private api: ApiService
  ) { }

ngOnInit() {
  this.childState.child$.subscribe(child => {
    if (child) this.child = child;
  });
}

  calculateAge(dateOfBirth: string): number {
    const today = new Date();
    const birth = new Date(dateOfBirth);
    let age = today.getFullYear() - birth.getFullYear();
    const m = today.getMonth() - birth.getMonth();
    if (m < 0 || (m === 0 && today.getDate() < birth.getDate())) age--;
    return age;
  }

  downloadIac(): void {
    this.api.getFile(`/children/${this.child.id}/download-iac`).subscribe({
      next: (blob) => {
        const url = URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.target = '_blank';
        a.download = `IAC_${this.child.childId}.pdf`;
        a.click();
        URL.revokeObjectURL(url);
      },
      error: (err) => console.error('Kon IAC document niet laden', err)
    });
  }
}

import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Child } from '../../models/child.model';
import { ApiService } from '../../services/api.service';

@Component({
  selector: 'app-child-reports',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './child-reports.component.html',
  styleUrls: ['./child-reports.component.css']
})
export class ChildReportsComponent {

  @Input() child!: Child;

  constructor(private api: ApiService) {}

  downloadIac(): void {
    if (!this.child.id) return;

    // Opens the file in a new tab (same as in ChildForm)
    window.open(`/api/children/${this.child.id}/download-iac`, '_blank');
  }
}

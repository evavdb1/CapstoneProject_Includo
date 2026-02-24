import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute } from '@angular/router';
import { ApiService } from '../../services/api.service';
import { Child } from '../../models/child.model';
import { ChildReportsComponent } from '../children/child-reports.component';
import { ChildEvaluationsComponent } from '../children/child-evaluations.component';
import { ChildGoalsComponent } from '../children/child-goal.component';
import { ChildOverviewComponent } from '../children/child-overview.component';
import { HeaderComponent } from '../header/header.component';
import { FooterComponent } from '../footer/footer.component';
import { RouterModule } from '@angular/router';

@Component({
  selector: 'app-child-detail',
  standalone: true,
  imports: [CommonModule, 
            HeaderComponent, 
            FooterComponent, 
            RouterModule, 
            ChildOverviewComponent, 
            ChildGoalsComponent, 
            ChildEvaluationsComponent, 
            ChildReportsComponent
          ],
  templateUrl: './child-detail.component.html',
  styleUrls: ['./child-detail.component.css']
})
export class ChildDetailComponent implements OnInit {

  child: Child | null = null;
  loading = true;
  error = '';
  childId!: number;

  constructor(
    private route: ActivatedRoute,
    private api: ApiService
  ) {}

  ngOnInit(): void {
    this.childId = Number(this.route.snapshot.paramMap.get('id'));
    this.loadChild();
  }

  private loadChild(): void {
    this.loading = true;

    this.api.get<Child>(`/children/${this.childId}`).subscribe({
      next: (response) => {
        this.child = {
          ...response,
          school: response.school || {
            id: response.schoolId || 0,
            name: response.schoolName || ''
          }
        };
        this.loading = false;
      },
      error: () => {
        this.error = 'Fout bij het laden van kind gegevens';
        this.loading = false;
      }
    });
  }
}

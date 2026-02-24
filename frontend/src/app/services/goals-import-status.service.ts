import { Injectable } from '@angular/core';
import { Observable, of } from 'rxjs';
import { catchError, map } from 'rxjs/operators';
import { ApiService } from './api.service';

@Injectable({
  providedIn: 'root'
})
export class GoalsImportStatusService {
  constructor(private apiService: ApiService) {}

  checkImportStatus(): Observable<boolean> {
    return this.apiService.get<{ imported: boolean }>('/goals/import-status').pipe(
      map(response => response.imported),
      catchError(() => of(false))
    );
  }

  getImportDetails(): Observable<{ imported: boolean; importDate?: string; importedBy?: string }> {
    return this.apiService.get<{ imported: boolean; importDate?: string; importedBy?: string }>('/goals/import-status').pipe(
      catchError(() => of({ imported: false }))
    );
  }
}

import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { ApiService } from '../../services/api.service';
import { ImportResult, ImportStatus } from '../../models/import.model';

type Step = 'status' | 'select-file' | 'confirm-delete' | 'importing' | 'result';

@Component({
  selector: 'app-goals-import',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './goals-import.component.html',
  styleUrls: ['./goals-import.component.css']
})
export class GoalsImportComponent implements OnInit {

  step: Step = 'status';
  error = '';

  // Status
  importStatus: ImportStatus | null = null;
  loadingStatus = true;

  // File
  selectedFile: File | null = null;

  // Result
  importResult: ImportResult | null = null;
  processing = false;

  constructor(
    private api: ApiService,
    private router: Router,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.loadStatus();
  }

  loadStatus(): void {
    this.loadingStatus = true;
    this.api.get<ImportStatus>('/goals/import-status').subscribe({
      next: (status) => {
        this.importStatus = status;
        this.loadingStatus = false;
        this.step = 'status';
        this.cdr.detectChanges();
      },
      error: () => {
        this.error = 'Fout bij het laden van importstatus';
        this.loadingStatus = false;
        this.cdr.detectChanges();
      }
    });
  }

  onFileSelected(event: any): void {
    const file = event.target.files[0];
    if (!file) return;

    const validTypes = [
      'application/vnd.oasis.opendocument.spreadsheet',
      'application/octet-stream'
    ];
    const validExtension = file.name.toLowerCase().endsWith('.ods');

    if (!validExtension) {
      this.error = 'Alleen ODS bestanden zijn toegestaan';
      this.selectedFile = null;
      return;
    }

    this.error = '';
    this.selectedFile = file;
    this.cdr.detectChanges();
  }

  proceedToImport(): void {
    if (!this.selectedFile) {
      this.error = 'Selecteer eerst een ODS bestand';
      return;
    }
    this.error = '';

    // If goals already imported, warn about delete first
    if (this.importStatus?.imported) {
      this.step = 'confirm-delete';
    } else {
      this.runImport();
    }
    this.cdr.detectChanges();
  }

  cancelDelete(): void {
    this.step = 'select-file';
  }

  confirmDeleteAndImport(): void {
    this.step = 'importing';
    this.processing = true;
    this.error = '';

    this.api.deleteText('/goals/import').subscribe({
      next: () => {
        this.runImport();
      },
      error: () => {
        this.error = 'Fout bij het verwijderen van bestaande doelen';
        this.processing = false;
        this.step = 'select-file';
        this.cdr.detectChanges();
      }
    });
  }

  runImport(): void {
    if (!this.selectedFile) return;

    this.step = 'importing';
    this.processing = true;

    this.api.uploadFile('/goals/import', this.selectedFile).subscribe({
      next: (result: ImportResult) => {
        this.importResult = result;
        this.processing = false;
        this.step = 'result';
        this.cdr.detectChanges();
      },
      error: () => {
        this.error = 'Fout bij het importeren van doelen';
        this.processing = false;
        this.step = 'select-file';
        this.cdr.detectChanges();
      }
    });
  }

  startOver(): void {
    this.selectedFile = null;
    this.importResult = null;
    this.error = '';
    this.loadStatus();
  }

  goBack(): void {
    this.router.navigate(['/dashboard']);
  }
}
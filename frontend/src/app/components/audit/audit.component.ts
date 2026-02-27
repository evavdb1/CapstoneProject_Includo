import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../services/api.service';

interface AuditLog {
  id: number;
  username: string;
  userRole: string;
  childIdentifier: string | null;
  actionType: string;
  entityType: string | null;
  entityId: number | null;
  description: string;
  actionDate: string;
}

@Component({
  selector: 'app-audit',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './audit.component.html',
  styleUrls: ['./audit.component.css']
})
export class AuditComponent implements OnInit {

  logs: AuditLog[] = [];
  filteredLogs: AuditLog[] = [];
  pagedLogs: AuditLog[] = [];

  loading = true;
  error = '';

  // Filters
  filterUsername = '';
  filterAction = '';
  filterDate = '';
  filterRole = '';
  filterChild = '';

  roles = ['ADMIN', 'LEERONDERSTEUNER', 'ZORGLEERKRACHT', 'LEERKRACHT', 'DIRECTEUR', 'CLB', 'SCHOOL'];

  // Pagination
  page = 0;
  pageSize = 25;

  // Unique action types for filter dropdown
  actionTypes: string[] = [];

  constructor(
    private api: ApiService,
    private cdr: ChangeDetectorRef
  ) { }

  ngOnInit(): void {
    this.loadLogs();
  }

  loadLogs(): void {
    this.loading = true;
    this.api.get<AuditLog[]>('/audit/all').subscribe({
      next: (logs) => {
        this.logs = logs;
        this.actionTypes = [...new Set(logs.map(l => l.actionType))].sort();
        this.applyFilter();
        this.loading = false;
        this.cdr.detectChanges();
      },
      error: () => {
        this.error = 'Fout bij laden audit logs';
        this.loading = false;
        this.cdr.detectChanges();
      }
    });
  }

  applyFilter(): void {
    if (this.filterDate) {
      const from = this.filterDate + 'T00:00:00';
      const to = this.filterDate + 'T23:59:59';
      this.api.get<AuditLog[]>(`/audit/by-date?from=${from}&to=${to}`).subscribe({
        next: (logs) => {
          this.filteredLogs = this.localFilter(logs);
          this.page = 0;
          this.updatePage();
          this.cdr.detectChanges();
        }
      });
    } else {
      this.filteredLogs = this.localFilter(this.logs);
      this.page = 0;
      this.updatePage();
    }
  }

  localFilter(logs: AuditLog[]): AuditLog[] {
    return logs.filter(log => {
      const userMatch = !this.filterUsername ||
        log.username.toLowerCase().includes(this.filterUsername.toLowerCase());
      const actionMatch = !this.filterAction || log.actionType === this.filterAction;
      const roleMatch = !this.filterRole || log.userRole === this.filterRole;
      const childMatch = !this.filterChild ||
        (log.childIdentifier?.toLowerCase().includes(this.filterChild.toLowerCase()) ?? false);
      return userMatch && actionMatch && roleMatch && childMatch;
    });
  }

  updatePage(): void {
    const start = this.page * this.pageSize;
    this.pagedLogs = this.filteredLogs.slice(start, start + this.pageSize);
  }

  get totalPages(): number {
    return Math.ceil(this.filteredLogs.length / this.pageSize);
  }

  changePage(dir: number): void {
    this.page += dir;
    this.updatePage();
    document.querySelector('.log-table')?.scrollIntoView({ behavior: 'smooth', block: 'start' });
  }

  clearFilters(): void {
    this.filterUsername = '';
    this.filterAction = '';
    this.filterDate = '';
    this.filterRole = '';
    this.filterChild = '';
    this.applyFilter();
  }

  formatDate(dateStr: string): string {
    const d = new Date(dateStr);
    return d.toLocaleDateString('nl-BE') + ' ' + d.toLocaleTimeString('nl-BE', { hour: '2-digit', minute: '2-digit' });
  }

  getActionClass(actionType: string): string {
    if (actionType.includes('DELETE') || actionType.includes('DEACTIVATE')) return 'action-danger';
    if (actionType.includes('CREATE') || actionType.includes('IMPORT')) return 'action-success';
    if (actionType.includes('LOGIN') || actionType.includes('PASSWORD')) return 'action-info';
    return 'action-neutral';
  }

  exportCsv(): void {
    const headers = ['ID', 'Datum', 'Gebruiker', 'Rol', 'Actie', 'Omschrijving', 'Kind', 'Entity'];
    const rows = this.filteredLogs.map(log => [
      log.id,
      this.formatDate(log.actionDate),
      log.username,
      log.userRole,
      log.actionType,
      `"${(log.description || '').replace(/"/g, '""')}"`,
      log.childIdentifier || '',
      log.entityType || ''
    ]);

    const csv = [headers.join(','), ...rows.map(r => r.join(','))].join('\n');
    const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `audit_export_${new Date().toISOString().split('T')[0]}.csv`;
    a.click();
    URL.revokeObjectURL(url);
  }
}
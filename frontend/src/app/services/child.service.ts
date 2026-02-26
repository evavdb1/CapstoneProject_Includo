import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Child } from '../models/child.model';

@Injectable({ providedIn: 'root' })
export class ChildService {

  private baseUrl = '/api/children';

  constructor(private http: HttpClient) {}

  getChild(id: number): Observable<Child> {
    return this.http.get<Child>(`${this.baseUrl}/${id}`);
  }
}

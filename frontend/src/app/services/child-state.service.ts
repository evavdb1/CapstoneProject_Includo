import { Injectable } from '@angular/core';
import { BehaviorSubject } from 'rxjs';
import { Child } from '../models/child.model';

@Injectable({ providedIn: 'root' })
export class ChildStateService {
  private childSubject = new BehaviorSubject<Child | null>(null);
  child$ = this.childSubject.asObservable();

  set child(child: Child) {
    this.childSubject.next(child);
  }

  get child(): Child {
    return this.childSubject.value!;
  }
}
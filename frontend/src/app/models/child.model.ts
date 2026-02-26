export interface Child {
  id: number;
  childId: string;
  firstName: string;
  lastName: string;
  fullName: string;
  dateOfBirth: string;
  age: number;
  school: {
    id: number;
    name: string;
  };
  enrollmentDate: string;
  leerjaar?: number;
  schoolYear?: string;
  iacReceivedDate?: string;
  parentGuardianName?: string;
  parentGuardianEmail?: string;
  notes: string;
  active: boolean; 
  hasIacDocument: boolean;
}

export interface ChildRequest {
  firstName: string;
  lastName: string;
  dateOfBirth: string;
  schoolId: number;
  leerjaar?: number;
  schoolYear: string;
  parentGuardianName: string;
  parentGuardianEmail: string;
  iacReceivedDate: string;
  notes: string; 
}

export type ChildResponse = Child;
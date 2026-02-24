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
  schoolId: number;
  schoolName: string;
  leerjaar?: number;
  schoolYear?: string;
  enrollmentDate: string;
  parentGuardianName?: string;
  parentGuardianEmail?: string;
  iacReceivedDate?: string;
  iacDocumentPath?: string;
  hasIacDocument?: boolean;
  active: boolean;
  notes?: string;
}

export interface ChildRequest {
  firstName: string;
  lastName: string;
  dateOfBirth: string;
  schoolId: number;
  leerjaar?: number;
  schoolYear?: string;
  parentGuardianName?: string;
  parentGuardianEmail?: string;
  iacReceivedDate?: string;
  notes?: string; 
}
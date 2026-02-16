export interface Child {
  id: number;
  childId: string;
  firstName: string;
  lastName: string;
  dateOfBirth: string;
  school: {
    id: number;
    name: string;
  };
  currentGrade?: string;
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
  currentGrade?: string;
  schoolYear?: string;
  parentGuardianName?: string;
  parentGuardianEmail?: string;
  iacReceivedDate?: string;
  notes?: string; 
}
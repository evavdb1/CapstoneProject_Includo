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
  notes?: string;
  emergencyContact?: string;
  emergencyPhone?: string;
  active: boolean;
}

export interface ChildRequest {
  firstName: string;
  lastName: string;
  dateOfBirth: string;
  schoolId: number;
  currentGrade?: string;
  schoolYear?: string;
  notes?: string;
  emergencyContact?: string;
  emergencyPhone?: string;
}
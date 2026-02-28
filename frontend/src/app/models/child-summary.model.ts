export interface ChildSummary {
  id: number;          // numeric ID for routing
  childId: string;     // human-readable ID
  fullName: string;
  schoolId: number;
  schoolName: string;
  leerjaar: number;
  hasIacDocument: boolean;
  active: boolean;
}

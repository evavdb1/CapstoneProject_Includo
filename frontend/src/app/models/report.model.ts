export interface EvaluationForReport {
  id: number;
  evaluationDate: string;
  evaluationType: string;
  progressLevel: number;
  goalId: string;
  goalDescription: string;
  recommended: boolean;
}

export interface ProgressReportRequest {
  includeFullGoalText: boolean;
  evaluationIds: number[];
  startDate?: string;
  endDate?: string;
}

export interface ReportOptions {
  includeFullGoalText: boolean;
  selectedEvaluations: number[];
  startDate: string;
  endDate: string;
}
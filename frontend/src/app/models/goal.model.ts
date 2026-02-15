export interface Goal {
  doelId: string;
  titel?: string;
  doel: string;
  domein: string;
  subdomein?: string;
  typeDoel: string;
  onderwijsniveau?: string;
  type?: string;
  bron?: string;
  isCustom: boolean;
  actief: boolean;
  createdBy?: {
    id: number;
    username: string;
  };
}

export interface ChildGoal {
  id: number;
  childGoalId: string;
  child: {
    id: number;
    childId: string;
    firstName: string;
    lastName: string;
  };
  goal: Goal;
  status: GoalStatus;
  priorityLevel?: number;
  targetDate?: string;
  startDate: string;
  endDate?: string;
  notes?: string;
  assignedBy: {
    id: number;
    username: string;
  };
}

export enum GoalStatus {
  NOT_STARTED = 'NOT_STARTED',
  IN_PROGRESS = 'IN_PROGRESS',
  ACHIEVED = 'ACHIEVED',
  DISCONTINUED = 'DISCONTINUED'
}

export interface Evaluation {
  id: number;
  childGoal: {
    id: number;
    childGoalId: string;
  };
  evaluationDate: string;
  progressLevel: number;
  evaluationType: string;
  comments?: string;
  evaluatedBy: {
    id: number;
    username: string;
    firstName: string;
    lastName: string;
  };
}
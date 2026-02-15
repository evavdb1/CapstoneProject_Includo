export interface User {
  id: number;
  username: string;
  email: string;
  firstName: string;
  lastName: string;
  role: UserRole;
  school?: School;
  active: boolean;
  lastLogin?: string;
}

export enum UserRole {
  ADMIN = 'ADMIN',
  LEERONDERSTEUNER = 'LEERONDERSTEUNER',
  ZORGLEERKRACHT = 'ZORGLEERKRACHT',
  LEERKRACHT = 'LEERKRACHT',
  DIRECTEUR = 'DIRECTEUR',
  CLB = 'CLB',
  SCHOOL = 'SCHOOL'
}

export interface School {
  id: number;
  name: string;
  address?: string;
  phone?: string;
  email?: string;
  active: boolean;
}
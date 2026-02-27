export interface ImportResult {
  success: boolean;
  totalImported: number;
  leerdoelenCount: number;
  ontwikkelingsdoelenCount: number;
  message: string;
}

export interface ImportStatus {
  imported: boolean;
  importDate: string | null;
  importedBy: string | null;
}
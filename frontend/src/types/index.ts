export interface User {
  id: string;
  email: string;
  name: string;
  createdAt?: string;
}

export interface AuthResponse {
  token: string;
  user: User;
}

export interface Connection {
  id: string;
  name: string;
  host: string;
  port: number;
  databaseName: string;
  username: string;
  sslEnabled: boolean;
  isActive: boolean;
  lastTestedAt: string | null;
  lastTestSuccess: boolean | null;
  lastTestLatencyMs: number | null;
  createdAt: string;
}

export interface CreateConnectionRequest {
  name: string;
  host: string;
  port: number;
  databaseName: string;
  username: string;
  password: string;
  sslEnabled: boolean;
}

export interface TestConnectionResponse {
  success: boolean;
  latencyMs: number | null;
  error?: string;
}

export interface ColumnMeta {
  name: string;
  type: string;
}

export interface QueryRequest {
  connectionId: string;
  naturalLanguageQuery: string;
}

export interface QueryResponse {
  id: string;
  naturalLanguageQuery: string;
  generatedSql: string;
  executionStatus: 'SUCCESS' | 'FAILED' | 'BLOCKED';
  rowCount: number | null;
  executionTimeMs: number | null;
  columns: ColumnMeta[];
  rows: unknown[][];
  aiExplanation: string | null;
  chartType: 'BAR' | 'LINE' | 'PIE' | 'STAT' | 'TABLE' | null;
  blockedReason: string | null;
  errorMessage: string | null;
  createdAt: string;
}

export interface QueryHistoryItem {
  id: string;
  naturalLanguageQuery: string;
  generatedSql: string;
  executionStatus: string;
  rowCount: number | null;
  executionTimeMs: number | null;
  chartType: string | null;
  createdAt: string;
}

export interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

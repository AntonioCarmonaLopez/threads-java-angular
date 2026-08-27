export type TaskStatus = 'QUEUED' | 'RUNNING' | 'COMPLETED' | 'FAILED';

export interface CreateTaskRequest {
  name: string;
  durationMs: number;
  simulateFailure: boolean;
}

export interface TaskSnapshot {
  id: string;
  sequence: number;
  name: string;
  durationMs: number;
  status: TaskStatus;
  queuedAt: string;
  startedAt: string | null;
  finishedAt: string | null;
  error: string | null;
  retryCount: number;
}

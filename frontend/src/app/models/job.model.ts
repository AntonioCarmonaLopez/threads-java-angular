export type JobStatus = 'QUEUED' | 'RUNNING' | 'COMPLETED';

export interface Job {
  id: string;
  name: string;
  durationSeconds: number;
  status: JobStatus;
  workerId: number;
}

export interface PoolStatus {
  poolSize: number;
  activeWorkers: number;
  queueSize: number;
  jobs: Job[];
}

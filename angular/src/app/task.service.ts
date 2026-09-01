import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { CreateTaskRequest, TaskSnapshot } from './task.model';

export interface ThreadStatusSnapshot {
  configuredWorkers: number;
  activeWorkers: number;
  waitingTasks: number;
  sequentialLockActive: boolean;
  executionStatus: 'IDLE' | 'WAITING' | 'RUNNING';
  activeTaskNames: string[];
}

@Injectable({ providedIn: 'root' })
export class TaskService {
  private readonly http = inject(HttpClient);
  private readonly endpoint = '/api/tasks';

  create(request: CreateTaskRequest): Observable<TaskSnapshot> {
    return this.http.post<TaskSnapshot>(this.endpoint, request);
  }

  get(id: string): Observable<TaskSnapshot> {
    return this.http.get<TaskSnapshot>(`${this.endpoint}/${id}`);
  }

  getAll(): Observable<TaskSnapshot[]> {
    return this.http.get<TaskSnapshot[]>(this.endpoint);
  }

  clearAll(): Observable<void> {
    return this.http.delete<void>(this.endpoint);
  }

  getThreadStatus(): Observable<ThreadStatusSnapshot> {
    return this.http.get<ThreadStatusSnapshot>('/api/threads');
  }
}

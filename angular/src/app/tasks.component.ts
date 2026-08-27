import { CommonModule } from '@angular/common';
import { Component, DestroyRef, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { catchError, EMPTY, forkJoin, interval, startWith, switchMap } from 'rxjs';
import { TaskService } from './task.service';
import { CreateTaskRequest, TaskSnapshot, TaskStatus } from './task.model';

type QueueChartStatus = TaskStatus | 'REQUEUED';

export interface QueueChartSegment {
  status: QueueChartStatus;
  label: string;
  count: number;
  percentage: number;
  color: string;
}

const STATUS_COLORS: Record<TaskStatus, string> = {
  QUEUED: '#c27b1f',
  RUNNING: '#216b64',
  COMPLETED: '#4b8064',
  FAILED: '#ad4a38'
};

const REQUEUED_COLOR = '#d9573f';

@Component({
  selector: 'app-tasks',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './app.component.html',
  styleUrl: './app.component.css'
})
export class TasksComponent {
  private readonly formBuilder = inject(FormBuilder);
  private readonly taskService = inject(TaskService);
  private readonly destroyRef = inject(DestroyRef);
  readonly taskForm = this.formBuilder.nonNullable.group({
    name: ['', [Validators.required, Validators.maxLength(80)]],
    durationMs: [2000, [Validators.required, Validators.min(0), Validators.max(60000)]],
    simulateFailure: [false]
  });
  readonly tasks = signal<TaskSnapshot[]>([]);
  readonly isSubmitting = signal(false);
  readonly isClearing = signal(false);
  readonly errorMessage = signal('');
  readonly lastUpdated = signal<Date | null>(null);
  readonly selectedStatus = signal<TaskStatus | 'ALL'>('ALL');
  readonly expandedTaskId = signal<string | null>(null);
  readonly detailLoading = signal(false);
  readonly detailError = signal('');

  constructor() {
    this.loadTasks();
    interval(1000).pipe(startWith(0), switchMap(() => {
      const currentTasks = this.tasks();
      if (!currentTasks.length) return EMPTY;
      return forkJoin(currentTasks.map(task => this.taskService.get(task.id))).pipe(catchError(() => EMPTY));
    }), takeUntilDestroyed(this.destroyRef)).subscribe(updatedTasks => {
      this.tasks.set([...updatedTasks].sort((first, second) => first.sequence - second.sequence));
      this.lastUpdated.set(new Date());
    });
  }

  private loadTasks(): void {
    this.taskService.getAll().subscribe({
      next: tasks => {
        this.tasks.set(tasks);
        this.lastUpdated.set(new Date());
      },
      error: () => this.errorMessage.set('No se pudieron recuperar las tareas existentes.')
    });
  }

  submitTask(): void {
    if (this.taskForm.invalid || this.isSubmitting()) {
      this.taskForm.markAllAsTouched();
      return;
    }
    this.isSubmitting.set(true);
    this.errorMessage.set('');
    const request: CreateTaskRequest = this.taskForm.getRawValue();
    this.taskService.create(request).subscribe({
      next: task => {
        this.tasks.update(tasks => [...tasks, task].sort((first, second) => first.sequence - second.sequence));
        this.isSubmitting.set(false);
        this.taskForm.patchValue({ name: '', simulateFailure: false });
      },
      error: () => {
        this.errorMessage.set('No se pudo encolar la tarea. Comprueba que Spring Boot esté activo.');
        this.isSubmitting.set(false);
      }
    });
  }

  clearTasks(): void {
    if (this.isClearing()) {
      return;
    }
    this.isClearing.set(true);
    this.errorMessage.set('');
    this.taskService.clearAll().subscribe({
      next: () => {
        this.tasks.set([]);
        this.expandedTaskId.set(null);
        this.detailError.set('');
        this.lastUpdated.set(new Date());
        this.isClearing.set(false);
      },
      error: () => {
        this.errorMessage.set('No se pudieron limpiar las tareas.');
        this.isClearing.set(false);
      }
    });
  }

  statusLabel(status: QueueChartStatus): string {
    return ({ QUEUED: 'En cola', RUNNING: 'Ejecutando', COMPLETED: 'Completada', FAILED: 'Fallida', REQUEUED: 'Reencolada' } satisfies Record<QueueChartStatus, string>)[status];
  }

  get visibleTasks(): TaskSnapshot[] {
    const selectedStatus = this.selectedStatus();
    return this.tasks().filter(task => selectedStatus === 'ALL' || task.status === selectedStatus);
  }

  get expandedTask(): TaskSnapshot | undefined {
    const expandedTaskId = this.expandedTaskId();
    return expandedTaskId ? this.tasks().find(task => task.id === expandedTaskId) : undefined;
  }

  toggleTask(task: TaskSnapshot): void {
    if (this.expandedTaskId() === task.id) {
      this.expandedTaskId.set(null);
      this.detailError.set('');
      return;
    }
    this.expandedTaskId.set(task.id);
    this.detailLoading.set(true);
    this.detailError.set('');
    this.taskService.get(task.id).subscribe({
      next: refreshedTask => {
        this.tasks.update(tasks => tasks.map(currentTask => currentTask.id === refreshedTask.id ? refreshedTask : currentTask));
        this.detailLoading.set(false);
      },
      error: () => {
        this.detailLoading.set(false);
        this.detailError.set('No se pudo consultar el estado actualizado.');
      }
    });
  }

  handleTaskKeydown(event: KeyboardEvent, task: TaskSnapshot): void {
    if (event.key === 'Enter' || event.key === ' ') {
      event.preventDefault();
      this.toggleTask(task);
    }
  }

  formatDate(value: string | null): string {
    return value ? new Intl.DateTimeFormat('es-ES', { hour: '2-digit', minute: '2-digit', second: '2-digit' }).format(new Date(value)) : '—';
  }

  executionDuration(startedAt: string | null, finishedAt: string | null): string {
    if (!startedAt || !finishedAt) return '—';
    const elapsedMs = Math.max(0, Date.parse(finishedAt) - Date.parse(startedAt));
    return `${new Intl.NumberFormat('es-ES').format(elapsedMs)} ms`;
  }

  get queuedCount(): number { return this.tasks().filter(task => task.status === 'QUEUED').length; }
  get runningCount(): number { return this.tasks().filter(task => task.status === 'RUNNING').length; }
  get finishedCount(): number { return this.tasks().filter(task => task.status === 'COMPLETED' || task.status === 'FAILED').length; }

  readonly queueChartSegments = computed<QueueChartSegment[]>(() => {
    const currentTasks = this.tasks();
    const statuses: TaskStatus[] = ['QUEUED', 'RUNNING', 'COMPLETED', 'FAILED'];
    const segments: QueueChartSegment[] = statuses.map(status => ({
      status,
      label: this.statusLabel(status),
      count: currentTasks.filter(task => task.status === status).length,
      percentage: 0,
      color: STATUS_COLORS[status]
    }));
    const requeuedCount = currentTasks.reduce((total, task) => total + task.retryCount, 0);
    if (requeuedCount > 0) {
      segments.push({ status: 'REQUEUED', label: this.statusLabel('REQUEUED'), count: requeuedCount, percentage: 0, color: REQUEUED_COLOR });
    }
    const total = segments.reduce((sum, segment) => sum + segment.count, 0) || 1;
    return segments.map(segment => ({ ...segment, percentage: (segment.count / total) * 100 }));
  });

  readonly queueChartGradient = computed(() => {
    let cursor = 0;
    const stops = this.queueChartSegments()
      .filter(segment => segment.count > 0)
      .map(segment => {
        const start = cursor;
        cursor += segment.percentage;
        return `${segment.color} ${start}% ${cursor}%`;
      });
    return stops.length ? `conic-gradient(${stops.join(', ')})` : 'conic-gradient(#c9d2ce 0% 100%)';
  });
}

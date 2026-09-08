import { CommonModule } from '@angular/common';
import { Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { catchError, interval, of, startWith, switchMap } from 'rxjs';
import { TaskService, ThreadStatusSnapshot } from './task.service';

@Component({
  selector: 'app-hilos',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './hilos.component.html',
  styleUrl: './hilos.component.css'
})
export class HilosComponent {
  private readonly taskService = inject(TaskService);
  private readonly destroyRef = inject(DestroyRef);
  readonly status = signal<ThreadStatusSnapshot | null>(null);
  readonly errorMessage = signal('');
  readonly lastUpdated = signal<Date | null>(null);
  readonly workerIndexes = signal<number[]>([]);

  constructor() {
    interval(1000).pipe(
      startWith(0),
      switchMap(() => this.taskService.getThreadStatus().pipe(catchError(() => {
        this.errorMessage.set('No se pudo consultar el estado de los hilos.');
        return of(null);
      }))),
      takeUntilDestroyed(this.destroyRef)
    ).subscribe(status => {
      if (status) {
        this.status.set(status);
        this.workerIndexes.set(Array.from({ length: status.activeVirtualThreads }, (_, index) => index));
        this.errorMessage.set('');
        this.lastUpdated.set(new Date());
      }
    });
  }
}
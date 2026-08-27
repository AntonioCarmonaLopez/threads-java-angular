import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Subscription } from 'rxjs';
import { ThreadPoolService } from '../../services/thread-pool.service';
import { PoolStatus, Job } from '../../models/job.model';

@Component({
  selector: 'app-thread-pool',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './thread-pool.component.html',
  styleUrls: ['./thread-pool.component.css'],
})
export class ThreadPoolComponent implements OnInit, OnDestroy {
  status: PoolStatus | null = null;
  jobName = '';
  jobDuration = 3;
  private sub!: Subscription;

  workers: number[] = [];

  constructor(private poolService: ThreadPoolService) {}

  ngOnInit(): void {
    this.sub = this.poolService.poolStatus$.subscribe(s => {
      this.status = s;
      if (s) {
        this.workers = Array.from({ length: s.poolSize }, (_, i) => i);
      }
    });
  }

  submit(): void {
    const name = this.jobName.trim() || 'Job';
    this.poolService.submitJob(name, this.jobDuration).subscribe();
    this.jobName = '';
  }

  reset(): void {
    this.poolService.reset().subscribe();
  }

  getWorkerJob(workerId: number): Job | undefined {
    return this.status?.jobs.find(j => j.status === 'RUNNING' && j.workerId === workerId);
  }

  get queuedJobs(): Job[] {
    return this.status?.jobs.filter(j => j.status === 'QUEUED') ?? [];
  }

  get completedJobs(): Job[] {
    return this.status?.jobs.filter(j => j.status === 'COMPLETED') ?? [];
  }

  ngOnDestroy(): void {
    this.sub?.unsubscribe();
  }
}

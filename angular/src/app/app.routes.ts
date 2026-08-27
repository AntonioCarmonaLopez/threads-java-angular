import { Routes } from '@angular/router';
import { TasksComponent } from './tasks.component';
import { HilosComponent } from './hilos.component';

export const routes: Routes = [
  { path: '', component: TasksComponent },
  { path: 'hilos', component: HilosComponent },
  { path: '**', redirectTo: '' }
];
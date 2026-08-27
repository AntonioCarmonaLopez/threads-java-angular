import { Component } from '@angular/core';
import { ThreadPoolComponent } from './components/thread-pool/thread-pool.component';

@Component({
  imports: [ThreadPoolComponent],
  selector: 'app-root',
  template: '<app-thread-pool></app-thread-pool>',
  styles: [`
    :host { display: block; min-height: 100vh; background: #f1f5f9; }
  `]
})
export class App {}

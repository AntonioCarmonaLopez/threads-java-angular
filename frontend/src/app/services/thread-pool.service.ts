import { Injectable, OnDestroy } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { BehaviorSubject } from 'rxjs';
import { Client, IMessage } from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import { PoolStatus } from '../models/job.model';

const API = 'http://localhost:8080/api';
const WS = 'http://localhost:8080/ws';

@Injectable({ providedIn: 'root' })
export class ThreadPoolService implements OnDestroy {
  private stompClient!: Client;
  poolStatus$ = new BehaviorSubject<PoolStatus | null>(null);

  constructor(private http: HttpClient) {
    this.connectWebSocket();
  }

  private connectWebSocket(): void {
    this.stompClient = new Client({
      webSocketFactory: () => new SockJS(WS) as WebSocket,
      reconnectDelay: 3000,
      onConnect: () => {
        this.stompClient.subscribe('/topic/pool-status', (msg: IMessage) => {
          this.poolStatus$.next(JSON.parse(msg.body) as PoolStatus);
        });
        this.refreshStatus();
      },
    });
    this.stompClient.activate();
  }

  submitJob(name: string, duration: number) {
    return this.http.post(`${API}/jobs`, { name, duration });
  }

  refreshStatus() {
    this.http.get<PoolStatus>(`${API}/status`).subscribe(s => this.poolStatus$.next(s));
  }

  reset() {
    return this.http.delete(`${API}/jobs`);
  }

  ngOnDestroy(): void {
    this.stompClient?.deactivate();
  }
}

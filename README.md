# threads-java-angular

Simulador de Thread Pool con Java Spring Boot y Angular.

## Descripción

Encola trabajos simulados y observa cómo los workers disponibles ejecutan tareas en paralelo. Cuando el pool se llena (3 workers), las tareas restantes esperan en una **cola FIFO**.

## Arquitectura

- **Backend**: Spring Boot 3 + WebSocket (STOMP/SockJS)
  - Pool de 3 workers (`Semaphore` + `ExecutorService`)
  - Cola FIFO para trabajos en espera
  - REST API: `POST /api/jobs`, `GET /api/status`, `DELETE /api/jobs`
  - WebSocket topic: `/topic/pool-status` (actualizaciones en tiempo real)

- **Frontend**: Angular 19 (standalone components)
  - Panel de workers con estado IDLE/RUNNING animado
  - Cola FIFO visible
  - Historial de trabajos completados

## Ejecutar

### Backend
```bash
cd backend
mvn spring-boot:run
```

### Frontend
```bash
cd frontend
npm install
ng serve
```

Accede a `http://localhost:4200`.

## Tests

```bash
# Backend
cd backend && mvn test

# Frontend
cd frontend && ng test --watch=false
```

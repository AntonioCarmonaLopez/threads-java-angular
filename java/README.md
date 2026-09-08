# Threads

Aplicacion Spring Boot 3 con Java 21 que encola tareas simuladas mediante REST y las procesa con hilos virtuales.

## Comportamiento

Cada tarea se ejecuta en su propio hilo virtual mediante `Executors.newVirtualThreadPerTaskExecutor()`. No existe un limite fijo de workers: las tareas bloqueadas por `Thread.sleep` liberan su hilo de plataforma portador. El estado se mantiene en memoria y se pierde al reiniciar la aplicacion.

## Ejecutar

Requisitos: Java 21 y Maven.

```bash
mvn test
mvn spring-boot:run
```

## API

Crear una tarea:

```bash
curl -i -X POST http://localhost:8080/api/tasks \
  -H 'Content-Type: application/json' \
  -d '{"name":"demo","durationMs":2000,"simulateFailure":false}'
```

La respuesta `201 Created` contiene el identificador y la URL en `Location`.

Consultar una tarea:

```bash
curl http://localhost:8080/api/tasks/{id}
```

Consultar el estado del ejecutor:

```bash
curl http://localhost:8080/api/threads
```

La respuesta incluye `activeVirtualThreads`, `waitingTasks`, `activeTaskNames` y `executionStatus` (`IDLE`, `WAITING` o `RUNNING`).

Los estados posibles son `QUEUED`, `RUNNING`, `COMPLETED` y `FAILED`. Si una tarea falla, vuelve a la cola y se reintenta una vez; si vuelve a fallar, queda en `FAILED`. `simulateFailure` permite probar que un fallo no bloquea las tareas posteriores.

Las validaciones devuelven `400 Bad Request`; un identificador inexistente devuelve `404 Not Found`.

Las respuestas incluyen `X-Content-Type-Options: nosniff`, `X-Frame-Options: DENY` y una
Content Security Policy que impide cargar recursos o incrustar la API en un frame.

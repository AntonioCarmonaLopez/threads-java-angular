# Threads

Aplicacion Spring Boot 3 con Java 21 que encola tareas simuladas mediante REST y las procesa con un pool fijo de workers.

## Comportamiento

`app.threads.count` configura el numero de workers del pool. Cada worker disponible procesa una tarea en paralelo; cuando todos estan ocupados, las tareas restantes esperan en una cola FIFO. El estado se mantiene en memoria y se pierde al reiniciar la aplicacion.

Configuracion por defecto en `src/main/resources/application.yml`:

```yaml
app:
  threads:
    count: 4
```

Para cambiarlo sin editar archivos:

```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--app.threads.count=8"
```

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

Consultar el estado del pool de hilos:

```bash
curl http://localhost:8080/api/threads
```

La respuesta incluye `configuredWorkers`, `activeWorkers`, `waitingTasks`, `sequentialLockActive` y `executionStatus` (`IDLE`, `WAITING` o `RUNNING`).

Los estados posibles son `QUEUED`, `RUNNING`, `COMPLETED` y `FAILED`. Si una tarea falla, vuelve a la cola y se reintenta una vez; si vuelve a fallar, queda en `FAILED`. `simulateFailure` permite probar que un fallo no bloquea las tareas posteriores.

Las validaciones devuelven `400 Bad Request`; un identificador inexistente devuelve `404 Not Found`.

Las respuestas incluyen `X-Content-Type-Options: nosniff`, `X-Frame-Options: DENY` y una
Content Security Policy que impide cargar recursos o incrustar la API en un frame.

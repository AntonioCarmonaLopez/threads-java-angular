# Threads

Threads is a small full-stack application that demonstrates concurrent task processing with a fixed worker pool.

The backend is built with Java 21 and Spring Boot 3. It exposes a REST API to enqueue simulated tasks, monitor their execution, inspect queue activity, and retry failed tasks once.

The Angular 21 console visualizes the configured workers, active workers, queued tasks, and the name of the task currently assigned to each active worker.

## Run locally

Start the API:
- cd java
- mvn spring-boot:run
- 
Start the web console:
- cd angular
- npm install
- npm start

  # Stack
- Java 21
- Spring Boot 3
- Angular 21
- Maven
- RxJS

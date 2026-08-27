package com.example.threads.api;

import com.example.threads.task.TaskService;
import com.example.threads.task.TaskSnapshot;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@org.springframework.web.bind.annotation.RestController
@org.springframework.web.bind.annotation.RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping
    public ResponseEntity<TaskSnapshot> create(@Valid @RequestBody CreateTaskRequest request) {
        TaskSnapshot task = this.taskService.enqueue(
                request.name(), request.durationMs(), request.simulateFailure());
        return ResponseEntity.created(URI.create("/api/tasks/" + task.id())).body(task);
    }

    @GetMapping
    public List<TaskSnapshot> getAll() {
        return this.taskService.getAll();
    }

    @DeleteMapping
    public ResponseEntity<Void> clearAll() {
        this.taskService.clearAll();
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public TaskSnapshot get(@PathVariable UUID id) {
        return this.taskService.get(id);
    }
}

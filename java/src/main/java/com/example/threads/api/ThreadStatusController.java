package com.example.threads.api;

import com.example.threads.task.TaskService;
import com.example.threads.task.ThreadStatusSnapshot;
import org.springframework.web.bind.annotation.GetMapping;

@org.springframework.web.bind.annotation.RestController
@org.springframework.web.bind.annotation.RequestMapping("/api/threads")
public class ThreadStatusController {

    private final TaskService taskService;

    public ThreadStatusController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping
    public ThreadStatusSnapshot getStatus() {
        return taskService.getThreadStatus();
    }
}
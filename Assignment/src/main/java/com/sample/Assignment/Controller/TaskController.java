package com.sample.Assignment.Controller;

import com.sample.Assignment.DTO.TaskDto;
import com.sample.Assignment.Entity.Task;
import com.sample.Assignment.Service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
// Base mapping uses the projectId path variable
@RequestMapping("/api/projects/{projectId}/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    // 1. GET: List Tasks (with Search and Sort)
    // URL: /api/projects/1/tasks?search=Setup&sortBy=priority
    @GetMapping
    public ResponseEntity<List<Task>> getTasks(
            @PathVariable Long projectId,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String sortBy) {

        List<Task> tasks = taskService.getTasks(projectId, search, sortBy);
        return ResponseEntity.ok(tasks);
    }

    // 2. POST: Create Task
    @PostMapping
    public ResponseEntity<Task> createTask(
            @PathVariable Long projectId,
            @Valid @RequestBody Task task) {

        Task createdTask = taskService.createTask(projectId, task);
        return ResponseEntity.ok(createdTask);
    }

    // 3. PUT: Update Task
    // URL: /api/projects/1/tasks/5
    @PutMapping("/{taskId}")
    public ResponseEntity<Task> updateTask(
            @PathVariable Long projectId,
            @PathVariable Long taskId,
            @Valid @RequestBody TaskDto taskDto) { // Use DTO for cleaner update input

        Task updatedTask = taskService.updateTask(projectId, taskId, taskDto);
        return ResponseEntity.ok(updatedTask);
    }

    // 4. DELETE: Delete Task
    // URL: /api/projects/1/tasks/5
    @DeleteMapping("/{taskId}")
    public ResponseEntity<Void> deleteTask(
            @PathVariable Long projectId,
            @PathVariable Long taskId) {

        taskService.deleteTask(projectId, taskId);
        return ResponseEntity.noContent().build();
    }
}

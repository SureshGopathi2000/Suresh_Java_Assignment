package com.sample.Assignment.Service;

import com.sample.Assignment.DTO.TaskDto;
import com.sample.Assignment.Entity.Project;
import com.sample.Assignment.Entity.Task;
import com.sample.Assignment.Entity.TaskPriority;
import com.sample.Assignment.Entity.TaskStatus;
import com.sample.Assignment.Exception.ResourceNotFoundException;
import com.sample.Assignment.Repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskService {
    private final TaskRepository taskRepository;
    private final ProjectService projectService; // To validate project ownership

    public Task createTask(Long projectId, Task task) {
        Project project = projectService.getProjectById(projectId);
        task.setProject(project);
        return taskRepository.save(task);
    }

    public List<Task> getTasks(Long projectId, String search, String sortBy) {
        // First verify user owns the project
        projectService.getProjectById(projectId);

        // Basic Search implementation
        if (search != null && !search.isEmpty()) {
            return taskRepository.findByProjectIdAndTitleContainingIgnoreCaseOrProjectIdAndDescriptionContainingIgnoreCase(projectId, search, projectId, search);
        }

        // Sorting implementation
        Sort sort = Sort.by(Sort.Direction.ASC, "createdAt"); // Default
        if ("dueDate".equalsIgnoreCase(sortBy)) {
            sort = Sort.by(Sort.Direction.ASC, "dueDate");
        } else if ("priority".equalsIgnoreCase(sortBy)) {
            sort = Sort.by(Sort.Direction.DESC, "priority"); // High priority first
        }

        // Note: For advanced filtering, you would typically use JPA Specifications
        // For this mini-project, we return all tasks of the project sorted
        // You can combine FindByProjectId with Sort in the Repo
        return taskRepository.findAll(sort).stream()
                .filter(t -> t.getProject().getId().equals(projectId))
                .toList();
    }

    public Task updateTask(Long projectId, Long taskId, TaskDto taskDto) {
        // 1. Verify Project ownership (via ProjectService)
        projectService.getProjectById(projectId);

        // 2. Find the Task
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with ID: " + taskId));

        // 3. Ensure the task belongs to the provided project
        if (!task.getProject().getId().equals(projectId)) {
            throw new IllegalStateException("Task does not belong to the project.");
        }

        // 4. Update fields from DTO (map status/priority strings to Enums)
        task.setTitle(taskDto.getTitle());
        task.setDescription(taskDto.getDescription());
        // ... logic for status/priority/dueDate update
        // 1. Convert String to Enum using the static valueOf() method
        if (taskDto.getStatus() != null) {
            task.setStatus(TaskStatus.valueOf(taskDto.getStatus().toUpperCase()));
        }

        // 2. Convert String to Enum using the static valueOf() method
        if (taskDto.getPriority() != null) {
            task.setPriority(TaskPriority.valueOf(taskDto.getPriority().toUpperCase()));
        }

        // 3. Fix the dueDate getter/setter call (It should be setDueDate)
        if (taskDto.getDueDate() != null) {
            task.setDueDate(taskDto.getDueDate());
        }


        return taskRepository.save(task);
    }

    public void deleteTask(Long projectId, Long taskId) {
        // 1. Verify Project ownership
        projectService.getProjectById(projectId);

        // 2. Find and verify Task linkage before deleting
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with ID: " + taskId));

        if (!task.getProject().getId().equals(projectId)) {
            throw new IllegalStateException("Task does not belong to the project.");
        }

        taskRepository.delete(task);
    }
}

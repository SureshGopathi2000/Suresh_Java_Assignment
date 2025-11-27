package com.sample.Assignment.Repository;

import com.sample.Assignment.Entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByProjectId(Long projectId);

    // For Search feature
    List<Task> findByProjectIdAndTitleContainingIgnoreCaseOrProjectIdAndDescriptionContainingIgnoreCase(
            Long projectId1, String title, Long projectId2, String description);
}

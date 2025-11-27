package com.sample.Assignment.Service;

import com.sample.Assignment.Entity.Project;
import com.sample.Assignment.Entity.User;
import com.sample.Assignment.Exception.ResourceNotFoundException;
import com.sample.Assignment.Repository.ProjectRepository;
import com.sample.Assignment.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProjectService {
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email).orElseThrow();
    }

    public Project createProject(Project project) {
        project.setUser(getCurrentUser());
        return projectRepository.save(project);
    }

    public List<Project> getAllProjects() {
        return projectRepository.findByUserId(getCurrentUser().getId());
    }

    public Project getProjectById(Long id) {
        return projectRepository.findByIdAndUserId(id, getCurrentUser().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));
    }

    public void deleteProject(Long id) {
        Project project = getProjectById(id);
        projectRepository.delete(project);
    }

    public Project updateProject(Long id, Project details) {
        Project project = getProjectById(id);
        project.setName(details.getName());
        project.setDescription(details.getDescription());
        return projectRepository.save(project);
    }
}

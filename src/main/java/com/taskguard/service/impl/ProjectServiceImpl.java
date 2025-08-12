package com.taskguard.service.impl;

import com.taskguard.entity.Project;
import com.taskguard.entity.User;
import com.taskguard.repository.ProjectRepository;
import com.taskguard.repository.UserRepository;
import com.taskguard.service.ProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public Project createProject(Project project) {
        return projectRepository.save(project);
    }

    @Override
    public Project updateProject(Long id, Project projectDetails, Long userId) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Project not found"));

        if (!project.getOwner().getId().equals(userId)) {
            throw new RuntimeException("Access denied: Only project owner can update project");
        }

        if (projectDetails.getName() != null) {
            project.setName(projectDetails.getName());
        }
        if (projectDetails.getDescription() != null) {
            project.setDescription(projectDetails.getDescription());
        }
        if (projectDetails.getStatus() != null) {
            project.setStatus(projectDetails.getStatus());
        }
        if (projectDetails.getStartDate() != null) {
            project.setStartDate(projectDetails.getStartDate());
        }
        if (projectDetails.getEndDate() != null) {
            project.setEndDate(projectDetails.getEndDate());
        }

        return projectRepository.save(project);
    }

    @Override
    public void deleteProject(Long id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Project not found"));
        projectRepository.delete(project);
    }

    @Override
    public Project getProjectByIdAndUserAccess(Long id, Long userId) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Project not found"));

        if (!project.getOwner().getId().equals(userId) && 
            !project.getMembers().stream().anyMatch(member -> member.getId().equals(userId))) {
            throw new RuntimeException("Access denied: User does not have access to this project");
        }

        return project;
    }

    @Override
    public List<Project> getProjectsByUserAccess(Long userId) {
        return projectRepository.findByUserAccess(userId);
    }

    @Override
    public List<Project> getProjectsByOwner(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return projectRepository.findByOwner(user);
    }

    @Override
    public List<Project> getProjectsByMember(Long userId) {
        return projectRepository.findByMemberId(userId);
    }

    @Override
    public Project addMemberToProject(Long projectId, Long userId, Long currentUserId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));

        if (!project.getOwner().getId().equals(currentUserId)) {
            throw new RuntimeException("Access denied: Only project owner can add members");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        project.addMember(user);
        return projectRepository.save(project);
    }

    @Override
    public Project removeMemberFromProject(Long projectId, Long userId, Long currentUserId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));

        if (!project.getOwner().getId().equals(currentUserId)) {
            throw new RuntimeException("Access denied: Only project owner can remove members");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        project.removeMember(user);
        return projectRepository.save(project);
    }

    @Override
    public boolean isProjectOwner(Long projectId, String username) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));
        return project.getOwner().getUsername().equals(username);
    }

    @Override
    public boolean isProjectMember(Long projectId, Long userId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));
        return project.getMembers().stream().anyMatch(member -> member.getId().equals(userId));
    }
}

package com.taskguard.service;

import com.taskguard.entity.Project;

import java.util.List;

public interface ProjectService {

    Project createProject(Project project);
    
    Project updateProject(Long id, Project projectDetails, Long userId);
    
    void deleteProject(Long id);
    
    Project getProjectByIdAndUserAccess(Long id, Long userId);
    
    List<Project> getProjectsByUserAccess(Long userId);
    
    List<Project> getProjectsByOwner(Long userId);
    
    List<Project> getProjectsByMember(Long userId);
    
    Project addMemberToProject(Long projectId, Long userId, Long currentUserId);
    
    Project removeMemberFromProject(Long projectId, Long userId, Long currentUserId);
    
    boolean isProjectOwner(Long projectId, String username);
    
    boolean isProjectMember(Long projectId, Long userId);
}

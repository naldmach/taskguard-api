package com.taskguard.service;

import com.taskguard.entity.Task;

import java.util.List;

public interface TaskService {

    Task createTask(Task task);
    
    Task updateTask(Long id, Task taskDetails, Long userId);
    
    void deleteTask(Long id, Long userId);
    
    Task getTaskByIdAndUserAccess(Long id, Long userId);
    
    List<Task> getTasksByUserAccess(Long userId);
    
    List<Task> getTasksByProjectAndUserAccess(Long projectId, Long userId);
    
    List<Task> getTasksByProject(Long projectId);
    
    List<Task> getTasksByAssignedUser(Long userId);
    
    List<Task> getActiveTasksByUser(Long userId);
    
    List<Task> getOverdueTasksByUser(Long userId);
    
    List<Task> getTasksByStatus(String status);
    
    boolean isTaskAccessible(Long taskId, Long userId);
}
